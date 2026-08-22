package com.campusclub.ui;

import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;
import com.campusclub.service.UserService;
import com.campusclub.utils.LogUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final UserService userService = new UserService();
    private JButton loginButton;

    public LoginFrame() {
        setTitle("校园社团活动报名系统 - 登录");
        setSize(540, 410);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(createContentPanel());
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel createContentPanel() {
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(34, 52, 30, 52));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("校园社团活动报名系统");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(UITheme.TEXT);
        JLabel subtitle = new JLabel("统一管理活动发布、查询与学生报名");
        subtitle.setForeground(UITheme.MUTED);
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addLabelAndField(form, gbc, 0, "用户名", usernameField);
        addLabelAndField(form, gbc, 1, "密码", passwordField);

        JButton registerButton = new JButton("注册新用户");
        UITheme.styleSecondaryButton(registerButton);
        registerButton.addActionListener(e -> new RegisterFrame(this).setVisible(true));

        loginButton = new JButton("登录系统");
        UITheme.stylePrimaryButton(loginButton);
        loginButton.addActionListener(e -> login());

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0.45;
        form.add(registerButton, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.55;
        form.add(loginButton, gbc);

        root.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("演示账号请见项目 README");
        hint.setForeground(UITheme.MUTED);
        root.add(hint, BorderLayout.SOUTH);
        return root;
    }

    private void addLabelAndField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setPreferredSize(new Dimension(74, 34));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        UITheme.styleField(field);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void login() {
        try {
            User user = userService.login(usernameField.getText(), new String(passwordField.getPassword()));
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "登录提示", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据库操作失败，请检查 MySQL 服务和本地配置", "连接错误", JOptionPane.ERROR_MESSAGE);
            LogUtil.log(e);
        }
    }
}
