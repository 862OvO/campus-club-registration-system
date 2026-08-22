package com.campusclub.dao;

import com.campusclub.entity.Activity;
import com.campusclub.utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ActivityDao {
    public enum RegistrationResult {
        SUCCESS,
        ACTIVITY_NOT_FOUND,
        ALREADY_REGISTERED,
        FULL
    }

    public List<Activity> findAll() throws SQLException {
        String sql = """
                SELECT a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                       a.description, a.create_user_id, a.create_time,
                       COUNT(r.id) AS registered_count
                FROM activities a
                LEFT JOIN registrations r ON a.id = r.activity_id AND r.status = '已报名'
                GROUP BY a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                         a.description, a.create_user_id, a.create_time
                ORDER BY a.activity_time
                """;

        List<Activity> activities = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                activities.add(mapActivity(resultSet));
            }
        }
        return activities;
    }

    public List<Activity> findRegisteredByUser(int userId) throws SQLException {
        String sql = """
                SELECT a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                       a.description, a.create_user_id, a.create_time,
                       COUNT(all_r.id) AS registered_count
                FROM activities a
                INNER JOIN registrations my_r ON a.id = my_r.activity_id
                LEFT JOIN registrations all_r ON a.id = all_r.activity_id AND all_r.status = '已报名'
                WHERE my_r.user_id = ? AND my_r.status = '已报名'
                GROUP BY a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                         a.description, a.create_user_id, a.create_time
                ORDER BY a.activity_time
                """;

        List<Activity> activities = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    activities.add(mapActivity(resultSet));
                }
            }
        }
        return activities;
    }

    public Activity findById(int id) throws SQLException {
        String sql = """
                SELECT a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                       a.description, a.create_user_id, a.create_time,
                       COUNT(r.id) AS registered_count
                FROM activities a
                LEFT JOIN registrations r ON a.id = r.activity_id AND r.status = '已报名'
                WHERE a.id = ?
                GROUP BY a.id, a.title, a.club_name, a.activity_time, a.location, a.max_count,
                         a.description, a.create_user_id, a.create_time
                """;

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapActivity(resultSet);
                }
            }
        }
        return null;
    }

    public int addActivity(Activity activity) throws SQLException {
        String sql = """
                INSERT INTO activities (title, club_name, activity_time, location, max_count, description, create_user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillActivityStatement(statement, activity);
            statement.setInt(7, activity.getCreateUserId());
            return statement.executeUpdate();
        }
    }

    public int updateActivity(Activity activity) throws SQLException {
        String sql = """
                UPDATE activities
                SET title = ?, club_name = ?, activity_time = ?, location = ?, max_count = ?, description = ?
                WHERE id = ?
                """;

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillActivityStatement(statement, activity);
            statement.setInt(7, activity.getId());
            return statement.executeUpdate();
        }
    }

    public int deleteActivity(int id) throws SQLException {
        String deleteRegistrationsSql = "DELETE FROM registrations WHERE activity_id = ?";
        String deleteActivitySql = "DELETE FROM activities WHERE id = ?";

        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement deleteRegistrations = connection.prepareStatement(deleteRegistrationsSql);
                 PreparedStatement deleteActivity = connection.prepareStatement(deleteActivitySql)) {
                deleteRegistrations.setInt(1, id);
                deleteRegistrations.executeUpdate();

                deleteActivity.setInt(1, id);
                int count = deleteActivity.executeUpdate();
                connection.commit();
                return count;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public boolean hasRegistered(int userId, int activityId) throws SQLException {
        String sql = "SELECT id FROM registrations WHERE user_id = ? AND activity_id = ? AND status = '已报名'";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, activityId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public RegistrationResult registerActivitySafely(int userId, int activityId) throws SQLException {
        String lockActivitySql = """
                SELECT max_count,
                       (SELECT COUNT(*) FROM registrations
                        WHERE activity_id = ? AND status = '已报名') AS registered_count
                FROM activities
                WHERE id = ?
                FOR UPDATE
                """;
        String existingSql = """
                SELECT id FROM registrations
                WHERE user_id = ? AND activity_id = ? AND status = '已报名'
                """;
        String insertSql = "INSERT INTO registrations (user_id, activity_id, status) VALUES (?, ?, '已报名')";

        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int maxCount;
                int registeredCount;
                try (PreparedStatement lockActivity = connection.prepareStatement(lockActivitySql)) {
                    lockActivity.setInt(1, activityId);
                    lockActivity.setInt(2, activityId);
                    try (ResultSet resultSet = lockActivity.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return RegistrationResult.ACTIVITY_NOT_FOUND;
                        }
                        maxCount = resultSet.getInt("max_count");
                        registeredCount = resultSet.getInt("registered_count");
                    }
                }

                try (PreparedStatement existing = connection.prepareStatement(existingSql)) {
                    existing.setInt(1, userId);
                    existing.setInt(2, activityId);
                    try (ResultSet resultSet = existing.executeQuery()) {
                        if (resultSet.next()) {
                            connection.rollback();
                            return RegistrationResult.ALREADY_REGISTERED;
                        }
                    }
                }

                if (registeredCount >= maxCount) {
                    connection.rollback();
                    return RegistrationResult.FULL;
                }

                try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                    insert.setInt(1, userId);
                    insert.setInt(2, activityId);
                    insert.executeUpdate();
                }
                connection.commit();
                return RegistrationResult.SUCCESS;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public int countRegistrations(int activityId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registrations WHERE activity_id = ? AND status = '已报名'";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, activityId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    public int cancelRegistration(int userId, int activityId) throws SQLException {
        String sql = "DELETE FROM registrations WHERE user_id = ? AND activity_id = ? AND status = '已报名'";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, activityId);
            return statement.executeUpdate();
        }
    }

    private void fillActivityStatement(PreparedStatement statement, Activity activity) throws SQLException {
        statement.setString(1, activity.getTitle());
        statement.setString(2, activity.getClubName());
        statement.setTimestamp(3, Timestamp.valueOf(activity.getActivityTime()));
        statement.setString(4, activity.getLocation());
        statement.setInt(5, activity.getMaxCount());
        statement.setString(6, activity.getDescription());
    }

    private Activity mapActivity(ResultSet resultSet) throws SQLException {
        Timestamp activityTime = resultSet.getTimestamp("activity_time");
        Timestamp createTime = resultSet.getTimestamp("create_time");

        return new Activity(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("club_name"),
                activityTime == null ? null : activityTime.toLocalDateTime(),
                resultSet.getString("location"),
                resultSet.getInt("max_count"),
                resultSet.getString("description"),
                resultSet.getInt("create_user_id"),
                createTime == null ? null : createTime.toLocalDateTime(),
                resultSet.getInt("registered_count")
        );
    }
}
