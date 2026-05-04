package com.b2bautomation.gateway.dto;

import jakarta.validation.constraints.Size;

public class ChangeOrderStatusForm {

    private Long changedBy;

    @Size(max = 500)
    private String comment;

    public ChangeOrderStatusForm() {
    }

    public Long getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(Long changedBy) {
        this.changedBy = changedBy;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
