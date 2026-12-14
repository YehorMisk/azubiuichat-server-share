package com.example.AzubiUIchat_server.model.event;

import com.example.AzubiUIchat_server.model.Message;
import lombok.Getter;

@Getter
public class MessageEvent extends StreamEvent {

    private final Message message;

    public MessageEvent(Message message){
        super("message");
        this.message = message;
    }

}
