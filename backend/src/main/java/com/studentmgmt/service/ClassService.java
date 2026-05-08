package com.studentmgmt.service;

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
}
