package com.example.bankapp.services;

import com.example.bankapp.dtos.auth.ChangePasswordRequest;

public interface UserService {
    void changePassword(String username, ChangePasswordRequest request);
}
