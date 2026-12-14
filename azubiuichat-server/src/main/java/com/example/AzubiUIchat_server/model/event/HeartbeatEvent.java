package com.example.AzubiUIchat_server.model.event;

import lombok.Getter;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Getter
public class HeartbeatEvent extends StreamEvent {

    private final String timestamp;

    public HeartbeatEvent(){
        super("ping");
        this.timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

}