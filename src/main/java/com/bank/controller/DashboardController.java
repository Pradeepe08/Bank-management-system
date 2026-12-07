
package com.bank.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.dto.DashboardResponse;
import com.bank.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<DashboardResponse> getDashboard(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                dashboardService.getDashboard(customerId));
    }
}
