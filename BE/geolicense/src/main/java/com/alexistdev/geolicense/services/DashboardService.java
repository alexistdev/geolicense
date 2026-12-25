/*
 * Copyright (c) 2026.
 * Project: Geolicense
 * Author: Alexsander Hendra Wijaya
 * Github: https://github.com/alexistdev
 * Email: alexistdev@gmail.com
 */

package com.alexistdev.geolicense.services;

import com.alexistdev.geolicense.dto.response.DashboardResponse;
import com.alexistdev.geolicense.models.entity.InvoiceStatus;
import com.alexistdev.geolicense.models.entity.LicenseStatus;
import com.alexistdev.geolicense.models.entity.Role;
import com.alexistdev.geolicense.models.repository.InvoiceRepo;
import com.alexistdev.geolicense.models.repository.LicenseRepo;
import com.alexistdev.geolicense.models.repository.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class DashboardService {

    private static final int RECENT_LIMIT = 5;

    private final LicenseRepo licenseRepo;
    private final InvoiceRepo invoiceRepo;
    private final UserRepo userRepo;

    public DashboardService(LicenseRepo licenseRepo, InvoiceRepo invoiceRepo, UserRepo userRepo) {
        this.licenseRepo = licenseRepo;
        this.invoiceRepo = invoiceRepo;
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getAdminDashboard() {
        long activeLicenses = licenseRepo.countByStatusAndIsDeletedFalse(LicenseStatus.ACTIVE);

        BigDecimal totalRevenue = invoiceRepo.sumTotalAmountByStatus(InvoiceStatus.PAID);

        long pendingClearances = invoiceRepo.countByStatusAndIsDeletedFalse(InvoiceStatus.AWAITING_VERIFICATION);

        long registeredUsers = userRepo.countByRoleNot(Role.ADMIN);

        List<DashboardResponse.RecentLicenseItem> recentLicenses = licenseRepo
                .findRecentLicenses(PageRequest.of(0, RECENT_LIMIT))
                .stream()
                .map(l -> new DashboardResponse.RecentLicenseItem(
                        l.getLicenseKey(),
                        l.getUser().getFullName(),
                        l.getLicensePlan().getName(),
                        l.getStatus().name()
                ))
                .toList();

        List<DashboardResponse.PendingInvoiceItem> pendingInvoices = invoiceRepo
                .findRecentByStatus(InvoiceStatus.AWAITING_VERIFICATION, PageRequest.of(0, RECENT_LIMIT))
                .stream()
                .map(inv -> new DashboardResponse.PendingInvoiceItem(
                        inv.getId().toString(),
                        inv.getInvoiceNumber(),
                        inv.getTotalAmount(),
                        inv.getOrders().getUser().getFullName()
                ))
                .toList();

        return new DashboardResponse(
                activeLicenses,
                totalRevenue,
                pendingClearances,
                registeredUsers,
                recentLicenses,
                pendingInvoices,
                List.of()
        );
    }
}
