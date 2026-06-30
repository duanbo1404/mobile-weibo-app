package com.example.mobileweibo.model;

public class ReportBean {
    private int id;
    private int reporterId;
    private String reporterName;
    private int targetPostId;
    private String postContent;
    private String reason;
    private int status;
    private String createdAt;
    private String handledAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getReporterId() {
        return reporterId;
    }

    public void setReporterId(int reporterId) {
        this.reporterId = reporterId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public int getTargetPostId() {
        return targetPostId;
    }

    public void setTargetPostId(int targetPostId) {
        this.targetPostId = targetPostId;
    }

    public String getPostContent() {
        return postContent;
    }

    public void setPostContent(String postContent) {
        this.postContent = postContent;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(String handledAt) {
        this.handledAt = handledAt;
    }

    public String getStatusText() {
        if (status == 1) {
            return "已处理";
        }
        if (status == 2) {
            return "已驳回";
        }
        return "待审核";
    }
}
