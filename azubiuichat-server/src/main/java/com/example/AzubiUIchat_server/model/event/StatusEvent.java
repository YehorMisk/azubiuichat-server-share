package com.example.AzubiUIchat_server.model.event;

import lombok.Getter;

@Getter
public class StatusEvent extends StreamEvent {

    private final String username;
    private final String status; // online / offline

    public StatusEvent(String username, String status){
        super("status-change");
        this.username = username;
        this.status = status;
    }

}
