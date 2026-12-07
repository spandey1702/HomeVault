package com.homevault.controller;

import com.homevault.dto.HouseholdDto;
import com.homevault.exception.BadRequestException;
import com.homevault.exception.NotFoundException;
import com.homevault.service.HouseholdService;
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
@RequestMapping("/households")
public class HouseholdController {

    @Autowired private HouseholdService householdService;
    @Autowired private UserService userService;

    private Long uid(UserDetails p) {
        return userService.findByEmail(p.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found")).getId();
    }

    @GetMapping
    public ResponseEntity<List<HouseholdDto>> list(@AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(householdService.getHouseholdsForUser(uid(p)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HouseholdDto> get(@PathVariable Long id,
                                            @AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(householdService.getHousehold(id, uid(p)));
    }

    @PostMapping
    public ResponseEntity<HouseholdDto> create(@Valid @RequestBody HouseholdDto dto,
                                               @AuthenticationPrincipal UserDetails p) {
        return ResponseEntity.ok(householdService.createHousehold(dto.getName(), dto.getDescription(), uid(p)));
    }

    /** Invite an existing user by email. */
    @PostMapping("/{id}/invite")
    public ResponseEntity<HouseholdDto> invite(@PathVariable Long id,
                                               @RequestBody Map<String, String> body,
                                               @AuthenticationPrincipal UserDetails p) {
        String email = body.get("email");
        if (email == null || email.isBlank()) {
            throw new BadRequestException("email is required");
        }
        return ResponseEntity.ok(householdService.inviteMemberByEmail(id, email, uid(p)));
    }

    /** Remove a member (owner only). */
    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<Map<String, String>> removeMember(@PathVariable Long id,
                                                            @PathVariable Long memberId,
                                                            @AuthenticationPrincipal UserDetails p) {
        householdService.removeMember(id, memberId, uid(p));
        return ResponseEntity.ok(Map.of("message", "Member removed"));
    }

    /** Authenticated user leaves the household. */
    @DeleteMapping("/{id}/leave")
    public ResponseEntity<Map<String, String>> leave(@PathVariable Long id,
                                                     @AuthenticationPrincipal UserDetails p) {
        householdService.leaveHousehold(id, uid(p));
        return ResponseEntity.ok(Map.of("message", "Left household"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetails p) {
        householdService.deleteHousehold(id, uid(p));
        return ResponseEntity.ok(Map.of("message", "Household deleted"));
    }
}
