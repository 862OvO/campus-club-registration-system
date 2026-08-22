package com.campusclub.service;

import com.campusclub.dao.UserDao;
import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;
import com.campusclub.utils.PasswordUtil;

import java.sql.SQLException;
import java.util.Objects;
import java.util.regex.Pattern;

public class UserService {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9_]{3,20}");
    private final UserDao userDao;

    public UserService() {
        this(new UserDao());
    }

    public UserService(UserDao userDao) {
        this.userDao = Objects.requireNonNull(userDao);
    }

    public User login(String username, String password) throws BusinessException, SQLException {
        if (isBlank(username) || isBlank(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        return user;
    }

    public void register(String username, String password, String realName) throws BusinessException, SQLException {
        if (isBlank(username) || isBlank(password) || isBlank(realName)) {
            throw new BusinessException("注册信息不能为空");
        }
        String normalizedUsername = username.trim();
        if (!USERNAME_PATTERN.matcher(normalizedUsername).matches()) {
            throw new BusinessException("用户名需为3至20位字母、数字或下划线");
        }
        if (password.length() < 8 || password.length() > 72) {
            throw new BusinessException("密码长度需为8至72位");
        }
        if (realName.trim().length() > 30) {
            throw new BusinessException("姓名不能超过30个字符");
        }
        if (userDao.findByUsername(normalizedUsername) != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRealName(realName.trim());
        user.setRole("student");
        userDao.addUser(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
