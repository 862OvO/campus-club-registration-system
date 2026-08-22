package com.campusclub.ui;

import com.campusclub.entity.User;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Generates sanitized README screenshots from the real Swing components.
 * Run manually after the demo database has been initialized.
 */
public final class ScreenshotGenerator {
    private static final Path OUTPUT_DIRECTORY = Path.of("docs", "images");

    private ScreenshotGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(OUTPUT_DIRECTORY);
        SwingUtilities.invokeAndWait(UITheme::install);

        captureFrame(new LoginFrame(), "login.png");

        MainFrame adminFrame = new MainFrame(demoUser(1, "admin", "演示管理员", "admin"));
        captureFrame(adminFrame, "admin-dashboard.png", false);
        captureActivityDialog(adminFrame);
        SwingUtilities.invokeAndWait(adminFrame::dispose);

        MainFrame studentFrame = new MainFrame(demoUser(2, "student", "演示学生", "student"));
        captureFrame(studentFrame, "student-dashboard.png");

        AbandonedConnectionCleanupThread.checkedShutdown();
        System.out.println("Generated sanitized screenshots in " + OUTPUT_DIRECTORY.toAbsolutePath());
    }

    private static User demoUser(int id, String username, String realName, String role) {
        return new User(id, username, null, realName, role, LocalDateTime.now());
    }

    private static void captureFrame(JFrame frame, String fileName) throws Exception {
        captureFrame(frame, fileName, true);
    }

    private static void captureFrame(JFrame frame, String fileName, boolean disposeAfterCapture) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.setLocation(-10_000, -10_000);
            frame.setVisible(true);
            frame.validate();
        });
        captureComponent(frame.getContentPane(), OUTPUT_DIRECTORY.resolve(fileName));
        if (disposeAfterCapture) {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    private static void captureActivityDialog(MainFrame owner) throws Exception {
        JButton publishButton = findButton(owner.getContentPane(), "发布活动");
        if (publishButton == null) {
            throw new IllegalStateException("未找到发布活动按钮");
        }

        SwingUtilities.invokeLater(publishButton::doClick);
        JDialog dialog = waitForDialog("发布活动");
        captureComponent(dialog.getContentPane(), OUTPUT_DIRECTORY.resolve("activity-dialog.png"));
        SwingUtilities.invokeAndWait(dialog::dispose);
    }

    private static JDialog waitForDialog(String title) throws InterruptedException {
        for (int attempt = 0; attempt < 50; attempt++) {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog dialog && dialog.isShowing() && title.equals(dialog.getTitle())) {
                    return dialog;
                }
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("活动编辑对话框未出现");
    }

    private static JButton findButton(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton button && text.equals(button.getText())) {
                return button;
            }
            if (component instanceof Container child) {
                JButton result = findButton(child, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static void captureComponent(Component component, Path outputPath) throws Exception {
        BufferedImage image = new BufferedImage(
                component.getWidth(),
                component.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D graphics = image.createGraphics();
        try {
            component.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        ImageIO.write(image, "png", outputPath.toFile());
    }
}
