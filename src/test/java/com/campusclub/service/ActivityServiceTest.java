package com.campusclub.service;

import com.campusclub.dao.ActivityDao;
import com.campusclub.entity.Activity;
import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActivityServiceTest {
    private final User student = new User(2, "student", "hash", "演示学生", "student", null);
    private final User admin = new User(1, "admin", "hash", "演示管理员", "admin", null);

    @Test
    void registersStudentWhenCapacityIsAvailable() throws Exception {
        ActivityDao activityDao = mock(ActivityDao.class);
        when(activityDao.registerActivitySafely(2, 10)).thenReturn(ActivityDao.RegistrationResult.SUCCESS);

        assertDoesNotThrow(() -> new ActivityService(activityDao).registerActivity(10, student));
        verify(activityDao).registerActivitySafely(2, 10);
    }

    @Test
    void reportsFullActivity() throws Exception {
        ActivityDao activityDao = mock(ActivityDao.class);
        when(activityDao.registerActivitySafely(2, 10)).thenReturn(ActivityDao.RegistrationResult.FULL);

        assertThrows(BusinessException.class,
                () -> new ActivityService(activityDao).registerActivity(10, student));
    }

    @Test
    void preventsCapacityBelowCurrentRegistrations() throws Exception {
        ActivityDao activityDao = mock(ActivityDao.class);
        when(activityDao.countRegistrations(10)).thenReturn(8);
        Activity activity = new Activity(10, "测试活动", "测试社团", LocalDateTime.now().plusDays(2),
                "活动中心", 5, "测试说明", 1, null, 8);

        assertThrows(BusinessException.class,
                () -> new ActivityService(activityDao).updateActivity(activity, admin));
    }
}
