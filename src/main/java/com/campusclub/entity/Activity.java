package com.campusclub.entity;

import java.time.LocalDateTime;

public class Activity {
    private Integer id;
    private String title;
    private String clubName;
    private LocalDateTime activityTime;
    private String location;
    private Integer maxCount;
    private String description;
    private Integer createUserId;
    private LocalDateTime createTime;
    private Integer registeredCount;

    public Activity() {
    }

    public Activity(Integer id, String title, String clubName, LocalDateTime activityTime, String location,
                    Integer maxCount, String description, Integer createUserId, LocalDateTime createTime,
                    Integer registeredCount) {
        this.id = id;
        this.title = title;
        this.clubName = clubName;
        this.activityTime = activityTime;
        this.location = location;
        this.maxCount = maxCount;
        this.description = description;
        this.createUserId = createUserId;
        this.createTime = createTime;
        this.registeredCount = registeredCount;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public LocalDateTime getActivityTime() {
        return activityTime;
    }

    public void setActivityTime(LocalDateTime activityTime) {
        this.activityTime = activityTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(Integer maxCount) {
        this.maxCount = maxCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(Integer createUserId) {
        this.createUserId = createUserId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getRegisteredCount() {
        return registeredCount == null ? 0 : registeredCount;
    }

    public void setRegisteredCount(Integer registeredCount) {
        this.registeredCount = registeredCount;
    }
}
