package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.Course;
import com.studentmgmt.mapper.CourseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService extends ServiceImpl<CourseMapper, Course> {
    
    private final CourseMapper courseMapper;
    
    public List<Course> findAllWithEnrollCount() {
        return courseMapper.findAllWithEnrollCount();
    }
    
    /**
     * 按教师姓名查询所有课程（含选课人数）
     */
    public List<Course> findAllByTeacher(String teacherName) {
        return courseMapper.findAllByTeacher(teacherName);
    }
    
    public IPage<Course> findPage(int pageNum, int pageSize, String keyword) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        return courseMapper.findPageWithEnrollCount(page, keyword);
    }
    
    /**
     * 按教师姓名分页查询课程
     */
    public IPage<Course> findPageByTeacher(int pageNum, int pageSize, String keyword, String teacherName) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        return courseMapper.findPageByTeacher(page, keyword, teacherName);
    }
    
    public List<Course> findAllForStudent(Integer studentId) {
        return courseMapper.findAllForStudent(studentId);
    }
    
    @Transactional
    public boolean createCourse(Course course) {
        // 检查课程代码是否存在
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getCourseCode, course.getCourseCode());
        if (count(wrapper) > 0) {
            return false;
        }
        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        return save(course);
    }
    
    @Transactional
    public boolean updateCourse(Course course) {
        course.setUpdatedAt(LocalDateTime.now());
        return updateById(course);
    }
    
    public int countAll() {
        return courseMapper.countAll();
    }
    
}
