package com.ly.backend.crowd.dto;

import com.ly.backend.crowd.entity.ProjectInfo;
import com.ly.backend.crowd.entity.ProjectReturn;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProjectDetailVo extends ProjectInfo {
    // 继承了 ProjectInfo 的所有字段

    // 额外增加回报列表
    private List<ProjectReturn> returnList;
}