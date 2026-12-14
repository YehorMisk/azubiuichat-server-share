package com.example.AzubiUIchat_server.controller;

import com.example.AzubiUIchat_server.model.*;
import com.example.AzubiUIchat_server.service.MessageService;
//import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public IdObject newMessage(@RequestBody Message message, @RequestAttribute("currentUser") CurrentUser currentUser) {
        if (!currentUser.permission().includes(Permission.WRITE)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        message.setUsername(currentUser.username());
        return messageService.createMessage(message);
    }

    @GetMapping
    public ResponseEntity<PagedMessages> getMessagesPaged(@RequestParam int pageId, @RequestAttribute("currentUser") CurrentUser currentUser) {
        if (!currentUser.permission().includes(Permission.READ)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return messageService.getPage(pageId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}