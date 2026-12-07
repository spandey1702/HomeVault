package com.homevault.controller;

import com.homevault.dto.DashboardStatsDto;
import com.homevault.exception.NotFoundException;
import com.homevault.service.DashboardService;
import com.homevault.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired private DashboardService dashboardService;
    @Autowired private UserService userService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> stats(@AuthenticationPrincipal UserDetails p) {
        Long userId = userService.findByEmail(p.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found")).getId();
        return ResponseEntity.ok(dashboardService.getStats(userId));
    }
}
