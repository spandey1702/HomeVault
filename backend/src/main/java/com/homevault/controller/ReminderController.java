package com.homevault.controller;

import com.homevault.dto.ReminderDto;
import com.homevault.exception.NotFoundException;
import com.homevault.service.ReminderService;
import com.homevault.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reminders")
public class ReminderController {

    @Autowired private ReminderService reminderService;
    @Autowired private UserService userService;

    private Long uid(UserDetails p) {
        return userService.findByEmail(p.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found")).getId();
    }

    @GetMapping
    public ResponseEntity<List<ReminderDto>> list(@AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(reminderService.getRemindersForUser(uid(p)));
    }

    @PostMapping
    public ResponseEntity<ReminderDto> create(@Valid @RequestBody ReminderDto dto,
                                              @AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(reminderService.createReminder(dto, uid(p)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReminderDto> update(@PathVariable Long id,
                                              @RequestBody ReminderDto dto,
                                              @AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(reminderService.updateReminder(id, dto, uid(p)));
    }

    @PatchMapping("/{id}/done")
    public ResponseEntity<ReminderDto> markDone(@PathVariable Long id,
                                                @AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(reminderService.markDone(id, uid(p)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetails p) {
        reminderService.deleteReminder(id, uid(p));
        return ResponseEntity.ok(Map.of("message", "Reminder deleted"));
    }
}
