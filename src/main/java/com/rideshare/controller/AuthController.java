package com.rideshare.controller;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rideshare.entity.User;
import com.rideshare.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/auth")
public class AuthController {
	
	
    private final UserService userService;
    
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }
    
    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam String phone, RedirectAttributes redirectAttributes) {
        try {
            // Check if user exists
            User user = userService.getUserByPhone(phone);
            redirectAttributes.addFlashAttribute("phone", phone);
            return "redirect:/auth/verify-otp";  // Existing user - go to OTP verification
        } catch (Exception e) {
            // User doesn't exist - go to registration
            redirectAttributes.addFlashAttribute("phone", phone);
            return "redirect:/auth/register";  // This should redirect to registration
        }
    }
    
    @GetMapping("/register")
    public String showRegisterForm(@ModelAttribute("phone") String phone, Model model) {
        model.addAttribute("phone", phone);
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String registerUser(
        @RequestParam String name,
        @RequestParam String phone,
        @RequestParam String email,
        @RequestParam String role,
        RedirectAttributes redirectAttributes) {
        
        User user = userService.registerUser(name, phone, email, role);
        redirectAttributes.addFlashAttribute("phone", phone);
        return "redirect:/auth/verify-otp";
    }
    


    @PostMapping("/verify-otp")
    public String verifyOtp(
        @RequestParam String phone,
        @RequestParam String otp,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        
        try {
            User user = userService.verifyUser(phone, otp);
            
            // Manually authenticate the user after verification
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            // Create session if needed
            request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", 
                SecurityContextHolder.getContext());
            
            redirectAttributes.addFlashAttribute("success", "Account verified successfully");
            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("phone", phone);
            redirectAttributes.addFlashAttribute("error", "Invalid OTP. Please try again.");
            return "redirect:/auth/verify-otp";
        }
    }
    
    
    @GetMapping("/verify-otp")
    public String showVerifyOtpForm(@ModelAttribute("phone") String phone, Model model) {
        model.addAttribute("phone", phone);
        return "auth/verify-otp";
    }
}