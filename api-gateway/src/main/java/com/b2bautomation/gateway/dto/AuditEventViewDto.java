package com.b2bautomation.gateway.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class AuditEventViewDto {

    private String id;
    private String entityType;
    private Long entityId;
    private String action;
    private Long performedBy;
    private String performedByUsername;
    private Map<String, Object> details;
    private LocalDateTime createdAt;

    public AuditEventViewDto() {
    }

    public String getId() {
        return id;
    }

    public String getEntityType() {
        return entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getAction() {
        return action;
    }

    public Long getPerformedBy() {
        return performedBy;
    }

    public String getPerformedByUsername() {
        return performedByUsername;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void setPerformedBy(Long performedBy) {
        this.performedBy = performedBy;
    }

    public void setPerformedByUsername(String performedByUsername) {
        this.performedByUsername = performedByUsername;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}