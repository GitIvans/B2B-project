package com.b2bautomation.gateway.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UiBadgeUtilsTest {

    private final UiBadgeUtils uiBadgeUtils = new UiBadgeUtils();

    @Test
    void mapsQuoteStatusesToBootstrapBadges() {
        assertThat(uiBadgeUtils.quoteStatusBadge("DRAFT")).isEqualTo("bg-secondary");
        assertThat(uiBadgeUtils.quoteStatusBadge("SUBMITTED")).isEqualTo("bg-warning text-dark");
        assertThat(uiBadgeUtils.quoteStatusBadge("APPROVED")).isEqualTo("bg-success");
        assertThat(uiBadgeUtils.quoteStatusBadge("REJECTED")).isEqualTo("bg-danger");
        assertThat(uiBadgeUtils.quoteStatusBadge("EXPIRED")).isEqualTo("bg-dark");
        assertThat(uiBadgeUtils.quoteStatusBadge("UNKNOWN")).isEqualTo("bg-secondary");
        assertThat(uiBadgeUtils.quoteStatusBadge(null)).isEqualTo("bg-secondary");
    }

    @Test
    void mapsOrderStatusesToBootstrapBadges() {
        assertThat(uiBadgeUtils.orderStatusBadge("CREATED")).isEqualTo("bg-secondary");
        assertThat(uiBadgeUtils.orderStatusBadge("IN_PROGRESS")).isEqualTo("bg-primary");
        assertThat(uiBadgeUtils.orderStatusBadge("COMPLETED")).isEqualTo("bg-success");
        assertThat(uiBadgeUtils.orderStatusBadge("CANCELLED")).isEqualTo("bg-danger");
        assertThat(uiBadgeUtils.orderStatusBadge("UNKNOWN")).isEqualTo("bg-secondary");
        assertThat(uiBadgeUtils.orderStatusBadge(null)).isEqualTo("bg-secondary");
    }

    @Test
    void mapsBooleanBadges() {
        assertThat(uiBadgeUtils.activeInactiveBadge(true)).isEqualTo("bg-success");
        assertThat(uiBadgeUtils.activeInactiveBadge(false)).isEqualTo("bg-danger");
        assertThat(uiBadgeUtils.activeInactiveBadge(null)).isEqualTo("bg-danger");
        assertThat(uiBadgeUtils.readUnreadBadge(true)).isEqualTo("bg-success");
        assertThat(uiBadgeUtils.readUnreadBadge(false)).isEqualTo("bg-warning text-dark");
        assertThat(uiBadgeUtils.readUnreadBadge(null)).isEqualTo("bg-warning text-dark");
    }
}
