package com.example.AzubiUIchat_server.service;

import com.example.AzubiUIchat_server.model.IdObject;
import com.example.AzubiUIchat_server.model.Message;
import com.example.AzubiUIchat_server.model.PagedMessages;
import com.example.AzubiUIchat_server.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final int PAGE_SIZE = 10;

    private final MessageRepository messageRepository;
    private final StreamService streamService;

    public IdObject createMessage(Message message) {
        message.setId(null);
        Message saved = messageRepository.save(message);
        streamService.broadcast(saved);
        return new IdObject(saved.getId());
    }

    public Optional<PagedMessages> getPage(int pageId) {
        Pageable pageable = PageRequest.of(pageId, PAGE_SIZE, Sort.by("id"));
        Page<Message> page = messageRepository.findAll(pageable);

        if (page.isEmpty()) {
            return Optional.empty(); // controller turns this into 204
        }

        Integer previous = page.hasPrevious() ? pageId - 1 : null;
        Integer next = page.hasNext() ? pageId + 1 : null;
        return Optional.of(new PagedMessages(pageId, previous, next, page.getContent()));
    }
}