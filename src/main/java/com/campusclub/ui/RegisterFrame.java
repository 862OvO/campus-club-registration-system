package com.campusclub.ui;

import com.campusclub.exception.BusinessException;
import com.campusclub.service.UserService;
import com.campusclub.utils.LogUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

public class RegisterFrame extends JDialog {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JTextField realNameField = new JTextField(20);
    private final UserService userService = new UserService();

    public RegisterFrame(JFrame owner) {
        super(owner, "注册学生账号", true);
        setSize(500, 390);
        setResizable(false);
        setLocationRelativeTo(owner);
        setContentPane(createContentPanel());
    }

    private JPanel createContentPanel() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(28, 42, 28, 42));

        JLabel title = new JLabel("创建学生账号");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(UITheme.TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addLabelAndField(form, gbc, 0, "用户名", usernameField);
        addLabelAndField(form, gbc, 1, "密码", passwordField);
        addLabelAndField(form, gbc, 2, "姓名", realNameField);

        JLabel passwordHint = new JLabel("密码长度需为 8—72 位");
        passwordHint.setForeground(UITheme.MUTED);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1;
        form.add(passwordHint, gbc);

        JButton cancelButton = new JButton("取消");
        UITheme.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());

        JButton registerButton = new JButton("完成注册");
        UITheme.stylePrimaryButton(registerButton);
        registerButton.addActionListener(e -> register());

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.weightx = 0.45;
        form.add(cancelButton, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.55;
        form.add(registerButton, gbc);

        root.add(form, BorderLayout.CENTER);
        return root;
    }

    private void addLabelAndField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setPreferredSize(new Dimension(70, 34));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        UITheme.styleField(field);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void register() {
        try {
            userService.register(usernameField.getText(), new String(passwordField.getPassword()), realNameField.getText());
            JOptionPane.showMessageDialog(this, "注册成功，请使用新账号登录", "注册完成", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "注册提示", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据库操作失败，请稍后重试", "连接错误", JOptionPane.ERROR_MESSAGE);
            LogUtil.log(e);
        }
    }
}
