package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.OperationLog;
import com.studentmgmt.entity.User;
import com.studentmgmt.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> {
    
    private final OperationLogMapper operationLogMapper;
    
    @Async
    public void log(User user, String operation, String module, String detail, HttpServletRequest request) {
        try {
            OperationLog opLog = new OperationLog();
            if (user != null) {
                opLog.setUserId(user.getId());
                opLog.setUsername(user.getUsername());
            }
            opLog.setOperation(operation);
            opLog.setModule(module);
            opLog.setDetail(detail);
            opLog.setIp(getClientIp(request));
            opLog.setCreatedAt(LocalDateTime.now());
            operationLogMapper.insert(opLog);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        }
    }
    
    public IPage<OperationLog> findPage(int pageNum, int pageSize, String module, String username) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        return operationLogMapper.findPage(page, module, username);
    }
    
    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "unknown";
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
