package org.co.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysLoginRiskConfig;
import org.co.service.SysLoginRiskConfigService;
import org.co.service.mapper.SysLoginRiskConfigMapper;
import org.springframework.stereotype.Service;

/**
 * 登录风险配置服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysLoginRiskConfigServiceImpl extends ServiceImpl<SysLoginRiskConfigMapper, SysLoginRiskConfig> implements SysLoginRiskConfigService {
}

