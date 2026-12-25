/*
 * Copyright (c) 2026.
 * Project: Geolicense
 * Author: Alexsander Hendra Wijaya
 * Github: https://github.com/alexistdev
 * Email: alexistdev@gmail.com
 */

package com.alexistdev.geolicense.services;

import com.alexistdev.geolicense.dto.response.DashboardResponse;
import com.alexistdev.geolicense.models.entity.*;
import com.alexistdev.geolicense.models.repository.InvoiceRepo;
import com.alexistdev.geolicense.models.repository.LicenseRepo;
import com.alexistdev.geolicense.models.repository.UserRepo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DashboardServiceTest {

    @Mock
    private LicenseRepo licenseRepo;

    @Mock
    private InvoiceRepo invoiceRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private DashboardService dashboardService;

    // ── helpers ───────────────────────────────────────────────────────────────

    private License buildLicense(String key, String holderName, String planName, LicenseStatus status) {
        User user = new User();
        user.setFullName(holderName);

        LicensePlan plan = new LicensePlan();
        plan.setName(planName);

        License license = new License();
        license.setLicenseKey(key);
        license.setUser(user);
        license.setLicensePlan(plan);
        license.setStatus(status);
        license.setIssuedAt(LocalDateTime.now());
        license.setExpiresAt(LocalDateTime.now().plusDays(30));
        return license;
    }

    private Invoice buildInvoice(String invoiceNumber, BigDecimal totalAmount, String customerName) {
        User user = new User();
        user.setFullName(customerName);

        Orders orders = new Orders();
        orders.setUser(user);

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setTotalAmount(totalAmount);
        invoice.setOrders(orders);
        invoice.setStatus(InvoiceStatus.AWAITING_VERIFICATION);
        invoice.setIssuedAt(LocalDateTime.now());
        return invoice;
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("1. Should return correct stats when data exists")
    void testGetAdminDashboard_returnsCorrectStats() {
        when(licenseRepo.countByStatusAndIsDeletedFalse(LicenseStatus.ACTIVE)).thenReturn(10L);
        when(invoiceRepo.sumTotalAmountByStatus(InvoiceStatus.PAID)).thenReturn(new BigDecimal("500000.00"));
        when(invoiceRepo.countByStatusAndIsDeletedFalse(InvoiceStatus.AWAITING_VERIFICATION)).thenReturn(3L);
        when(userRepo.countByRoleNot(Role.ADMIN)).thenReturn(12L);
        when(licenseRepo.findRecentLicenses(any())).thenReturn(List.of());
        when(invoiceRepo.findRecentByStatus(eq(InvoiceStatus.AWAITING_VERIFICATION), any())).thenReturn(List.of());

        DashboardResponse result = dashboardService.getAdminDashboard();

        assertEquals(10L, result.activeLicenses());
        assertEquals(0, new BigDecimal("500000.00").compareTo(result.totalRevenue()));
        assertEquals(3L, result.pendingClearances());
        assertEquals(12L, result.registeredUsers());
    }

    @Test
    @Order(2)
    @DisplayName("2. Should return zero stats when database is empty")
    void testGetAdminDashboard_zeroStats() {
        when(licenseRepo.countByStatusAndIsDeletedFalse(LicenseStatus.ACTIVE)).thenReturn(0L);
        when(invoiceRepo.sumTotalAmountByStatus(InvoiceStatus.PAID)).thenReturn(BigDecimal.ZERO);
        when(invoiceRepo.countByStatusAndIsDeletedFalse(InvoiceStatus.AWAITING_VERIFICATION)).thenReturn(0L);
        when(userRepo.countByRoleNot(Role.ADMIN)).thenReturn(0L);
        when(licenseRepo.findRecentLicenses(any())).thenReturn(List.of());
        when(invoiceRepo.findRecentByStatus(eq(InvoiceStatus.AWAITING_VERIFICATION), any())).thenReturn(List.of());

        DashboardResponse result = dashboardService.getAdminDashboard();

        assertEquals(0L, result.activeLicenses());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.totalRevenue()));
        assertEquals(0L, result.pendingClearances());
        assertEquals(0L, result.registeredUsers());
        assertTrue(result.recentLicenses().isEmpty());
        assertTrue(result.pendingInvoices().isEmpty());
    }

    @Test
    @Order(3)
    @DisplayName("3. Should correctly map recent licenses to RecentLicenseItem")
    void testGetAdminDashboard_mapsRecentLicenses() {
        List<License> licenses = List.of(
                buildLicense("GEOLIC-XXXX-001", "Budi Santoso", "FREE GeoPOStik", LicenseStatus.ACTIVE),
                buildLicense("GEOLIC-XXXX-002", "Siti Rahma",  "PRO GeoBill",    LicenseStatus.SUSPENDED)
        );

        when(licenseRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(2L);
        when(invoiceRepo.sumTotalAmountByStatus(any())).thenReturn(BigDecimal.ZERO);
        when(invoiceRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(userRepo.countByRoleNot(any())).thenReturn(2L);
        when(licenseRepo.findRecentLicenses(any())).thenReturn(licenses);
        when(invoiceRepo.findRecentByStatus(any(), any())).thenReturn(List.of());

        DashboardResponse result = dashboardService.getAdminDashboard();

        assertEquals(2, result.recentLicenses().size());

        DashboardResponse.RecentLicenseItem first = result.recentLicenses().get(0);
        assertEquals("GEOLIC-XXXX-001", first.key());
        assertEquals("Budi Santoso",    first.holder());
        assertEquals("FREE GeoPOStik",  first.plan());
        assertEquals("ACTIVE",          first.status());

        DashboardResponse.RecentLicenseItem second = result.recentLicenses().get(1);
        assertEquals("GEOLIC-XXXX-002", second.key());
        assertEquals("SUSPENDED",       second.status());
    }

    @Test
    @Order(4)
    @DisplayName("4. Should correctly map pending invoices to PendingInvoiceItem")
    void testGetAdminDashboard_mapsPendingInvoices() {
        UUID invoiceId = UUID.randomUUID();
        Invoice invoice = buildInvoice("INV-2026-001", new BigDecimal("150000.00"), "Andi Wijaya");
        invoice.setId(invoiceId);

        when(licenseRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(invoiceRepo.sumTotalAmountByStatus(any())).thenReturn(BigDecimal.ZERO);
        when(invoiceRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(1L);
        when(userRepo.countByRoleNot(any())).thenReturn(0L);
        when(licenseRepo.findRecentLicenses(any())).thenReturn(List.of());
        when(invoiceRepo.findRecentByStatus(eq(InvoiceStatus.AWAITING_VERIFICATION), any()))
                .thenReturn(List.of(invoice));

        DashboardResponse result = dashboardService.getAdminDashboard();

        assertEquals(1, result.pendingInvoices().size());

        DashboardResponse.PendingInvoiceItem item = result.pendingInvoices().get(0);
        assertEquals(invoiceId.toString(),              item.id());
        assertEquals("INV-2026-001",                    item.number());
        assertEquals(0, new BigDecimal("150000.00").compareTo(item.total()));
        assertEquals("Andi Wijaya",                     item.customer());
    }

    @Test
    @Order(5)
    @DisplayName("5. Should always return empty list for onlineUsers")
    void testGetAdminDashboard_onlineUsersAlwaysEmpty() {
        when(licenseRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(invoiceRepo.sumTotalAmountByStatus(any())).thenReturn(BigDecimal.ZERO);
        when(invoiceRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(userRepo.countByRoleNot(any())).thenReturn(0L);
        when(licenseRepo.findRecentLicenses(any())).thenReturn(List.of());
        when(invoiceRepo.findRecentByStatus(any(), any())).thenReturn(List.of());

        DashboardResponse result = dashboardService.getAdminDashboard();

        assertNotNull(result.onlineUsers());
        assertTrue(result.onlineUsers().isEmpty());
    }

    @Test
    @Order(6)
    @DisplayName("6. Should limit recent licenses to RECENT_LIMIT (top 5)")
    void testGetAdminDashboard_passesCorrectPageableToLicenseRepo() {
        when(licenseRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(invoiceRepo.sumTotalAmountByStatus(any())).thenReturn(BigDecimal.ZERO);
        when(invoiceRepo.countByStatusAndIsDeletedFalse(any())).thenReturn(0L);
        when(userRepo.countByRoleNot(any())).thenReturn(0L);
        when(licenseRepo.findRecentLicenses(eq(PageRequest.of(0, 5)))).thenReturn(List.of());
        when(invoiceRepo.findRecentByStatus(any(), eq(PageRequest.of(0, 5)))).thenReturn(List.of());

        dashboardService.getAdminDashboard();

        // Verifikasi bahwa PageRequest(0, 5) yang dikirim — tidak lebih, tidak kurang
        org.mockito.Mockito.verify(licenseRepo).findRecentLicenses(PageRequest.of(0, 5));
        org.mockito.Mockito.verify(invoiceRepo).findRecentByStatus(
                InvoiceStatus.AWAITING_VERIFICATION, PageRequest.of(0, 5));
    }
}
