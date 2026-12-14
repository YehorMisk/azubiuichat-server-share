package com.example.AzubiUIchat_server.controller;

import com.example.AzubiUIchat_server.model.CurrentUser;
import com.example.AzubiUIchat_server.model.Permission;
import com.example.AzubiUIchat_server.model.PermissionResponse;
import com.example.AzubiUIchat_server.model.PermissionsUpdate;
import com.example.AzubiUIchat_server.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping("/set-permission")
    public void setPermission(@RequestBody PermissionsUpdate update, @RequestAttribute("currentUser") CurrentUser currentUser) {
        if (!currentUser.permission().includes(Permission.MODERATE)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        permissionService.setPermission(update.username(), update.newLevel());
    }

    @GetMapping("/get-permission")
    public PermissionResponse getPermission(@RequestParam(required = false) String username, @RequestAttribute("currentUser") CurrentUser currentUser) {
        if (username == null || username.equals(currentUser.username())) {
            return new PermissionResponse(permissionService.getPermission(currentUser.username()));
        }

        if (!currentUser.permission().includes(Permission.MODERATE)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return new PermissionResponse(permissionService.getPermission(username));
    }
}