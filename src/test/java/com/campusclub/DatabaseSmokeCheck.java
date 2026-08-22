package com.campusclub;

import com.campusclub.entity.User;
import com.campusclub.entity.Activity;
import com.campusclub.service.ActivityService;
import com.campusclub.service.UserService;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

/**
 * Manual integration check for the local demo database.
 */
public final class DatabaseSmokeCheck {
    private DatabaseSmokeCheck() {
    }

    public static void main(String[] args) throws Exception {
        UserService userService = new UserService();
        User admin = userService.login("admin", "admin123");
        User student = userService.login("student", "student123");
        ActivityService activityService = new ActivityService();
        var activities = activityService.findAll();
        int activityCount = activities.size();

        if (!admin.isAdmin() || student.isAdmin() || activityCount < 3) {
            throw new IllegalStateException("演示账号、角色或活动数据不符合预期");
        }

        Activity firstActivity = activities.get(0);
        activityService.registerActivity(firstActivity.getId(), student);
        try {
            boolean visibleInMyRegistrations = activityService.findMyRegistrations(student).stream()
                    .anyMatch(activity -> firstActivity.getId().equals(activity.getId()));
            if (!visibleInMyRegistrations) {
                throw new IllegalStateException("报名记录未出现在学生的报名列表中");
            }
        } finally {
            activityService.cancelRegistration(firstActivity.getId(), student);
        }

        AbandonedConnectionCleanupThread.checkedShutdown();
        System.out.println("Database smoke check passed: login, query, registration and cancellation.");
    }
}
