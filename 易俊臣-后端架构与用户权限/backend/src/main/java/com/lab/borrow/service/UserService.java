package com.lab.borrow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.borrow.common.BizException;
import com.lab.borrow.common.PageResult;
import com.lab.borrow.common.RoleGuard;
import com.lab.borrow.config.UserContext;
import com.lab.borrow.dto.ChangePasswordDTO;
import com.lab.borrow.dto.UserSaveDTO;
import com.lab.borrow.entity.User;
import com.lab.borrow.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder;

    public PageResult<User> page(long page, long size, String keyword, String role) {
        RoleGuard.requireSuperAdmin();
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        w.like(StringUtils.hasText(keyword), User::getUsername, keyword)
                .or(StringUtils.hasText(keyword), u -> u.like(User::getRealName, keyword))
                .eq(StringUtils.hasText(role), User::getRole, role)
                .orderByAsc(User::getId);
        // 修正 or 与 eq 的组合：用嵌套条件
        Page<User> p = userMapper.selectPage(new Page<>(page, size), buildWrapper(keyword, role));
        return new PageResult<>(p.getTotal(), p.getRecords());
    }

    private LambdaQueryWrapper<User> buildWrapper(String keyword, String role) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(User::getUsername, keyword).or().like(User::getRealName, keyword));
        }
        w.eq(StringUtils.hasText(role), User::getRole, role);
        w.orderByAsc(User::getId);
        return w;
    }

    public User create(UserSaveDTO dto) {
        checkRole();
        long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException(400, "账号已存在");
        }
        User u = new User();
        u.setUsername(dto.getUsername());
        u.setRealName(dto.getRealName());
        u.setPhone(dto.getPhone());
        u.setEmail(dto.getEmail());
        u.setRole(dto.getRole());
        u.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        u.setPassword(encoder.encode(StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : "123456"));
        userMapper.insert(u);
        return u;
    }

    public User update(Long id, UserSaveDTO dto) {
        checkRole();
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(400, "用户不存在");
        }
        u.setRealName(dto.getRealName());
        u.setPhone(dto.getPhone());
        u.setEmail(dto.getEmail());
        u.setRole(dto.getRole());
        if (StringUtils.hasText(dto.getPassword())) {
            u.setPassword(encoder.encode(dto.getPassword()));
        }
        userMapper.updateById(u);
        return u;
    }

    public void updateStatus(Long id, Integer status) {
        checkRole();
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(400, "用户不存在");
        }
        u.setStatus(status);
        userMapper.updateById(u);
    }

    public void changePassword(ChangePasswordDTO dto) {
        Long userId = UserContext.getUserId();
        User u = userMapper.selectById(userId);
        if (u == null || !encoder.matches(dto.getOldPassword(), u.getPassword())) {
            throw new BizException(400, "原密码错误");
        }
        u.setPassword(encoder.encode(dto.getNewPassword()));
        userMapper.updateById(u);
    }

    private void checkRole() {
        RoleGuard.requireSuperAdmin();
    }
}
