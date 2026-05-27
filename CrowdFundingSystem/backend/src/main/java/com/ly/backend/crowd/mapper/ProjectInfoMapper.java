package com.ly.backend.crowd.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ly.backend.crowd.entity.ProjectInfo;
import org.apache.ibatis.annotations.Mapper;
// 【新增的包】
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectInfoMapper extends BaseMapper<ProjectInfo> {
    // 继承后，自动拥有 insert, delete, update, selectById 等方法

    // 【新增】统计最近6个月的项目发布数量，给大屏折线图用
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM project_info " +
            "GROUP BY month ORDER BY month DESC LIMIT 6")
    List<Map<String, Object>> getProjectCountByMonth();
}