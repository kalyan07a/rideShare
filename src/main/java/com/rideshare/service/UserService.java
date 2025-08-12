package com.rideshare.service;

import com.rideshare.entity.User;

public interface UserService {
    User registerUser(String name, String phone, String email, String role);
    User verifyUser(String phone, String otp);
    User getUserById(Long id);
    User updateUserProfile(Long userId, String name, String email);
    User getUserByPhone(String phone);
}