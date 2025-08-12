package com.rideshare.controller;

import com.rideshare.entity.User;
import com.rideshare.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final UserService userService;
    
    public ProfileController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping
    public String viewProfile(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("user", user);
        return "profile/view";
    }
    
    @GetMapping("/edit")
    public String editProfileForm(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("user", user);
        return "profile/edit";
    }
    
    @PostMapping("/edit")
    public String updateProfile(
        @AuthenticationPrincipal User user,
        @RequestParam String name,
        @RequestParam String email,
        RedirectAttributes redirectAttributes) {
        
        User updatedUser = userService.updateUserProfile(user.getId(), name, email);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
        return "redirect:/profile";
    }
}