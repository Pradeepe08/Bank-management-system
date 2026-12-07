
package com.bank.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {

        return ResponseEntity.ok(
                adminService.getAllCustomers());
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<Account>> getAllAccounts() {

        return ResponseEntity.ok(
                adminService.getAllAccounts());
    }

    @GetMapping("/total-customers")
    public ResponseEntity<Long> getTotalCustomers() {

        return ResponseEntity.ok(
                adminService.getTotalCustomers());
    }

    @GetMapping("/total-accounts")
    public ResponseEntity<Long> getTotalAccounts() {

        return ResponseEntity.ok(
                adminService.getTotalAccounts());
    }
}
