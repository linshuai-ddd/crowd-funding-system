package com.ly.backend.crowd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ly.backend.crowd.dto.ProjectCreateDto;
import com.ly.backend.crowd.dto.ProjectReturnDto;
import com.ly.backend.crowd.entity.ProjectInfo;
import com.ly.backend.crowd.entity.ProjectReturn;
import com.ly.backend.crowd.mapper.ProjectInfoMapper;
import com.ly.backend.crowd.mapper.ProjectReturnMapper;
import com.ly.backend.crowd.service.IProjectService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectInfoMapper, ProjectInfo> implements IProjectService {

    @Autowired
    private ProjectReturnMapper projectReturnMapper;

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public void createProject(ProjectCreateDto dto) {
        // ================= 1. 保存项目基本信息 =================
        ProjectInfo project = new ProjectInfo();

        // 将 DTO 中的属性复制到实体类
        // 因为前端改成了 projectCategory，DTO 继承了 Entity 也有 projectCategory
        // 所以这里可以自动把 projectCategory, realName, identityNum 等字段全部拷过去
        BeanUtils.copyProperties(dto, project);

        // 补充初始状态
        project.setStatus(0); // 0-待审核
        project.setCreateTime(LocalDateTime.now());
        project.setCurrentAmount(java.math.BigDecimal.ZERO);
        project.setSupportCount(0);

        // 保存项目到数据库 (MyBatis-Plus 会自动回填 ID)
        this.save(project);

        // ================= 2. 保存回报信息 =================
        if (dto.getReturnList() != null && !dto.getReturnList().isEmpty()) {

            for (ProjectReturnDto returnDto : dto.getReturnList()) {
                ProjectReturn projectReturn = new ProjectReturn();

                // 复制回报属性 (title, content, money, freight, returnDays, count, type)
                BeanUtils.copyProperties(returnDto, projectReturn);

                // 关联项目 ID
                projectReturn.setProjectId(project.getId());

                // 初始化数据
                projectReturn.setCurrentCount(0); // 当前支持人数

                // insert
                projectReturnMapper.insert(projectReturn);
            }
        }
    }
}