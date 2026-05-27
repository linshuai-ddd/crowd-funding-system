package com.ly.backend.crowd.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ly.backend.crowd.entity.SysOrder;
import org.apache.ibatis.annotations.Mapper;
// 【新增的包】
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface SysOrderMapper extends BaseMapper<SysOrder> {
    // MyBatis Plus 会自动实现基础 CRUD，无需手写 XML

    // 【新增】统计最近6个月的订单履约数量，给大屏柱状图用
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM sys_order " +
            "GROUP BY month ORDER BY month DESC LIMIT 6")
    List<Map<String, Object>> getOrderCountByMonth();
}