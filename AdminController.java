package com.trek.controller;

import com.trek.dto.response.AdminDashboardResponse;
import com.trek.dto.response.ApiResponse;
import com.trek.service.impl.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only dashboard and analytics endpoints")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get full admin dashboard metrics")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> dashboard() {
        AdminDashboardResponse data = adminService.getDashboard();
        return ResponseEntity.ok(ApiResponse.success(data));
    }
}
