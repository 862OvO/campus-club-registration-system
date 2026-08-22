package com.campusclub.service;

import com.campusclub.dao.UserDao;
import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;
import com.campusclub.utils.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {
    @Test
    void logsInWithBcryptPassword() throws Exception {
        UserDao userDao = mock(UserDao.class);
        User stored = new User(1, "student", PasswordUtil.hash("student123"), "演示学生", "student", null);
        when(userDao.findByUsername("student")).thenReturn(stored);

        User user = new UserService(userDao).login(" student ", "student123");

        assertEquals("演示学生", user.getRealName());
    }

    @Test
    void rejectsWrongPassword() throws SQLException {
        UserDao userDao = mock(UserDao.class);
        User stored = new User(1, "student", PasswordUtil.hash("student123"), "演示学生", "student", null);
        when(userDao.findByUsername("student")).thenReturn(stored);

        assertThrows(BusinessException.class,
                () -> new UserService(userDao).login("student", "wrong-password"));
    }

    @Test
    void validatesAndHashesRegistrationPassword() throws Exception {
        UserDao userDao = mock(UserDao.class);
        when(userDao.findByUsername("new_user")).thenReturn(null);
        when(userDao.addUser(any(User.class))).thenReturn(1);

        new UserService(userDao).register("new_user", "secure123", "新同学");

        verify(userDao).addUser(org.mockito.ArgumentMatchers.argThat(user ->
                "new_user".equals(user.getUsername())
                        && PasswordUtil.matches("secure123", user.getPasswordHash())
                        && "student".equals(user.getRole())
        ));
    }
}
