package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysUserIpLimit;
import org.co.framework.util.IpLimitUtil;
import org.co.service.SysUserIpLimitService;
import org.co.service.mapper.SysUserIpLimitMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 用户IP登录限制服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysUserIpLimitServiceImpl extends ServiceImpl<SysUserIpLimitMapper, SysUserIpLimit> implements SysUserIpLimitService {
    
    private static final Logger log = LoggerFactory.getLogger(SysUserIpLimitServiceImpl.class);
    
    @Override
    public boolean isIpAllowed(Long userId, String username, String ip) {
        try {
            // 查询用户的IP限制配置
            SysUserIpLimit ipLimit = this.lambdaQuery()
                    .eq(SysUserIpLimit::getUserId, userId)
                    .eq(SysUserIpLimit::getStatus, 1)
                    .orderByDesc(SysUserIpLimit::getCreateTime)
                    .last("LIMIT 1")
                    .one();
            
            // 如果没有配置限制，默认允许
            if (ipLimit == null) {
                return true;
            }
            
            // 检查IP是否允许
            return IpLimitUtil.isIpAllowed(ip, ipLimit.getAllowedIps(), ipLimit.getLimitType());
        } catch (Exception e) {
            log.warn("检查IP登录限制失败: userId={}, username={}, ip={}, error={}", 
                    userId, username, ip, e.getMessage());
            // 出错时默认允许，避免影响正常登录
            return true;
        }
    }
}

