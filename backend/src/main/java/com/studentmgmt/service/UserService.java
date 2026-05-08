package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.UserMapper;
import com.studentmgmt.util.PasswordUtil;
import com.studentmgmt.util.SqlInjectionUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {
    
    private final UserMapper userMapper;
    
    /**
     * 用户登录认证
     */
    public User login(String username, String password) {
        // 防止SQL注入
        if (SqlInjectionUtil.hasSqlInjection(username)) {
            log.warn("检测到SQL注入尝试: {}", username);
            return null;
        }
        
        User user = userMapper.findByUsername(username);
        if (user != null && PasswordUtil.matches(password, user.getPassword())) {
            // 如果是旧的MD5密码，升级为BCrypt
            if (!PasswordUtil.isBCryptEncoded(user.getPassword())) {
                user.setPassword(PasswordUtil.encode(password));
                user.setUpdatedAt(LocalDateTime.now());
                updateById(user);
                log.info("用户 {} 密码已升级为BCrypt加密", username);
            }
            log.info("用户登录成功: {}", username);
            return user;
        }
        log.warn("用户登录失败: {}", username);
        return null;
    }
    
    /**
     * 兼容旧方法名
     */
    public User authenticate(String username, String password) {
        return login(username, password);
    }
    
    public IPage<User> findPage(int pageNum, int pageSize, String keyword, String role) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            // 清理搜索关键字
            String safeKeyword = SqlInjectionUtil.sanitizeSearchKeyword(keyword);
            wrapper.and(w -> w.like(User::getUsername, safeKeyword)
                    .or().like(User::getRealName, safeKeyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        wrapper.orderByDesc(User::getId);
        return page(page, wrapper);
    }
    
    @Transactional
    public boolean createUser(User user) {
        // 检查用户名是否存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return false;
        }
        // 使用BCrypt加密密码
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setEnabled(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        log.info("创建用户: {}", user.getUsername());
        return save(user);
    }
    
    @Transactional
    public boolean toggleEnabled(Integer id) {
        User user = getById(id);
        if (user == null) return false;
        user.setEnabled(user.getEnabled() == 1 ? 0 : 1);
        user.setUpdatedAt(LocalDateTime.now());
        log.info("用户 {} 状态变更为: {}", user.getUsername(), user.getEnabled() == 1 ? "启用" : "禁用");
        return updateById(user);
    }
    
    @Transactional
    public boolean resetPassword(Integer id, String newPassword) {
        User user = getById(id);
        if (user == null) return false;
        // 使用BCrypt加密
        user.setPassword(PasswordUtil.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        log.info("用户 {} 密码已重置", user.getUsername());
        return updateById(user);
    }
    
    public boolean existsByUsername(String username) {
        return userMapper.findByUsername(username) != null;
    }
    
    public long countByRole(String role) {
        return userMapper.countByRole(role);
    }
    
    /**
     * 获取所有教师用户列表
     */
    public java.util.List<User> findAllTeachers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "TEACHER")
               .eq(User::getEnabled, 1)
               .orderByAsc(User::getRealName);
        return list(wrapper);
    }
}
