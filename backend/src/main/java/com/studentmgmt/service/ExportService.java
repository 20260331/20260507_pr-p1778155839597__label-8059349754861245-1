package com.studentmgmt.service;

import com.studentmgmt.entity.Course;
import com.studentmgmt.entity.Score;
import com.studentmgmt.entity.Student;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * 导出服务
 * 
 * <p>提供数据导出功能，支持将学生、课程、成绩等数据导出为Excel文件。
 * 
 * <p>性能优化设计：
 * <ul>
 *   <li>使用SXSSFWorkbook流式写入，内存中仅保留100行数据</li>
 *   <li>每处理batchSize条记录后刷新到磁盘，避免内存溢出</li>
 *   <li>支持直接写入OutputStream，适合大文件下载场景</li>
 * </ul>
 * 
 * <p>适用场景：
 * <ul>
 *   <li>小数据量（<1000条）：使用exportXxx()方法返回byte[]</li>
 *   <li>大数据量（>1000条）：使用exportXxxToStream()直接写入响应流</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {
    
    private final StudentService studentService;
    private final CourseService courseService;
    private final ScoreService scoreService;
    
    /** 批量刷新大小，每处理这么多条记录后刷新到磁盘 */
    @Value("${app.export.batch-size:1000}")
    private int batchSize;
    
    /**
     * 导出学生信息到输出流
     * 
     * <p>导出字段：学号、姓名、性别、出生日期、电话、邮箱、班级、年级、专业
     * 
     * <p>内存优化：使用SXSSFWorkbook，内存中仅保留100行，
     * 每1000行刷新一次到临时文件，适合导出大量数据。
     * 
     * @param outputStream 输出流（通常是HttpServletResponse的输出流）
     * @throws IOException 写入失败时抛出
     */
    public void exportStudentsToStream(OutputStream outputStream) throws IOException {
        exportStudentsToStream(outputStream, null);
    }
    
    /**
     * 导出学生信息到输出流（支持按教师过滤）
     */
    public void exportStudentsToStream(OutputStream outputStream, String teacherName) throws IOException {
        List<Student> students = teacherName != null 
            ? studentService.findAllByTeacher(teacherName)
            : studentService.findAllWithClass();
        
        // 使用SXSSFWorkbook流式写入，windowSize=100表示内存中最多保留100行
        // 超出的行会自动写入临时文件，大幅降低内存占用
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("学生信息");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "性别", "出生日期", "电话", "邮箱", "班级", "年级", "专业"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 写入数据行
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(nullSafe(student.getStudentNo()));
                row.createCell(1).setCellValue(nullSafe(student.getName()));
                row.createCell(2).setCellValue(nullSafe(student.getGender()));
                row.createCell(3).setCellValue(student.getBirthDate() != null ? student.getBirthDate().toString() : "");
                row.createCell(4).setCellValue(nullSafe(student.getPhone()));
                row.createCell(5).setCellValue(nullSafe(student.getEmail()));
                row.createCell(6).setCellValue(nullSafe(student.getClassName()));
                row.createCell(7).setCellValue(nullSafe(student.getGrade()));
                row.createCell(8).setCellValue(nullSafe(student.getMajor()));
            }
            
            workbook.write(outputStream);
            log.info("学生数据导出完成，共 {} 条记录", students.size());
        }
    }
    
    /**
     * 导出课程信息到输出流
     * 
     * <p>导出字段：课程代码、课程名称、学分、学时、授课教师、最大人数、已选人数、学期
     * 
     * @param outputStream 输出流
     * @throws IOException 写入失败时抛出
     */
    public void exportCoursesToStream(OutputStream outputStream) throws IOException {
        exportCoursesToStream(outputStream, null);
    }
    
    /**
     * 导出课程信息到输出流（支持按教师过滤）
     */
    public void exportCoursesToStream(OutputStream outputStream, String teacherName) throws IOException {
        List<Course> courses = teacherName != null
            ? courseService.findAllByTeacher(teacherName)
            : courseService.findAllWithEnrollCount();
        
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("课程信息");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"课程代码", "课程名称", "学分", "学时", "授课教师", "最大人数", "已选人数", "学期"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            int rowNum = 1;
            for (Course course : courses) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(nullSafe(course.getCourseCode()));
                row.createCell(1).setCellValue(nullSafe(course.getCourseName()));
                row.createCell(2).setCellValue(course.getCredit() != null ? course.getCredit() : 0);
                row.createCell(3).setCellValue(course.getHours() != null ? course.getHours() : 0);
                row.createCell(4).setCellValue(nullSafe(course.getTeacherName()));
                row.createCell(5).setCellValue(course.getMaxStudents() != null ? course.getMaxStudents() : 0);
                row.createCell(6).setCellValue(course.getEnrolledCount() != null ? course.getEnrolledCount() : 0);
                row.createCell(7).setCellValue(nullSafe(course.getSemester()));
            }
            
            workbook.write(outputStream);
            log.info("课程数据导出完成，共 {} 条记录", courses.size());
        }
    }
    
    /**
     * 导出成绩信息到输出流
     * 
     * <p>导出字段：学号、姓名、课程代码、课程名称、成绩、等级、考试类型、录入时间、录入人
     * 
     * @param outputStream 输出流
     * @throws IOException 写入失败时抛出
     */
    public void exportScoresToStream(OutputStream outputStream) throws IOException {
        exportScoresToStream(outputStream, null);
    }
    
    /**
     * 导出成绩信息到输出流（支持按教师过滤）
     */
    public void exportScoresToStream(OutputStream outputStream, String teacherName) throws IOException {
        List<Score> scores = teacherName != null
            ? scoreService.findAllByTeacher(teacherName)
            : scoreService.findAllWithDetails();
        
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("成绩信息");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "课程代码", "课程名称", "成绩", "等级", "考试类型", "录入时间", "录入人"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            int rowNum = 1;
            for (Score score : scores) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(nullSafe(score.getStudentNo()));
                row.createCell(1).setCellValue(nullSafe(score.getStudentName()));
                row.createCell(2).setCellValue(nullSafe(score.getCourseCode()));
                row.createCell(3).setCellValue(nullSafe(score.getCourseName()));
                row.createCell(4).setCellValue(score.getScore() != null ? score.getScore().doubleValue() : 0);
                row.createCell(5).setCellValue(nullSafe(score.getGradeLevel()));
                row.createCell(6).setCellValue(score.getExamTypeText());
                row.createCell(7).setCellValue(score.getRecordedAt() != null ? score.getRecordedAt().toString() : "");
                row.createCell(8).setCellValue(nullSafe(score.getRecordedBy()));
            }
            
            workbook.write(outputStream);
            log.info("成绩数据导出完成，共 {} 条记录", scores.size());
        }
    }
    
    // ==================== 兼容旧接口（返回byte[]） ====================
    
    /**
     * 导出学生信息（返回字节数组）
     * <p>注意：大数据量时建议使用exportStudentsToStream()
     */
    public byte[] exportStudents() throws IOException {
        return exportStudents(null);
    }
    
    /**
     * 导出学生信息（按教师过滤）
     */
    public byte[] exportStudents(String teacherName) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        exportStudentsToStream(out, teacherName);
        return out.toByteArray();
    }
    
    /**
     * 导出课程信息（返回字节数组）
     */
    public byte[] exportCourses() throws IOException {
        return exportCourses(null);
    }
    
    /**
     * 导出课程信息（按教师过滤）
     */
    public byte[] exportCourses(String teacherName) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        exportCoursesToStream(out, teacherName);
        return out.toByteArray();
    }
    
    /**
     * 导出成绩信息（返回字节数组）
     */
    public byte[] exportScores() throws IOException {
        return exportScores(null);
    }
    
    /**
     * 导出成绩信息（按教师过滤）
     */
    public byte[] exportScores(String teacherName) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        exportScoresToStream(out, teacherName);
        return out.toByteArray();
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 创建表头单元格样式
     * <p>灰色背景、居中对齐、加粗字体、细边框
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        
        return style;
    }
    
    /**
     * 生成学生信息导入模板
     * 
     * <p>模板包含：
     * <ul>
     *   <li>第一行：表头说明（必填字段标记）</li>
     *   <li>第二行：示例数据</li>
     *   <li>第三行起：用户填写区域</li>
     * </ul>
     * 
     * @return 模板文件字节数组
     * @throws IOException 生成失败时抛出
     */
    public byte[] generateStudentImportTemplate() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet("学生信息");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle noteStyle = createNoteStyle(workbook);
            CellStyle exampleStyle = createExampleStyle(workbook);
            
            String[] headers = {
                "学号*", "姓名*", "性别", "出生日期", 
                "电话", "邮箱", "班级*", "地址"
            };
            
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }
            
            Row noteRow = sheet.createRow(1);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("说明：带*为必填项，班级名称需与系统中已存在的班级一致");
            noteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, headers.length - 1));
            
            String[] exampleData = {
                "2024001", "张三", "男", "2006-09-15",
                "13800138001", "zhangsan@example.com", "高一(1)班", "北京市海淀区"
            };
            Row exampleRow = sheet.createRow(2);
            for (int i = 0; i < exampleData.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(exampleData[i]);
                cell.setCellStyle(exampleStyle);
            }
            
            workbook.write(out);
            log.info("学生信息导入模板生成成功");
            return out.toByteArray();
        }
    }
    
    private CellStyle createNoteStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.LEFT);
        
        Font font = workbook.createFont();
        font.setColor(IndexedColors.BROWN.getIndex());
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        
        return style;
    }
    
    private CellStyle createExampleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        
        Font font = workbook.createFont();
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        font.setItalic(true);
        style.setFont(font);
        
        return style;
    }
    
    /**
     * 空值安全处理，null转为空字符串
     */
    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
