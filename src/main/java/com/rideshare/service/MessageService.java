package com.rideshare.service;

import com.rideshare.entity.Message;
import com.rideshare.entity.User;
import java.util.List;

public interface MessageService {
    Message sendMessage(User sender, User receiver, String content);
    List<Message> getConversation(User user1, User user2);
}