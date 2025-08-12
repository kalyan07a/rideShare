package com.rideshare.controller;

import com.rideshare.entity.Route;
import com.rideshare.entity.User;
import com.rideshare.service.RouteService;
import com.rideshare.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final UserService userService;
    private final RouteService routeService;

    public DashboardController(UserService userService, RouteService routeService) {
        this.userService = userService;
        this.routeService = routeService;
    }

    @GetMapping
    public String showDashboard(
        @AuthenticationPrincipal User user,  // This gets the authenticated user
        Model model,
        @RequestParam(name = "section", defaultValue = "dashboard") String section) {
        
        // Initialize routes with empty lists
        List<Route> activeRoutes = new ArrayList<>();
        List<Route> completedRoutes = new ArrayList<>();
        
        if ("DRIVER".equals(user.getRole())) {
            activeRoutes = routeService.getDriverRoutes(user.getId(), false);
            completedRoutes = routeService.getDriverRoutes(user.getId(), true);
        }
        
        // Ensure we have the latest user data
        User currentUser = userService.getUserById(user.getId());
        
        model.addAttribute("user", currentUser);  // Use currentUser instead of user
        model.addAttribute("activeRoutes", activeRoutes);
        model.addAttribute("completedRoutes", completedRoutes);
        model.addAttribute("isDriver", "DRIVER".equals(currentUser.getRole()));
        model.addAttribute("activeSection", section);
        
        return "dashboard";
    }

    @PostMapping("/update-profile")
    public String updateProfile(
        @RequestParam Long id,
        @RequestParam String name,
        @RequestParam String email,
        RedirectAttributes redirectAttributes) {
        
        try {
            User updatedUser = userService.updateUserProfile(id, name, email);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }
        
        return "redirect:/dashboard";
    }
}