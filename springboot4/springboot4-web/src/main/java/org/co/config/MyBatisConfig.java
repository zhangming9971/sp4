package org.co.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.co.framework.mybatis.enums.SqlConstants;
import org.co.config.handler.MyDynamicTableNameHandler;
import org.co.config.handler.MyTenantLineHandler;
import org.co.config.interceptor.SlowSqlInterceptor;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * MyBatis 手动配置类
 * 
 * 由于 MyBatis-Plus 3.5.14 与 Spring Boot 4.0.0 存在兼容性问题
 * （PropertyMapper.alwaysApplyingWhenNonNull() 方法在 Spring Boot 4.0.0 中不存在），
 * 因此排除自动配置，使用手动配置。
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Configuration
@MapperScan(basePackages = "org.co.service.mapper", sqlSessionFactoryRef = "sqlSessionFactory")
public class MyBatisConfig {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private MyTenantLineHandler myTenantLineHandler;

    @Autowired
    private MyDynamicTableNameHandler myDynamicTableNameHandler;

    @Autowired
    private SlowSqlInterceptor slowSqlInterceptor;
    
    @Autowired(required = false)
    @Lazy
    private org.co.config.interceptor.DataScopeInterceptor dataScopeInterceptor;

    @Value("${mybatis-plus.mapper-locations:classpath*:/mapper/**/*.xml}")
    private String mapperLocations;

    @Value("${mybatis-plus.type-aliases-package:org.co.framework.entity}")
    private String typeAliasesPackage;

    /**
     * 配置 SqlSessionFactory
     */
    @Bean
    public SqlSessionFactory sqlSessionFactory() throws Exception {
        MybatisSqlSessionFactoryBean factoryBean = new MybatisSqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        
        // 设置 Mapper XML 文件位置
        factoryBean.setMapperLocations(
            new PathMatchingResourcePatternResolver().getResources(mapperLocations)
        );
        
        // 设置实体类别名包路径
        factoryBean.setTypeAliasesPackage(typeAliasesPackage);
        
        // 配置 MyBatis-Plus
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setLogImpl(org.apache.ibatis.logging.slf4j.Slf4jImpl.class);
        
        // 添加 MyBatis-Plus 拦截器
        configuration.addInterceptor(mybatisPlusInterceptor());
        
        // 添加慢 SQL 拦截器
        configuration.addInterceptor(slowSqlInterceptor);
        
        factoryBean.setConfiguration(configuration);
        
        // 配置全局配置
        GlobalConfig globalConfig = new GlobalConfig();
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(com.baomidou.mybatisplus.annotation.IdType.AUTO);
        dbConfig.setTableUnderline(true);
        dbConfig.setLogicDeleteField("deleted");
        dbConfig.setLogicDeleteValue(String.valueOf(1));
        dbConfig.setLogicNotDeleteValue(String.valueOf(0));
        globalConfig.setDbConfig(dbConfig);
        factoryBean.setGlobalConfig(globalConfig);
        
        // 初始化 SqlConstants（用于 QueryWrapperX 的跨数据库兼容）
        SqlConstants.init(DbType.MYSQL);
        
        return factoryBean.getObject();
    }

    /**
     * 配置 MyBatis-Plus 拦截器
     * 
     * 插件执行顺序（从外到内）
     * 1. 多租户插件 (TenantLineInnerInterceptor)
     * 2. 数据权限拦截器 (DataScopeInterceptor)
     * 3. 动态表名插件 (DynamicTableNameInnerInterceptor)
     * 4. 分页插件 (PaginationInnerInterceptor)
     * 5. 乐观锁插件 (OptimisticLockerInnerInterceptor)
     * 6. SQL 性能规范插件 (IllegalSQLInnerInterceptor)
     * 7. 防止全表更新与删除插件 (BlockAttackInnerInterceptor)
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 1. 多租户插件
        com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor tenantInterceptor = 
            new com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor();
        tenantInterceptor.setTenantLineHandler(myTenantLineHandler);
        interceptor.addInnerInterceptor(tenantInterceptor);
        
        // 2. 数据权限拦截器（在多租户之后，分页之前）
        if (dataScopeInterceptor != null) {
            interceptor.addInnerInterceptor(dataScopeInterceptor);
        }
        
        // 3. 动态表名插件
        com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor dynamicTableNameInterceptor = 
            new com.baomidou.mybatisplus.extension.plugins.inner.DynamicTableNameInnerInterceptor();
        dynamicTableNameInterceptor.setTableNameHandler(myDynamicTableNameHandler);
        interceptor.addInnerInterceptor(dynamicTableNameInterceptor);
        
        // 4. 分页插件
        DbType dbType = DbType.MYSQL;
        com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor paginationInterceptor = 
            new com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor(dbType);
        paginationInterceptor.setMaxLimit(1000L);
        paginationInterceptor.setOverflow(false);
        interceptor.addInnerInterceptor(paginationInterceptor);
        
        // 5. 乐观锁插件
        interceptor.addInnerInterceptor(
            new com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor()
        );
        
        // 6. SQL 性能规范插件（检查索引使用情况）
        // 注意：此插件可能会误判 JOIN 查询，需要配置忽略规则
        com.baomidou.mybatisplus.extension.plugins.inner.IllegalSQLInnerInterceptor illegalSQLInterceptor = 
            new com.baomidou.mybatisplus.extension.plugins.inner.IllegalSQLInnerInterceptor();
        // 配置忽略的表（关联表通常不需要检查，因为字段在关联表中）
        // 注意：MyBatis-Plus 3.5.14 可能不支持此配置，如果报错可以暂时禁用该插件
        interceptor.addInnerInterceptor(illegalSQLInterceptor);
        
        // 7. 防止全表更新与删除插件
        interceptor.addInnerInterceptor(
            new com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor()
        );
        
        return interceptor;
    }

    /**
     * 配置 SqlSessionTemplate
     */
    @Bean
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    /**
     * 配置事务管理器
     */
    @Bean
    public PlatformTransactionManager transactionManager() {
        return new DataSourceTransactionManager(dataSource);
    }
}

