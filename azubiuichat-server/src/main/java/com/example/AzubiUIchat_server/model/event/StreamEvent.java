package com.example.AzubiUIchat_server.model.event;
import lombok.Getter;

@Getter
public class StreamEvent {

    private final String event;

    protected StreamEvent(String event){
        this.event = event;
    }

}
