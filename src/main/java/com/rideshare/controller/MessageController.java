package com.rideshare.controller;

import com.rideshare.entity.Message;
import com.rideshare.entity.User;
import com.rideshare.service.MessageService;
import com.rideshare.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/messages")
public class MessageController {
    private final MessageService messageService;
    private final UserService userService;
    
    public MessageController(MessageService messageService, UserService userService) {
        this.messageService = messageService;
        this.userService = userService;
    }
    
    @GetMapping("/{userId}")
    public String getConversation(
        @AuthenticationPrincipal User currentUser,
        @PathVariable Long userId,
        Model model) {
        
        User otherUser = userService.getUserById(userId);
        List<Message> messages = messageService.getConversation(currentUser, otherUser);
        
        model.addAttribute("messages", messages);
        model.addAttribute("otherUser", otherUser);
        return "messages/conversation";
    }
    
    @PostMapping("/{userId}/send")
    public String sendMessage(
        @AuthenticationPrincipal User sender,
        @PathVariable Long userId,
        @RequestParam String content) {
        
        User receiver = userService.getUserById(userId);
        messageService.sendMessage(sender, receiver, content);
        return "redirect:/messages/" + userId;
    }
}