package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.ClassInfo;
import com.studentmgmt.mapper.ClassMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClassService extends ServiceImpl<ClassMapper, ClassInfo> {
    
    private final ClassMapper classMapper;
    
    public List<ClassInfo> findAllWithCount() {
        return classMapper.findAllWithCount();
    }
    
    public ClassInfo findByClassName(String className) {
        if (className == null || className.trim().isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassInfo::getClassName, className.trim());
        return getOne(wrapper);
    }
}
