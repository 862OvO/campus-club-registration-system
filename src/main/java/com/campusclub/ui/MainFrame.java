package com.campusclub.ui;

import com.campusclub.entity.Activity;
import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;
import com.campusclub.service.ActivityService;
import com.campusclub.utils.LogUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MainFrame extends JFrame {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final User currentUser;
    private final ActivityService activityService = new ActivityService();
    private final DefaultTableModel tableModel;
    private final JTable activityTable;
    private final JLabel listTitleLabel = new JLabel("全部活动");
    private final JLabel statsLabel = new JLabel("统计：暂无数据");
    private final JTextField keywordField = new JTextField(16);
    private final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "按活动时间升序",
            "按活动时间降序",
            "按报名人数降序",
            "按剩余名额降序"
    });

    private List<Activity> sourceActivities = new ArrayList<>();
    private List<Activity> activities = new ArrayList<>();
    private boolean showingMyRegistrations = false;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("校园社团活动报名系统 - 主界面");
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tableModel = new DefaultTableModel(
                new Object[]{"编号", "活动名称", "社团", "时间", "地点", "人数", "说明"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityTable = new JTable(tableModel);
        configureTable();

        setContentPane(createContentPanel());
        loadAllActivities();
    }

    private void configureTable() {
        activityTable.setRowHeight(36);
        activityTable.setFillsViewportHeight(true);
        activityTable.setShowVerticalLines(false);
        activityTable.setGridColor(UITheme.BORDER);
        activityTable.setSelectionBackground(UITheme.SELECTION);
        activityTable.setSelectionForeground(UITheme.TEXT);
        activityTable.setIntercellSpacing(new Dimension(0, 1));
        activityTable.getTableHeader().setReorderingAllowed(false);
        activityTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        activityTable.getTableHeader().setFont(activityTable.getTableHeader().getFont().deriveFont(Font.BOLD));
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(145);
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(75);
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(260);
    }

    private JPanel createContentPanel() {
        JPanel rootPanel = new JPanel(new BorderLayout(0, 16));
        rootPanel.setBackground(UITheme.BACKGROUND);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        rootPanel.add(createTopPanel(), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.SURFACE);
        rootPanel.add(scrollPane, BorderLayout.CENTER);
        rootPanel.add(createBottomPanel(), BorderLayout.SOUTH);
        return rootPanel;
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(0, 14));
        topPanel.setOpaque(false);

        String roleText = currentUser.isAdmin() ? "管理员" : "学生";
        JLabel welcomeLabel = new JLabel("欢迎：" + currentUser.getRealName() + "，身份：" + roleText);
        welcomeLabel.setFont(welcomeLabel.getFont().deriveFont(Font.BOLD, 18f));
        welcomeLabel.setForeground(UITheme.TEXT);
        listTitleLabel.setFont(listTitleLabel.getFont().deriveFont(Font.BOLD, 16f));
        listTitleLabel.setForeground(UITheme.PRIMARY);

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setOpaque(false);
        headingPanel.add(welcomeLabel, BorderLayout.WEST);
        headingPanel.add(listTitleLabel, BorderLayout.EAST);
        topPanel.add(headingPanel, BorderLayout.NORTH);
        topPanel.add(createSearchPanel(), BorderLayout.SOUTH);
        return topPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setBackground(UITheme.SURFACE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));

        UITheme.styleField(keywordField);
        sortBox.setPreferredSize(new Dimension(180, 34));

        JButton searchButton = new JButton("查询");
        UITheme.stylePrimaryButton(searchButton);
        searchButton.addActionListener(e -> applySearchAndSort());

        JButton resetButton = new JButton("重置");
        UITheme.styleSecondaryButton(resetButton);
        resetButton.addActionListener(e -> {
            keywordField.setText("");
            sortBox.setSelectedIndex(0);
            applySearchAndSort();
        });

        sortBox.addActionListener(e -> applySearchAndSort());

        searchPanel.add(new JLabel("关键词："));
        searchPanel.add(keywordField);
        searchPanel.add(new JLabel("排序："));
        searchPanel.add(sortBox);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);
        statsLabel.setForeground(UITheme.MUTED);
        searchPanel.add(statsLabel);
        return searchPanel;
    }

    private JPanel createBottomPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        JButton logoutButton = new JButton("退出登录");
        UITheme.styleSecondaryButton(logoutButton);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        footerPanel.add(logoutButton, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton refreshButton = new JButton("刷新列表");
        UITheme.styleSecondaryButton(refreshButton);
        refreshButton.addActionListener(e -> refreshCurrentList());
        buttonPanel.add(refreshButton);

        if (currentUser.isAdmin()) {
            JButton addButton = new JButton("发布活动");
            UITheme.stylePrimaryButton(addButton);
            addButton.addActionListener(e -> addActivity());
            buttonPanel.add(addButton);

            JButton updateButton = new JButton("修改活动");
            UITheme.styleSecondaryButton(updateButton);
            updateButton.addActionListener(e -> updateActivity());
            buttonPanel.add(updateButton);

            JButton deleteButton = new JButton("删除活动");
            UITheme.styleSecondaryButton(deleteButton);
            deleteButton.addActionListener(e -> deleteActivity());
            buttonPanel.add(deleteButton);
        } else {
            JButton allActivitiesButton = new JButton("全部活动");
            UITheme.styleSecondaryButton(allActivitiesButton);
            allActivitiesButton.addActionListener(e -> loadAllActivities());
            buttonPanel.add(allActivitiesButton);

            JButton myRegistrationsButton = new JButton("我的报名");
            UITheme.styleSecondaryButton(myRegistrationsButton);
            myRegistrationsButton.addActionListener(e -> loadMyRegistrations());
            buttonPanel.add(myRegistrationsButton);

            JButton registerButton = new JButton("报名活动");
            UITheme.stylePrimaryButton(registerButton);
            registerButton.addActionListener(e -> registerActivity());
            buttonPanel.add(registerButton);

            JButton cancelButton = new JButton("取消报名");
            UITheme.styleSecondaryButton(cancelButton);
            cancelButton.addActionListener(e -> cancelRegistration());
            buttonPanel.add(cancelButton);
        }

        footerPanel.add(buttonPanel, BorderLayout.EAST);
        return footerPanel;
    }

    private void refreshCurrentList() {
        if (showingMyRegistrations) {
            loadMyRegistrations();
        } else {
            loadAllActivities();
        }
    }

    private void loadAllActivities() {
        try {
            showingMyRegistrations = false;
            listTitleLabel.setText("全部活动");
            sourceActivities = activityService.findAll();
            applySearchAndSort();
        } catch (SQLException e) {
            showError("加载活动列表失败，请检查数据库连接");
            LogUtil.log(e);
        }
    }

    private void loadMyRegistrations() {
        try {
            showingMyRegistrations = true;
            listTitleLabel.setText("我的报名");
            sourceActivities = activityService.findMyRegistrations(currentUser);
            applySearchAndSort();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("加载我的报名失败，请检查数据库连接");
            LogUtil.log(e);
        }
    }

    private void applySearchAndSort() {
        String keyword = keywordField.getText().trim().toLowerCase();
        activities = new ArrayList<>();

        for (Activity activity : sourceActivities) {
            if (keyword.isEmpty() || containsKeyword(activity, keyword)) {
                activities.add(activity);
            }
        }

        activities.sort(getSelectedComparator());
        fillTable();
        updateStats();
    }

    private boolean containsKeyword(Activity activity, String keyword) {
        return contains(activity.getTitle(), keyword)
                || contains(activity.getClubName(), keyword)
                || contains(activity.getLocation(), keyword)
                || contains(activity.getDescription(), keyword);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    private Comparator<Activity> getSelectedComparator() {
        String sortType = (String) sortBox.getSelectedItem();
        if ("按活动时间降序".equals(sortType)) {
            return Comparator.comparing(Activity::getActivityTime, Comparator.nullsLast(Comparator.reverseOrder()));
        }
        if ("按报名人数降序".equals(sortType)) {
            return Comparator.comparing(Activity::getRegisteredCount).reversed();
        }
        if ("按剩余名额降序".equals(sortType)) {
            return Comparator.comparing(this::getRemainCount).reversed();
        }
        return Comparator.comparing(Activity::getActivityTime, Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private int getRemainCount(Activity activity) {
        return activity.getMaxCount() - activity.getRegisteredCount();
    }

    private void fillTable() {
        tableModel.setRowCount(0);
        for (Activity activity : activities) {
            tableModel.addRow(new Object[]{
                    activity.getId(),
                    activity.getTitle(),
                    activity.getClubName(),
                    formatDateTime(activity.getActivityTime()),
                    activity.getLocation(),
                    activity.getRegisteredCount() + "/" + activity.getMaxCount(),
                    activity.getDescription()
            });
        }
    }

    private void updateStats() {
        int totalActivities = activities.size();
        int totalRegistrations = 0;
        int totalRemain = 0;

        for (Activity activity : activities) {
            totalRegistrations += activity.getRegisteredCount();
            totalRemain += getRemainCount(activity);
        }

        statsLabel.setText("统计：活动 " + totalActivities + " 个，报名 " + totalRegistrations
                + " 人次，剩余名额 " + totalRemain + " 个");
    }

    private void addActivity() {
        Activity activity = showActivityDialog(null);
        if (activity == null) {
            return;
        }

        try {
            activityService.addActivity(activity, currentUser);
            showMessage("活动发布成功");
            loadAllActivities();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("发布活动失败，请稍后重试");
            LogUtil.log(e);
        }
    }

    private void updateActivity() {
        Activity selectedActivity = getSelectedActivity();
        if (selectedActivity == null) {
            showWarning("请先选择要修改的活动");
            return;
        }

        Activity updatedActivity = showActivityDialog(selectedActivity);
        if (updatedActivity == null) {
            return;
        }
        updatedActivity.setId(selectedActivity.getId());

        try {
            activityService.updateActivity(updatedActivity, currentUser);
            showMessage("活动修改成功");
            loadAllActivities();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("修改活动失败，请稍后重试");
            LogUtil.log(e);
        }
    }

    private void deleteActivity() {
        Activity selectedActivity = getSelectedActivity();
        if (selectedActivity == null) {
            showWarning("请先选择要删除的活动");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定要删除活动【" + selectedActivity.getTitle() + "】吗？相关报名记录也会被删除。",
                "确认删除",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            activityService.deleteActivity(selectedActivity.getId(), currentUser);
            showMessage("活动删除成功");
            loadAllActivities();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("删除活动失败，请稍后重试");
            LogUtil.log(e);
        }
    }

    private void registerActivity() {
        Activity selectedActivity = getSelectedActivity();
        if (selectedActivity == null) {
            showWarning("请先选择要报名的活动");
            return;
        }

        try {
            activityService.registerActivity(selectedActivity.getId(), currentUser);
            showMessage("报名成功");
            loadAllActivities();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("报名失败，请稍后重试");
            LogUtil.log(e);
        }
    }

    private void cancelRegistration() {
        Activity selectedActivity = getSelectedActivity();
        if (selectedActivity == null) {
            showWarning("请先选择要取消报名的活动");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定要取消报名【" + selectedActivity.getTitle() + "】吗？",
                "确认取消报名",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            activityService.cancelRegistration(selectedActivity.getId(), currentUser);
            showMessage("取消报名成功");
            refreshCurrentList();
        } catch (BusinessException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("取消报名失败，请稍后重试");
            LogUtil.log(e);
        }
    }

    private Activity showActivityDialog(Activity source) {
        JTextField titleField = new JTextField(22);
        JTextField clubNameField = new JTextField(22);
        JTextField timeField = new JTextField(22);
        JTextField locationField = new JTextField(22);
        JTextField maxCountField = new JTextField(22);
        JTextField descriptionField = new JTextField(22);

        UITheme.styleField(titleField);
        UITheme.styleField(clubNameField);
        UITheme.styleField(timeField);
        UITheme.styleField(locationField);
        UITheme.styleField(maxCountField);
        UITheme.styleField(descriptionField);

        if (source != null) {
            titleField.setText(source.getTitle());
            clubNameField.setText(source.getClubName());
            timeField.setText(formatDateTime(source.getActivityTime()));
            locationField.setText(source.getLocation());
            maxCountField.setText(String.valueOf(source.getMaxCount()));
            descriptionField.setText(source.getDescription());
        } else {
            timeField.setText(LocalDateTime.now().plusDays(1).format(DATE_TIME_FORMATTER));
        }

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(panel, gbc, 0, "活动名称：", titleField);
        addFormRow(panel, gbc, 1, "社团名称：", clubNameField);
        addFormRow(panel, gbc, 2, "活动时间：", timeField);
        addFormRow(panel, gbc, 3, "活动地点：", locationField);
        addFormRow(panel, gbc, 4, "人数上限：", maxCountField);
        addFormRow(panel, gbc, 5, "活动说明：", descriptionField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                source == null ? "发布活动" : "修改活动",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            Activity activity = new Activity();
            activity.setTitle(titleField.getText().trim());
            activity.setClubName(clubNameField.getText().trim());
            activity.setActivityTime(LocalDateTime.parse(timeField.getText().trim(), DATE_TIME_FORMATTER));
            activity.setLocation(locationField.getText().trim());
            activity.setMaxCount(Integer.parseInt(maxCountField.getText().trim()));
            activity.setDescription(descriptionField.getText().trim());
            return activity;
        } catch (DateTimeParseException e) {
            showWarning("活动时间格式应为：yyyy-MM-dd HH:mm，例如 2026-06-20 19:00");
        } catch (NumberFormatException e) {
            showWarning("人数上限必须填写数字");
        }
        return null;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private Activity getSelectedActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        int modelRow = activityTable.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= activities.size()) {
            return null;
        }
        return activities.get(modelRow);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_FORMATTER);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "错误", JOptionPane.ERROR_MESSAGE);
    }
}
