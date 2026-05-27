package com.ly.backend.crowd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ly.backend.crowd.dto.ProjectCreateDto;
import com.ly.backend.crowd.entity.ProjectInfo;

/**
 * 项目业务接口
 * 关键点：必须继承 IService<ProjectInfo>，泛型不能丢！
 */
public interface IProjectService extends IService<ProjectInfo> {

    /**
     * 发起众筹项目（包含保存回报信息）
     * @param dto 前端传来的复杂对象
     */
    void createProject(ProjectCreateDto dto);

    class IUserMessageService {
    }
}