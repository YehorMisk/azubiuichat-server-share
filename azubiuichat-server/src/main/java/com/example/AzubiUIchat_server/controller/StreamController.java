package com.example.AzubiUIchat_server.controller;

import com.example.AzubiUIchat_server.model.CurrentUser;
import com.example.AzubiUIchat_server.model.Permission;
import com.example.AzubiUIchat_server.service.StreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class StreamController {

    private final StreamService streamService;

    @GetMapping(value="/stream", produces=MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestAttribute("currentUser") CurrentUser currentUser) {
        if (!currentUser.permission().includes(Permission.READ)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return streamService.connect(currentUser.username());
    }
}