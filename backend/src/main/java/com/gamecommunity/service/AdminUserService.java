package com.gamecommunity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamecommunity.common.BusinessException;
import com.gamecommunity.common.PageResult;
import com.gamecommunity.dto.AdminUserRequest;
import com.gamecommunity.entity.User;
import com.gamecommunity.mapper.UserMapper;
import com.gamecommunity.security.SecurityUtils;
import com.gamecommunity.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserMapper userMapper;

    public PageResult<UserVO> page(String keyword, Integer status, String role, long page, long size) {
        Page<User> result = userMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<User>()
                        .and(StringUtils.hasText(keyword), w -> w
                                .like(User::getUsername, keyword)
                                .or().like(User::getNickname, keyword)
                                .or().like(User::getEmail, keyword))
                        .eq(status != null, User::getStatus, status)
                        .eq(StringUtils.hasText(role), User::getRole, role)
                        .orderByDesc(User::getCreateTime));
        return PageResult.of(result, UserVO::from);
    }

    @Transactional
    public UserVO update(Long id, AdminUserRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        Long currentId = SecurityUtils.userId();
        if (request.role() != null && !request.role().equals(user.getRole())) {
            if (id.equals(currentId)) {
                throw new BusinessException("不能修改自己的角色");
            }
            if (!List.of("USER", "ADMIN").contains(request.role())) {
                throw new BusinessException("角色参数不正确");
            }
            user.setRole(request.role());
        }
        if (request.status() != null && !request.status().equals(user.getStatus())) {
            if (id.equals(currentId)) {
                throw new BusinessException("不能禁用自己的账号");
            }
            if (request.status() != 0 && request.status() != 1) {
                throw new BusinessException("状态参数不正确");
            }
            user.setStatus(request.status());
        }
        if (request.nickname() != null) {
            if (request.nickname().isBlank()) {
                throw new BusinessException("昵称不能为空");
            }
            user.setNickname(request.nickname().trim());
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
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态参数不正确");
        }
        if (id.equals(SecurityUtils.userId())) {
            throw new BusinessException("不能禁用自己的账号");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }
}
