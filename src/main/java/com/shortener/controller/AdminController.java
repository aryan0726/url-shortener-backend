package com.shortener.controller;

import com.shortener.dto.response.MessageResponse;
import com.shortener.dto.response.UserResponse;
import com.shortener.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getUsers(Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllUsers(pageable));
    }

    @PutMapping("/users/{userId}/ban")
    public ResponseEntity<MessageResponse> banUser(@PathVariable Long userId) {
        adminService.banUser(userId);
        return ResponseEntity.ok(new MessageResponse("User banned"));
    }

    @DeleteMapping("/urls/{urlId}")
    public ResponseEntity<MessageResponse> deleteUrl(@PathVariable Long urlId) {
        adminService.deleteUrl(urlId);
        return ResponseEntity.ok(new MessageResponse("URL deleted"));
    }
}
