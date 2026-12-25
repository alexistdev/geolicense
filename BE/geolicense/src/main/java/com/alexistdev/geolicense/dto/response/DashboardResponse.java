/*
 * Copyright (c) 2026.
 * Project: Geolicense
 * Author: Alexsander Hendra Wijaya
 * Github: https://github.com/alexistdev
 * Email: alexistdev@gmail.com
 */

package com.alexistdev.geolicense.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long activeLicenses,
        BigDecimal totalRevenue,
        long pendingClearances,
        long registeredUsers,
        List<RecentLicenseItem> recentLicenses,
        List<PendingInvoiceItem> pendingInvoices,
        List<Object> onlineUsers
) {
    public record RecentLicenseItem(
            String key,
            String holder,
            String plan,
            String status
    ) {}

    public record PendingInvoiceItem(
            String id,
            String number,
            BigDecimal total,
            String customer
    ) {}
}
