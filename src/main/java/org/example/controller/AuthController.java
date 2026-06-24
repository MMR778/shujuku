package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.common.Result;
import org.example.dto.ChangePasswordRequest;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;
import org.example.dto.ResetPasswordRequest;
import org.example.service.AuthService;
import org.example.vo.LoginUserVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginUserVO> login(@RequestBody LoginRequest loginRequest, HttpSession session) {
        try {
            LoginUserVO loginUser = authService.login(loginRequest);
            session.setAttribute("loginUser", loginUser);
            return Result.success("登录成功", loginUser);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @GetMapping("/current")
    public Result<LoginUserVO> currentUser(HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return Result.error(401, "用户未登录");
        }
        return Result.success(loginUser);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出登录成功", null);
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request.getUsername(), request.getPhone(), request.getRole());
            return Result.success("密码已重置为 123456，请使用新密码登录", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        try {
            authService.register(request);
            return Result.success("注册成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request, HttpSession session) {
        try {
            LoginUserVO loginUser = (LoginUserVO) session.getAttribute("loginUser");
            if (loginUser == null) {
                return Result.error(401, "用户未登录");
            }
            authService.changePassword(loginUser.getUserId(), request);
            return Result.success("密码修改成功", null);
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = authService.getDepartments();
        return Result.success(categories);
    }
}