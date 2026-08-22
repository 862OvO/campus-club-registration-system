package com.campusclub.service;

import com.campusclub.dao.ActivityDao;
import com.campusclub.entity.Activity;
import com.campusclub.entity.User;
import com.campusclub.exception.BusinessException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ActivityService {
    private final ActivityDao activityDao;

    public ActivityService() {
        this(new ActivityDao());
    }

    public ActivityService(ActivityDao activityDao) {
        this.activityDao = Objects.requireNonNull(activityDao);
    }

    public List<Activity> findAll() throws SQLException {
        return activityDao.findAll();
    }

    public List<Activity> findMyRegistrations(User currentUser) throws BusinessException, SQLException {
        checkStudent(currentUser);
        return activityDao.findRegisteredByUser(currentUser.getId());
    }

    public void addActivity(Activity activity, User currentUser) throws BusinessException, SQLException {
        checkAdmin(currentUser);
        validateActivity(activity);
        activity.setCreateUserId(currentUser.getId());
        activityDao.addActivity(activity);
    }

    public void updateActivity(Activity activity, User currentUser) throws BusinessException, SQLException {
        checkAdmin(currentUser);
        if (activity.getId() == null) {
            throw new BusinessException("请选择要修改的活动");
        }
        validateActivity(activity);
        int registeredCount = activityDao.countRegistrations(activity.getId());
        if (activity.getMaxCount() < registeredCount) {
            throw new BusinessException("人数上限不能小于当前已报名人数 " + registeredCount);
        }
        activityDao.updateActivity(activity);
    }

    public void deleteActivity(int activityId, User currentUser) throws BusinessException, SQLException {
        checkAdmin(currentUser);
        if (activityId <= 0) {
            throw new BusinessException("请选择要删除的活动");
        }
        activityDao.deleteActivity(activityId);
    }

    public void registerActivity(int activityId, User currentUser) throws BusinessException, SQLException {
        checkStudent(currentUser);

        ActivityDao.RegistrationResult result = activityDao.registerActivitySafely(currentUser.getId(), activityId);
        switch (result) {
            case SUCCESS -> {
                return;
            }
            case ACTIVITY_NOT_FOUND -> throw new BusinessException("活动不存在");
            case ALREADY_REGISTERED -> throw new BusinessException("你已经报名过该活动");
            case FULL -> throw new BusinessException("该活动报名人数已满");
        }
    }

    public void cancelRegistration(int activityId, User currentUser) throws BusinessException, SQLException {
        checkStudent(currentUser);
        if (!activityDao.hasRegistered(currentUser.getId(), activityId)) {
            throw new BusinessException("你尚未报名该活动");
        }

        int count = activityDao.cancelRegistration(currentUser.getId(), activityId);
        if (count == 0) {
            throw new BusinessException("取消报名失败，请刷新后重试");
        }
    }

    private void validateActivity(Activity activity) throws BusinessException {
        if (isBlank(activity.getTitle()) || isBlank(activity.getClubName())
                || isBlank(activity.getLocation()) || activity.getActivityTime() == null) {
            throw new BusinessException("活动名称、社团名称、时间和地点不能为空");
        }
        if (activity.getMaxCount() == null || activity.getMaxCount() <= 0) {
            throw new BusinessException("人数上限必须大于0");
        }
        if (activity.getActivityTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("活动时间不能早于当前时间");
        }
    }

    private void checkAdmin(User user) throws BusinessException {
        if (user == null || !user.isAdmin()) {
            throw new BusinessException("只有管理员可以执行该操作");
        }
    }

    private void checkStudent(User user) throws BusinessException {
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        if (user.isAdmin()) {
            throw new BusinessException("该操作仅学生可用");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
