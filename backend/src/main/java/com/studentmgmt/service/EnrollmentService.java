package com.studentmgmt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.Enrollment;
import com.studentmgmt.mapper.CourseMapper;
import com.studentmgmt.mapper.EnrollmentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 选课服务
 * 
 * <p>处理学生选课的核心业务逻辑，包括：
 * <ul>
 *   <li>选课申请 - 学生提交选课请求</li>
 *   <li>退课处理 - 学生取消已选课程</li>
 *   <li>选课审批 - 管理员/教师审批选课申请</li>
 *   <li>容量控制 - 确保选课人数不超过课程上限</li>
 * </ul>
 * 
 * <p>选课状态流转：
 * <pre>
 *   待审批(PENDING) → 已通过(APPROVED)
 *                  → 已退课(DROPPED) → 可重新选课 → 待审批(PENDING)
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentService extends ServiceImpl<EnrollmentMapper, Enrollment> {
    
    private final EnrollmentMapper enrollmentMapper;
    private final CourseMapper courseMapper;
    
    /**
     * 查询所有选课记录（含学生和课程详情）
     */
    public List<Enrollment> findAllWithDetails() {
        return enrollmentMapper.findAllWithDetails();
    }
    
    /**
     * 分页查询选课记录
     * 
     * @param pageNum   页码（从1开始）
     * @param pageSize  每页数量
     * @param status    选课状态过滤（可选）：0-待审批, 1-已通过, 2-已退课
     * @param studentId 学生ID过滤（可选）
     * @return 分页结果，包含学生姓名、课程名称等关联信息
     */
    public IPage<Enrollment> findPage(int pageNum, int pageSize, Integer status, Integer studentId) {
        Page<Enrollment> page = new Page<>(pageNum, pageSize);
        return enrollmentMapper.findPageWithDetails(page, status, studentId);
    }
    
    /**
     * 按教师姓名分页查询选课记录（只查询该教师授课的课程）
     */
    public IPage<Enrollment> findPageByTeacher(int pageNum, int pageSize, Integer status, String teacherName) {
        Page<Enrollment> page = new Page<>(pageNum, pageSize);
        return enrollmentMapper.findPageByTeacher(page, status, teacherName);
    }
    
    /**
     * 查询指定学生的所有选课记录
     */
    public List<Enrollment> findByStudentId(Integer studentId) {
        return enrollmentMapper.findByStudentId(studentId);
    }
    
    /**
     * 学生选课
     * 
     * <p>选课业务规则：
     * <ol>
     *   <li>同一学生不能重复选择同一课程（已退课的可以重新选）</li>
     *   <li>课程选课人数不能超过最大容量限制</li>
     *   <li>新选课记录状态为"待审批"，需管理员/教师审批后生效</li>
     * </ol>
     * 
     * <p>特殊处理：如果学生之前选过该课程但已退课，则恢复选课记录而非新建
     * 
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return null表示成功，否则返回错误信息
     */
    @Transactional
    public String enroll(Integer studentId, Integer courseId) {
        // Step 1: 参数验证
        if (studentId == null || courseId == null) {
            return "参数错误";
        }
        
        // Step 2: 检查是否已选过该课程
        Enrollment existing = enrollmentMapper.findByStudentAndCourse(studentId, courseId);
        if (existing != null) {
            // 已退课的记录可以重新激活，避免产生重复数据
            if (existing.getStatus() == Enrollment.STATUS_DROPPED) {
                existing.setStatus(Enrollment.STATUS_PENDING);
                existing.setEnrollTime(LocalDateTime.now());
                updateById(existing);
                log.info("学生 {} 重新选课 {}", studentId, courseId);
                return null; // 成功
            }
            return "您已选择该课程";
        }
        
        // Step 3: 验证课程存在性
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return "课程不存在";
        }
        
        // Step 4: 检查课程容量（并发安全由数据库事务保证）
        // 统计当前有效选课人数（不含已退课）
        int enrolled = enrollmentMapper.countByCourseId(courseId);
        if (enrolled >= course.getMaxStudents()) {
            log.warn("课程 {} 已满，当前人数: {}/{}", courseId, enrolled, course.getMaxStudents());
            return "课程已满，无法选课";
        }
        
        // Step 5: 创建选课记录
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setEnrollTime(LocalDateTime.now());
        enrollment.setStatus(Enrollment.STATUS_PENDING); // 初始状态：待审批
        save(enrollment);
        
        log.info("学生 {} 选课 {} 成功，当前人数: {}/{}", studentId, courseId, enrolled + 1, course.getMaxStudents());
        return null; // 成功
    }
    
    /**
     * 退课
     * 
     * <p>将选课状态改为"已退课"，而非物理删除记录。
     * 这样做的好处是保留选课历史，且学生可以重新选课时复用记录。
     * 
     * @param id 选课记录ID
     * @return 是否成功
     */
    @Transactional
    public boolean drop(Integer id) {
        Enrollment enrollment = getById(id);
        if (enrollment == null) return false;
        enrollment.setStatus(Enrollment.STATUS_DROPPED);
        return updateById(enrollment);
    }
    
    /**
     * 审批通过选课申请
     * 
     * <p>将选课状态从"待审批"改为"已通过"，
     * 审批通过后学生正式加入该课程，可以查看成绩等。
     * 
     * @param id 选课记录ID
     * @return 是否成功
     */
    @Transactional
    public boolean approve(Integer id) {
        Enrollment enrollment = getById(id);
        if (enrollment == null) return false;
        enrollment.setStatus(Enrollment.STATUS_APPROVED);
        return updateById(enrollment);
    }
    
    /**
     * 统计课程的有效选课人数
     * 
     * @param courseId 课程ID
     * @return 选课人数（不含已退课）
     */
    public int countByCourseId(Integer courseId) {
        return enrollmentMapper.countByCourseId(courseId);
    }
    
}
