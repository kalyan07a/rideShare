package com.rideshare.service.impl;

import com.rideshare.entity.Message;
import com.rideshare.entity.User;
import com.rideshare.repository.MessageRepository;
import com.rideshare.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    
    public MessageServiceImpl(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }
    
    @Override
    public Message sendMessage(User sender, User receiver, String content) {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        
        return messageRepository.save(message);
    }
    
    @Override
    public List<Message> getConversation(User user1, User user2) {
        return messageRepository.findBySenderAndReceiverOrReceiverAndSenderOrderByTimestamp(
            user1, user2, user1, user2);
    }
}