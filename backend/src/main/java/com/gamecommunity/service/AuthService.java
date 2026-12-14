package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.Constants;
import com.gamecommunity.dto.LoginRequest;
import com.gamecommunity.dto.PasswordRequest;
import com.gamecommunity.dto.ProfileRequest;
import com.gamecommunity.dto.RegisterRequest;
import com.gamecommunity.entity.User;
import com.gamecommunity.mapper.UserMapper;
import com.gamecommunity.security.JwtUtil;
import com.gamecommunity.security.SecurityUtils;
import com.gamecommunity.vo.LoginVO;
import com.gamecommunity.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public LoginVO register(RegisterRequest request) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username()));
        if (exists != null && exists > 0) {
            throw new BusinessException("用户名已被注册");
        }
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname().trim());
        user.setEmail(request.email());
        user.setAvatar("");
        user.setBio("");
        user.setGender(0);
        user.setRole(Constants.ROLE_USER);
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);
        return new LoginVO(jwtUtil.generate(user), UserVO.from(user));
    }

    @Transactional
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username().trim()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        return new LoginVO(jwtUtil.generate(user), UserVO.from(user));
    }

    public UserVO me() {
        User user = userMapper.selectById(SecurityUtils.userId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return UserVO.from(user);
    }

    @Transactional
    public UserVO updateProfile(ProfileRequest request) {
        User user = userMapper.selectById(SecurityUtils.userId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (request.nickname() != null) {
            if (request.nickname().isBlank()) {
                throw new BusinessException("昵称不能为空");
            }
            user.setNickname(request.nickname().trim());
        }
        if (request.avatar() != null) {
            user.setAvatar(request.avatar());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.bio() != null) {
            user.setBio(request.bio());
        }
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    @Transactional
    public void changePassword(PasswordRequest request) {
        User user = userMapper.selectById(SecurityUtils.userId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userMapper.updateById(user);
    }
}
