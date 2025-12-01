package org.co.config;

import org.co.framework.entity.SysRole;
import org.co.framework.entity.SysUser;
import org.co.framework.util.PasswordUtil;
import org.co.service.SysRoleService;
import org.co.service.SysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 初始化数Runner
 * 
 * 用于在应用启动时初始化默认管理员用户（如果不存在
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
@Order(1)
public class InitDataRunner implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(InitDataRunner.class);
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private SysRoleService sysRoleService;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Override
    public void run(String... args) throws Exception {
        // 检查是否存admin 用户
        SysUser admin = sysUserService.getByUsername("admin");
        if (admin == null) {
            log.info("初始化默认管理员用户...");
            admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // 明文密码，会自动加密
            admin.setNickname("系统管理员");
            admin.setEmail("admin@example.com");
            admin.setStatus(1); // 启用
            sysUserService.createUser(admin);
            log.info("默认管理员用户创建成功：username=admin, password=admin123");
            
            // admin 用户分配 admin 角色
            SysRole adminRole = sysRoleService.getByCode("admin");
            if (adminRole != null) {
                sysUserService.assignRoles(admin.getId(), Collections.singletonList(adminRole.getId()));
                log.info("已为 admin 用户分配 admin 角色");
            }
        } else {
            log.debug("默认管理员用户已存在");
        }
    }
}


