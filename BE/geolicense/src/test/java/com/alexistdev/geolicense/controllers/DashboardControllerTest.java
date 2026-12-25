/*
 * Copyright (c) 2026.
 * Project: Geolicense
 * Author: Alexsander Hendra Wijaya
 * Github: https://github.com/alexistdev
 * Email: alexistdev@gmail.com
 */

package com.alexistdev.geolicense.controllers;

import com.alexistdev.geolicense.dto.response.DashboardResponse;
import com.alexistdev.geolicense.exceptions.GlobalExceptionHandler;
import com.alexistdev.geolicense.services.DashboardService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(dashboardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private DashboardResponse buildDashboardResponse() {
        List<DashboardResponse.RecentLicenseItem> licenses = List.of(
                new DashboardResponse.RecentLicenseItem("GEOLIC-XXXX-001", "Budi Santoso", "FREE GeoPOStik", "ACTIVE"),
                new DashboardResponse.RecentLicenseItem("GEOLIC-XXXX-002", "Siti Rahma", "PRO GeoBill", "SUSPENDED")
        );
        List<DashboardResponse.PendingInvoiceItem> invoices = List.of(
                new DashboardResponse.PendingInvoiceItem("inv-uuid-001", "INV-2026-001", new BigDecimal("150000.00"), "Andi Wijaya")
        );
        return new DashboardResponse(10L, new BigDecimal("500000.00"), 3L, 12L, licenses, invoices, List.of());
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("1. GET /admin/dashboard returns 200 with status true")
    void testGetDashboard_returns200WithStatusTrue() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        verify(dashboardService, times(1)).getAdminDashboard();
    }

    @Test
    @Order(2)
    @DisplayName("2. GET /admin/dashboard returns correct stat fields")
    void testGetDashboard_returnsCorrectStatFields() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.activeLicenses").value(10))
                .andExpect(jsonPath("$.payload.totalRevenue").value(500000.00))
                .andExpect(jsonPath("$.payload.pendingClearances").value(3))
                .andExpect(jsonPath("$.payload.registeredUsers").value(12));
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /admin/dashboard returns mapped recentLicenses list")
    void testGetDashboard_returnsRecentLicenses() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.recentLicenses").isArray())
                .andExpect(jsonPath("$.payload.recentLicenses.length()").value(2))
                .andExpect(jsonPath("$.payload.recentLicenses[0].key").value("GEOLIC-XXXX-001"))
                .andExpect(jsonPath("$.payload.recentLicenses[0].holder").value("Budi Santoso"))
                .andExpect(jsonPath("$.payload.recentLicenses[0].plan").value("FREE GeoPOStik"))
                .andExpect(jsonPath("$.payload.recentLicenses[0].status").value("ACTIVE"));
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /admin/dashboard returns mapped pendingInvoices list")
    void testGetDashboard_returnsPendingInvoices() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.pendingInvoices").isArray())
                .andExpect(jsonPath("$.payload.pendingInvoices.length()").value(1))
                .andExpect(jsonPath("$.payload.pendingInvoices[0].id").value("inv-uuid-001"))
                .andExpect(jsonPath("$.payload.pendingInvoices[0].number").value("INV-2026-001"))
                .andExpect(jsonPath("$.payload.pendingInvoices[0].total").value(150000.00))
                .andExpect(jsonPath("$.payload.pendingInvoices[0].customer").value("Andi Wijaya"));
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /admin/dashboard returns empty onlineUsers array")
    void testGetDashboard_returnsEmptyOnlineUsers() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.onlineUsers").isArray())
                .andExpect(jsonPath("$.payload.onlineUsers.length()").value(0));
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /admin/dashboard returns success message in messages array")
    void testGetDashboard_returnsSuccessMessage() throws Exception {
        when(dashboardService.getAdminDashboard()).thenReturn(buildDashboardResponse());

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages").isArray())
                .andExpect(jsonPath("$.messages[0]").value("Dashboard data retrieved successfully"));
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /admin/dashboard with empty lists returns 200 with zero stats")
    void testGetDashboard_emptyData_returns200WithZeroStats() throws Exception {
        DashboardResponse empty = new DashboardResponse(0L, BigDecimal.ZERO, 0L, 0L, List.of(), List.of(), List.of());
        when(dashboardService.getAdminDashboard()).thenReturn(empty);

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.payload.activeLicenses").value(0))
                .andExpect(jsonPath("$.payload.totalRevenue").value(0))
                .andExpect(jsonPath("$.payload.recentLicenses").isEmpty())
                .andExpect(jsonPath("$.payload.pendingInvoices").isEmpty());
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /admin/dashboard returns 500 when service throws RuntimeException")
    void testGetDashboard_serviceThrows_returns500() throws Exception {
        when(dashboardService.getAdminDashboard()).thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(get("/api/v1/admin/dashboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());

        verify(dashboardService, times(1)).getAdminDashboard();
    }
}
