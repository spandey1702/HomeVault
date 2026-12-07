package com.homevault.controller;

import com.homevault.dto.ItemDto;
import com.homevault.exception.NotFoundException;
import com.homevault.service.ItemService;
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
@RequestMapping("/items")
public class ItemController {

    @Autowired private ItemService itemService;
    @Autowired private UserService userService;

    private Long resolveUserId(UserDetails principal) {
        return userService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found"))
                .getId();
    }

    @GetMapping
    public ResponseEntity<List<ItemDto>> getItems(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(itemService.getItemsByUser(resolveUserId(principal)));
    }

    /** Items visible to every member of the caller's household. */
    @GetMapping("/household")
    public ResponseEntity<List<ItemDto>> getHouseholdItems(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(itemService.getItemsByHousehold(resolveUserId(principal)));
    }

    @PostMapping
    public ResponseEntity<ItemDto> createItem(@Valid @RequestBody ItemDto itemDto,
                                              @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(itemService.createItem(itemDto, resolveUserId(principal)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long id,
                                              @Valid @RequestBody ItemDto itemDto,
                                              @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(itemService.updateItem(id, itemDto, resolveUserId(principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteItem(@PathVariable Long id,
                                                          @AuthenticationPrincipal UserDetails principal) {
        itemService.deleteItem(id, resolveUserId(principal));
        return ResponseEntity.ok(Map.of("message", "Item deleted successfully"));
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<ItemDto>> getExpiringItems(@RequestParam(defaultValue = "7") int days,
                                                          @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(itemService.getExpiringItems(resolveUserId(principal), days));
    }
}
