package com.b2bautomation.gateway.util;

import org.springframework.stereotype.Component;

@Component("uiBadgeUtils")
public class UiBadgeUtils {

    public String quoteStatusBadge(String status) {
        if (status == null) {
            return "bg-secondary";
        }

        return switch (status) {
            case "DRAFT" -> "bg-secondary";
            case "SUBMITTED" -> "bg-warning text-dark";
            case "APPROVED" -> "bg-success";
            case "REJECTED" -> "bg-danger";
            case "EXPIRED" -> "bg-dark";
            default -> "bg-secondary";
        };
    }

    public String orderStatusBadge(String status) {
        if (status == null) {
            return "bg-secondary";
        }

        return switch (status) {
            case "CREATED" -> "bg-secondary";
            case "IN_PROGRESS" -> "bg-primary";
            case "COMPLETED" -> "bg-success";
            case "CANCELLED" -> "bg-danger";
            default -> "bg-secondary";
        };
    }

    public String activeInactiveBadge(Boolean active) {
        if (Boolean.TRUE.equals(active)) {
            return "bg-success";
        }
        return "bg-danger";
    }

    public String readUnreadBadge(Boolean isRead) {
        if (Boolean.TRUE.equals(isRead)) {
            return "bg-success";
        }
        return "bg-warning text-dark";
    }
}