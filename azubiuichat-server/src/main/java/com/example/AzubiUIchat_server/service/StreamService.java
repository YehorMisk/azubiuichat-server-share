package com.example.AzubiUIchat_server.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import com.example.AzubiUIchat_server.model.event.HeartbeatEvent;
import com.example.AzubiUIchat_server.model.event.MessageEvent;
import com.example.AzubiUIchat_server.model.event.StatusEvent;
import com.example.AzubiUIchat_server.model.event.StreamEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.example.AzubiUIchat_server.model.Message;
import java.io.IOException;

@Service
public class StreamService {

    private final Map<SseEmitter, String> clients = new ConcurrentHashMap<>();

    public SseEmitter connect(String username) {
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> disconnect(emitter));
        emitter.onTimeout(() -> disconnect(emitter));
        emitter.onError(e -> disconnect(emitter));
        boolean alreadyOnline = clients.containsValue(username);
        clients.put(emitter, username);
        if (!alreadyOnline) {
            sendToAll(new StatusEvent(username, "online"));
        }
        return emitter;
    }

    public void broadcast(Message message){
        sendToAll(new MessageEvent(message));
    }

    @Scheduled(fixedRate=30000)
    public void heartbeat(){
        sendToAll(new HeartbeatEvent());
    }

    private void disconnect(SseEmitter emitter) {
        String username = clients.remove(emitter);
        if (username != null && !clients.containsValue(username)) {
            sendToAll(new StatusEvent(username, "offline"));
        }
    }

    private void sendToAll(StreamEvent event){
        for (SseEmitter emitter : clients.keySet()){
            try {
                emitter.send(SseEmitter.event().name(event.getEvent()).data(event));
            } catch (IOException e){
                disconnect(emitter);
            }
        }
    }

}