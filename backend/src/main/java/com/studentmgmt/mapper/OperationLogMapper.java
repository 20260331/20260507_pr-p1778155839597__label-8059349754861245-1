package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.studentmgmt.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    
    @Select("""
        <script>
        SELECT * FROM sys_operation_log
        WHERE 1=1
        <if test="module != null and module != ''">
            AND module = #{module}
        </if>
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        ORDER BY created_at DESC
        </script>
    """)
    IPage<OperationLog> findPage(Page<OperationLog> page, @Param("module") String module, @Param("username") String username);
}
