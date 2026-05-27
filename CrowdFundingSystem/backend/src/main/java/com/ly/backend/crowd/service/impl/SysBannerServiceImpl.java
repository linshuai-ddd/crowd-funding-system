package com.ly.backend.crowd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ly.backend.crowd.entity.SysBanner;
import com.ly.backend.crowd.mapper.SysBannerMapper;
import com.ly.backend.crowd.service.ISysBannerService;
import org.springframework.stereotype.Service;

@Service
public class SysBannerServiceImpl extends ServiceImpl<SysBannerMapper, SysBanner> implements ISysBannerService {
}