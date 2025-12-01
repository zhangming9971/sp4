package org.co.config.interceptor;

import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import net.sf.jsqlparser.expression.*;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.ExistsExpression;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.statement.update.Update;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.co.framework.entity.SysUser;
import org.co.framework.entity.SysRole;
import org.co.framework.util.UserContext;
import org.co.service.SysUserService;
import org.co.service.SysRoleService;
import org.co.service.SysDeptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * 数据权限拦截器
 * 根据用户角色和数据权限范围，自动添加SQL条件
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Component
public class DataScopeInterceptor implements InnerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(DataScopeInterceptor.class);
    
    @Autowired(required = false)
    @Lazy
    private SysUserService sysUserService;
    
    @Autowired(required = false)
    @Lazy
    private SysRoleService sysRoleService;
    
    @Autowired(required = false)
    @Lazy
    private SysDeptService sysDeptService;
    
    // 需要数据权限过滤的表名（小写）
    private static final Set<String> DATA_SCOPE_TABLES = new HashSet<>();
    
    // 忽略数据权限的表（关联表等）
    private static final Set<String> IGNORE_TABLES = new HashSet<>();
    
    // ThreadLocal 标记：正在构建数据权限上下文，避免递归调用
    private static final ThreadLocal<Boolean> BUILDING_CONTEXT = ThreadLocal.withInitial(() -> false);
    
    static {
        DATA_SCOPE_TABLES.add("sys_user");
        DATA_SCOPE_TABLES.add("sys_role");
        DATA_SCOPE_TABLES.add("sys_permission");
        DATA_SCOPE_TABLES.add("sys_dict");
        DATA_SCOPE_TABLES.add("sys_config");
        DATA_SCOPE_TABLES.add("sys_operate_log");
        DATA_SCOPE_TABLES.add("sys_access_log");
        DATA_SCOPE_TABLES.add("sys_error_log");
        DATA_SCOPE_TABLES.add("h5_user");
        DATA_SCOPE_TABLES.add("h5_user_profile");
        DATA_SCOPE_TABLES.add("h5_user_login_log");
        DATA_SCOPE_TABLES.add("agent");
        DATA_SCOPE_TABLES.add("user_agent");
        
        // 忽略数据权限的表
        IGNORE_TABLES.add("sys_user_role");
        IGNORE_TABLES.add("sys_role_permission");
        IGNORE_TABLES.add("sys_dept");
        IGNORE_TABLES.add("sys_tenant");
    }
    
    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) throws SQLException {
        // 如果正在构建数据权限上下文，跳过拦截，避免递归调用
        if (BUILDING_CONTEXT.get()) {
            return;
        }
        
        // 获取当前用户
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return; // 未登录用户，不进行数据权限过滤
        }
        
        // 获取用户信息和角色
        DataScopeContext context = buildDataScopeContext(userId);
        if (context == null || context.getDataScope() == 0) {
            return; // 全部数据权限，不需要过滤
        }
        
        // 解析并修改SQL
        String sql = boundSql.getSql();
        try {
            Statement statement = net.sf.jsqlparser.parser.CCJSqlParserUtil.parse(sql);
            
            if (statement instanceof Select) {
                processSelect((Select) statement, context);
            } else if (statement instanceof Update) {
                processUpdate((Update) statement, context);
            } else if (statement instanceof Delete) {
                processDelete((Delete) statement, context);
            }
            
            // 更新 BoundSql
            String newSql = statement.toString();
            MetaObject metaObject = SystemMetaObject.forObject(boundSql);
            metaObject.setValue("sql", newSql);
            
        } catch (Exception e) {
            log.warn("数据权限SQL解析失败，跳过数据权限过滤: {}", e.getMessage());
            // SQL解析失败，不进行数据权限过滤，避免影响正常查询
        }
    }
    
    /**
     * 构建数据权限上下文
     */
    private DataScopeContext buildDataScopeContext(Long userId) {
        if (sysUserService == null || sysRoleService == null) {
            return null;
        }
        
        // 设置标记，避免递归调用
        BUILDING_CONTEXT.set(true);
        try {
            SysUser user = sysUserService.getById(userId);
            if (user == null) {
                return null;
            }
            
            List<SysRole> roles = sysRoleService.getRolesByUserId(userId);
            if (roles == null || roles.isEmpty()) {
                return null;
            }
            
            // 获取最小数据权限范围（数值越小，权限越大）
            Integer minDataScope = roles.stream()
                .map(SysRole::getDataScope)
                .filter(scope -> scope != null)
                .min(Integer::compareTo)
                .orElse(0);
            
            return new DataScopeContext(user, minDataScope);
        } finally {
            // 清除标记
            BUILDING_CONTEXT.remove();
        }
    }
    
    /**
     * 处理 SELECT 语句
     */
    @SuppressWarnings({"deprecation", "unchecked"})
    private void processSelect(Select select, DataScopeContext context) {
        // JSQLParser 4.x 使用 getSelectBody() 返回 SelectBody
        // 虽然标记为过时，但这是当前版本可用的方法
        // 使用 Object 类型以避免类型问题
        Object selectBody = select.getSelectBody();
        if (selectBody instanceof PlainSelect) {
            PlainSelect plainSelect = (PlainSelect) selectBody;
            processPlainSelect(plainSelect, context);
        } else if (selectBody instanceof SetOperationList) {
            // 处理 UNION 等集合操作
            SetOperationList setOperationList = (SetOperationList) selectBody;
            List<?> selects = setOperationList.getSelects();
            if (selects != null) {
                for (Object body : selects) {
                    if (body instanceof PlainSelect) {
                        processPlainSelect((PlainSelect) body, context);
                    }
                }
            }
        }
    }
    
    /**
     * 处理 PlainSelect
     */
    private void processPlainSelect(PlainSelect plainSelect, DataScopeContext context) {
        // 获取主表
        Table mainTable = getMainTable(plainSelect);
        if (mainTable == null) {
            return;
        }
        
        String tableName = getTableName(mainTable);
        if (!DATA_SCOPE_TABLES.contains(tableName.toLowerCase()) || 
            IGNORE_TABLES.contains(tableName.toLowerCase())) {
            return; // 不需要数据权限过滤的表
        }
        
        // 构建数据权限条件
        Expression dataScopeCondition = buildDataScopeCondition(mainTable, context, tableName);
        if (dataScopeCondition == null) {
            return;
        }
        
        // 将条件添加到 WHERE 子句
        Expression where = plainSelect.getWhere();
        if (where == null) {
            plainSelect.setWhere(dataScopeCondition);
        } else {
            plainSelect.setWhere(new AndExpression(where, dataScopeCondition));
        }
        
        // 处理 JOIN 查询
        processJoins(plainSelect, context);
    }
    
    /**
     * 处理 JOIN 查询
     * 对于 JOIN 查询，需要识别主表并添加数据权限条件
     */
    private void processJoins(PlainSelect plainSelect, DataScopeContext context) {
        if (plainSelect.getJoins() == null || plainSelect.getJoins().isEmpty()) {
            return;
        }
        
        // 处理 JOIN 中的表
        for (Join join : plainSelect.getJoins()) {
            if (join.getRightItem() instanceof Table) {
                Table joinTable = (Table) join.getRightItem();
                String tableName = getTableName(joinTable);
                
                if (DATA_SCOPE_TABLES.contains(tableName.toLowerCase()) && 
                    !IGNORE_TABLES.contains(tableName.toLowerCase())) {
                    // 对于 JOIN 表，需要在 ON 条件中添加数据权限过滤
                    // 或者将条件添加到主 WHERE 子句
                    // 这里简化处理：将条件添加到主 WHERE 子句
                    Expression dataScopeCondition = buildDataScopeCondition(joinTable, context, tableName);
                    if (dataScopeCondition != null) {
                        Expression where = plainSelect.getWhere();
                        if (where == null) {
                            plainSelect.setWhere(dataScopeCondition);
                        } else {
                            plainSelect.setWhere(new AndExpression(where, dataScopeCondition));
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 处理 UPDATE 语句
     */
    private void processUpdate(Update update, DataScopeContext context) {
        Table table = update.getTable();
        String tableName = getTableName(table);
        
        if (!DATA_SCOPE_TABLES.contains(tableName.toLowerCase()) || 
            IGNORE_TABLES.contains(tableName.toLowerCase())) {
            return;
        }
        
        Expression dataScopeCondition = buildDataScopeCondition(table, context, tableName);
        if (dataScopeCondition == null) {
            return;
        }
        
        Expression where = update.getWhere();
        if (where == null) {
            update.setWhere(dataScopeCondition);
        } else {
            update.setWhere(new AndExpression(where, dataScopeCondition));
        }
    }
    
    /**
     * 处理 DELETE 语句
     */
    private void processDelete(Delete delete, DataScopeContext context) {
        Table table = delete.getTable();
        String tableName = getTableName(table);
        
        if (!DATA_SCOPE_TABLES.contains(tableName.toLowerCase()) || 
            IGNORE_TABLES.contains(tableName.toLowerCase())) {
            return;
        }
        
        Expression dataScopeCondition = buildDataScopeCondition(table, context, tableName);
        if (dataScopeCondition == null) {
            return;
        }
        
        Expression where = delete.getWhere();
        if (where == null) {
            delete.setWhere(dataScopeCondition);
        } else {
            delete.setWhere(new AndExpression(where, dataScopeCondition));
        }
    }
    
    /**
     * 获取主表
     */
    private Table getMainTable(PlainSelect plainSelect) {
        if (plainSelect.getFromItem() instanceof Table) {
            return (Table) plainSelect.getFromItem();
        }
        // 处理子查询等其他情况
        return null;
    }
    
    /**
     * 获取表名（去除别名）
     */
    private String getTableName(Table table) {
        String name = table.getName();
        if (name == null) {
            return null;
        }
        // 去除反引号
        return name.replace("`", "");
    }
    
    /**
     * 构建数据权限条件
     */
    private Expression buildDataScopeCondition(Table table, DataScopeContext context, String tableName) {
        SysUser user = context.getUser();
        Integer dataScope = context.getDataScope();
        
        if (dataScope == null || dataScope == 0) {
            return null; // 全部数据
        }
        
        // JSQLParser 4.9 中，getAlias() 可能返回 String 或 Alias 对象
        String tableAlias = null;
        Object alias = table.getAlias();
        if (alias != null) {
            if (alias instanceof String) {
                tableAlias = (String) alias;
            } else {
                // 尝试通过反射获取 name 属性
                try {
                    java.lang.reflect.Method getNameMethod = alias.getClass().getMethod("getName");
                    tableAlias = (String) getNameMethod.invoke(alias);
                } catch (Exception e) {
                    // 如果反射失败，使用 toString()
                    tableAlias = alias.toString();
                }
            }
        }
        String prefix = tableAlias != null && !tableAlias.isEmpty() ? tableAlias + "." : "";
        
        // H5 用户相关表，通过代理实现数据权限
        if (isH5UserTable(tableName)) {
            return buildH5UserDataScopeCondition(prefix, user, dataScope, tableName);
        }
        
        // 后台用户相关表，通过部门实现数据权限
        if (dataScope == 1) {
            // 1-本部门及下级部门
            if (user.getDeptId() == null) {
                // 如果没有部门，降级为本人权限
                return buildSelfCondition(prefix, user, tableName);
            }
            if (sysDeptService != null) {
                List<Long> deptIds = sysDeptService.getDeptAndChildrenIds(user.getDeptId());
                if (deptIds.isEmpty()) {
                    return buildSelfCondition(prefix, user, tableName);
                }
                // 如果表有 dept_id 字段，使用部门过滤
                if (hasDeptIdColumn(tableName)) {
                    return buildInCondition(prefix + "dept_id", deptIds);
                } else {
                    // 如果表没有 dept_id 字段，降级为本人权限
                    return buildSelfCondition(prefix, user, tableName);
                }
            }
        } else if (dataScope == 2) {
            // 2-本部门
            if (user.getDeptId() == null) {
                return buildSelfCondition(prefix, user, tableName);
            }
            // 如果表有 dept_id 字段，使用部门过滤
            if (hasDeptIdColumn(tableName)) {
                return new EqualsTo(
                    new Column(prefix + "dept_id"),
                    new LongValue(user.getDeptId())
                );
            } else {
                // 如果表没有 dept_id 字段，降级为本人权限
                return buildSelfCondition(prefix, user, tableName);
            }
        } else if (dataScope == 3) {
            // 3-本人
            return buildSelfCondition(prefix, user, tableName);
        }
        
        return null;
    }
    
    /**
     * 构建 H5 用户数据权限条件
     * H5 用户通过代理实现数据权限：
     * - 如果后台用户绑定了代理，只能查看该代理下的 H5 用户数据
     * - 如果后台用户未绑定代理，根据数据权限范围决定
     */
    private Expression buildH5UserDataScopeCondition(String prefix, SysUser user, Integer dataScope, String tableName) {
        // 如果用户绑定了代理，通过代理过滤
        if (user.getAgentId() != null) {
            // 对于 user_agent 表，直接使用 agent_id
            if (tableName.equalsIgnoreCase("user_agent")) {
                return new EqualsTo(
                    new Column(prefix + "agent_id"),
                    new LongValue(user.getAgentId())
                );
            }
            
            // 对于 agent 表，直接使用 id
            if (tableName.equalsIgnoreCase("agent")) {
                return new EqualsTo(
                    new Column(prefix + "id"),
                    new LongValue(user.getAgentId())
                );
            }
            
            // 对于 h5_user、h5_user_profile、h5_user_login_log 表
            // 需要通过 user_agent 表关联查询，使用 EXISTS 子查询
            if (tableName.equalsIgnoreCase("h5_user") || 
                tableName.equalsIgnoreCase("h5_user_profile") || 
                tableName.equalsIgnoreCase("h5_user_login_log")) {
                return buildH5UserAgentExistsCondition(prefix, user.getAgentId(), tableName);
            }
        }
        
        // 如果用户未绑定代理，根据数据权限范围决定
        // 对于 H5 用户表，如果没有代理绑定，可能需要查看全部或根据其他规则
        // 这里暂时返回 null，表示不进行过滤（实际业务可能需要调整）
        return null;
    }
    
    /**
     * 构建 H5 用户代理 EXISTS 条件
     * 通过 user_agent 表关联查询，确保只能查看绑定到指定代理的 H5 用户
     */
    private Expression buildH5UserAgentExistsCondition(String prefix, Long agentId, String tableName) {
        // 构建 EXISTS 子查询
        // EXISTS (SELECT 1 FROM user_agent ua WHERE ua.user_id = h5_user.id AND ua.agent_id = ?)
        
        String userIdColumn;
        if (tableName.equalsIgnoreCase("h5_user")) {
            userIdColumn = "id";
        } else if (tableName.equalsIgnoreCase("h5_user_profile")) {
            userIdColumn = "user_id";
        } else if (tableName.equalsIgnoreCase("h5_user_login_log")) {
            userIdColumn = "user_id";
        } else {
            userIdColumn = "id";
        }
        
        // 构建子查询
        PlainSelect subSelect = new PlainSelect();
        subSelect.addSelectItem(new AllColumns());
        
        Table subTable = new Table("user_agent");
        // JSQLParser 4.9 中，setAlias 需要 Alias 对象
        // Alias 类在 net.sf.jsqlparser.expression 包中
        net.sf.jsqlparser.expression.Alias alias = new net.sf.jsqlparser.expression.Alias("ua", false);
        subTable.setAlias(alias);
        subSelect.setFromItem(subTable);
        
        // WHERE ua.user_id = main_table.user_id AND ua.agent_id = agentId
        Expression subWhere = new AndExpression(
            new EqualsTo(
                new Column("ua.user_id"),
                new Column(prefix + userIdColumn)
            ),
            new EqualsTo(
                new Column("ua.agent_id"),
                new LongValue(agentId)
            )
        );
        subSelect.setWhere(subWhere);
        
        // 构建 EXISTS 表达式
        // JSQLParser 4.9 中，ExistsExpression 的 setRightExpression 接受 Expression 对象
        ExistsExpression existsExpression = new ExistsExpression();
        
        // 尝试使用 ParenthesedSelect 包装 PlainSelect（JSQLParser 4.9 的新 API）
        try {
            Class<?> parenthesedSelectClass = Class.forName("net.sf.jsqlparser.statement.select.ParenthesedSelect");
            Object parenthesedSelect = parenthesedSelectClass.getDeclaredConstructor().newInstance();
            parenthesedSelectClass.getMethod("setSelect", PlainSelect.class).invoke(parenthesedSelect, subSelect);
            existsExpression.setRightExpression((Expression) parenthesedSelect);
        } catch (ClassNotFoundException e) {
            // ParenthesedSelect 不存在，尝试使用 SubSelect
            try {
                Class<?> subSelectClass = Class.forName("net.sf.jsqlparser.statement.select.SubSelect");
                Object subSelectExpr = subSelectClass.getDeclaredConstructor().newInstance();
                // 尝试不同的方法名
                try {
                    subSelectClass.getMethod("setSelectBody", Object.class).invoke(subSelectExpr, subSelect);
                } catch (NoSuchMethodException e2) {
                    subSelectClass.getMethod("setSelect", PlainSelect.class).invoke(subSelectExpr, subSelect);
                }
                existsExpression.setRightExpression((Expression) subSelectExpr);
            } catch (Exception e2) {
                // 如果都不存在，使用字符串方式构建 EXISTS 子查询
                log.warn("无法创建 EXISTS 子查询表达式，将跳过数据权限过滤: {}", e2.getMessage());
                return null; // 返回 null 表示不进行数据权限过滤
            }
        } catch (Exception e) {
            log.warn("创建 EXISTS 子查询表达式失败，将跳过数据权限过滤: {}", e.getMessage());
            return null; // 返回 null 表示不进行数据权限过滤
        }
        existsExpression.setNot(false);
        
        return existsExpression;
    }
    
    /**
     * 构建 IN 条件
     */
    @SuppressWarnings({"deprecation", "unchecked"})
    private Expression buildInCondition(String columnName, List<Long> values) {
        InExpression inExpression = new InExpression();
        inExpression.setLeftExpression(new Column(columnName));
        
        ExpressionList expressionList = new ExpressionList();
        List<Expression> expressions = new ArrayList<>();
        for (Long value : values) {
            expressions.add(new LongValue(value));
        }
        // JSQLParser 4.x 使用 setExpressions() 方法（虽然标记为过时，但这是当前版本可用的方法）
        expressionList.setExpressions(expressions);
        // JSQLParser 4.x 使用 setRightExpression() 而不是 setRightExpressionList()
        inExpression.setRightExpression(expressionList);
        
        return inExpression;
    }
    
    /**
     * 根据表名获取用户ID字段名
     */
    private String getUserIdColumn(String tableName) {
        String lowerTableName = tableName.toLowerCase();
        
        // 日志表使用 user_id
        if (lowerTableName.equals("sys_operate_log") || 
            lowerTableName.equals("sys_access_log") || 
            lowerTableName.equals("sys_error_log")) {
            return "user_id";
        }
        
        // sys_user 表使用 id
        if (lowerTableName.equals("sys_user")) {
            return "id";
        }
        
        // H5 用户相关表使用 user_id
        if (lowerTableName.equals("h5_user") || 
            lowerTableName.equals("h5_user_profile") || 
            lowerTableName.equals("h5_user_login_log")) {
            return "user_id";
        }
        
        // 其他表默认使用 create_user_id（如果表没有此字段，数据权限过滤可能不生效）
        // 注意：如果表没有此字段，需要在表结构中添加，或者从 DATA_SCOPE_TABLES 中移除该表
        return "create_user_id";
    }
    
    /**
     * 判断表是否有 dept_id 字段
     */
    private boolean hasDeptIdColumn(String tableName) {
        String lowerTableName = tableName.toLowerCase();
        // 根据实际表结构判断哪些表有 dept_id 字段
        // 注意：只有后台用户相关表才有 dept_id 字段
        return lowerTableName.equals("sys_user") ||
               lowerTableName.equals("sys_role") ||
               lowerTableName.equals("sys_permission") ||
               lowerTableName.equals("sys_dict") ||
               lowerTableName.equals("sys_config");
    }
    
    /**
     * 判断是否为 H5 用户相关表
     * 包括 H5 用户表、H5 用户资料表、H5 用户登录日志表、用户代理关系表
     */
    private boolean isH5UserTable(String tableName) {
        if (tableName == null) {
            return false;
        }
        String lowerTableName = tableName.toLowerCase();
        return lowerTableName.equals("h5_user") ||
               lowerTableName.equals("h5_user_profile") ||
               lowerTableName.equals("h5_user_login_log") ||
               lowerTableName.equals("user_agent");
    }
    
    
    /**
     * 构建本人权限条件
     */
    private Expression buildSelfCondition(String prefix, SysUser user, String tableName) {
        String userIdColumn = getUserIdColumn(tableName);
        return new EqualsTo(
            new Column(prefix + userIdColumn),
            new LongValue(user.getId())
        );
    }
    
    /**
     * 数据权限上下文
     */
    private static class DataScopeContext {
        private final SysUser user;
        private final Integer dataScope;
        
        public DataScopeContext(SysUser user, Integer dataScope) {
            this.user = user;
            this.dataScope = dataScope;
        }
        
        public SysUser getUser() {
            return user;
        }
        
        public Integer getDataScope() {
            return dataScope;
        }
    }
}

