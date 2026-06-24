package org.example.service.impl;

import org.example.dto.ChangePasswordRequest;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.example.service.AuthService;
import org.example.vo.LoginUserVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    public AuthServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public LoginUserVO login(LoginRequest loginRequest) {
        User user = userMapper.findByUsernameAndPasswordAndRole(
                loginRequest.getUsername(),
                loginRequest.getPassword(),
                loginRequest.getRole()
        );
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        return new LoginUserVO(user.getUserId(), user.getUsername(), user.getRealName(), user.getRole());
    }

    @Override
    public void resetPassword(String username, String phone, String role) {
        User user = userMapper.findByUsernameAndPhoneAndRole(username, phone, role);
        if (user == null) {
            throw new RuntimeException("用户信息不匹配，请检查输入");
        }
        userMapper.updatePassword(user.getUserId(), "123456");
    }

    @Override
    public void register(RegisterRequest request) {
        User existing = userMapper.findByUsername(request.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        userMapper.insertUser(user);

        if ("reader".equals(request.getRole())) {
            userMapper.insertReaderProfile(user.getUserId(), request.getDepartment());
        } else if ("librarian".equals(request.getRole())) {
            userMapper.insertLibrarianProfile(user.getUserId());
        }
    }

    @Override
    public void changePassword(Integer userId, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }
        userMapper.updatePassword(userId, request.getNewPassword());
    }

    @Override
    public List<String> getDepartments() {
        return userMapper.selectDistinctDepartments();
    }
}