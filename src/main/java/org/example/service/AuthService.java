package org.example.service;

import org.example.dto.ChangePasswordRequest;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;
import org.example.vo.LoginUserVO;

import java.util.List;

public interface AuthService {

    LoginUserVO login(LoginRequest loginRequest);

    void resetPassword(String username, String phone, String role);

    void register(RegisterRequest request);

    void changePassword(Integer userId, ChangePasswordRequest request);

    List<String> getDepartments();
}