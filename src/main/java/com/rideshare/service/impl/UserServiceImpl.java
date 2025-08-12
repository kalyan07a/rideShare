package com.rideshare.service.impl;

import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rideshare.entity.User;
import com.rideshare.exception.UserAlreadyExistsException;
import com.rideshare.repository.UserRepository;
import com.rideshare.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public User registerUser(String name, String phone, String email, String role) {
        if (userRepository.existsByPhone(phone)) {
            throw new UserAlreadyExistsException("User with phone " + phone + " already exists");
        }
        
        User user = new User();
        user.setName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRole(role);
        user.setVerified(false);
        
        return userRepository.save(user);
    }
    
    @Override
    public User verifyUser(String phone, String otp) {
        // For development, bypass OTP with "123456"
        if (!"123456".equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }
        
        User user = userRepository.findByPhone(phone)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setVerified(true);
        User savedUser = userRepository.save(user);
        
        // Important: Refresh the user in the security context
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            savedUser, null, savedUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        return savedUser;
    }
    
    @Override
    public User getUserById(Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @Override
    public User updateUserProfile(Long userId, String name, String email) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setName(name);
        user.setEmail(email);
        
        User updatedUser = userRepository.save(user);
        
        // Update the authentication context if the current user is updating their own profile
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            if (currentUser.getId().equals(userId)) {
                Authentication newAuthentication = new UsernamePasswordAuthenticationToken(
                    updatedUser, authentication.getCredentials(), authentication.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(newAuthentication);
            }
        }
        
        return updatedUser;
    }
    
    @Override
    public User getUserByPhone(String phone) {
        return userRepository.findByPhone(phone)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
}