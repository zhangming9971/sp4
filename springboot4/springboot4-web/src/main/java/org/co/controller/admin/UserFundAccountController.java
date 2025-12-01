package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.UserFundAccount;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.UserFundAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户资金账户控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/account")
public class UserFundAccountController {
    
    @Autowired
    private UserFundAccountService userFundAccountService;
    
    /**
     * 分页查询用户资金账户
     */
    @GetMapping
    @RequiresPermission("fund:account:query")
    public BaseResponse<PageResult<UserFundAccount>> page(PageParam pageParam,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long fundTypeId) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserFundAccount> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(userId != null, UserFundAccount::getUserId, userId)
               .eq(fundTypeId != null, UserFundAccount::getFundTypeId, fundTypeId);
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserFundAccount> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo() != null ? pageParam.getPageNo() : PageParam.DEFAULT_PAGE_NO,
                pageParam.getPageSize() != null ? pageParam.getPageSize() : PageParam.DEFAULT_PAGE_SIZE
            );
        userFundAccountService.getBaseMapper().selectPage(page, wrapper);
        return BaseResponse.success(new PageResult<>(page.getRecords(), page.getTotal()));
    }
    
    /**
     * 获取用户的所有账户
     */
    @GetMapping("/user/{userId}")
    @RequiresPermission("fund:account:query")
    public BaseResponse<List<UserFundAccount>> listByUserId(@PathVariable Long userId) {
        return BaseResponse.success(userFundAccountService.listByUserId(userId));
    }
    
    /**
     * 获取或创建账户
     */
    @GetMapping("/user/{userId}/fund-type/{fundTypeId}")
    @RequiresPermission("fund:account:query")
    public BaseResponse<UserFundAccount> getOrCreate(@PathVariable Long userId, @PathVariable Long fundTypeId) {
        return BaseResponse.success(userFundAccountService.getOrCreateAccount(userId, fundTypeId));
    }
    
    /**
     * 赠送资金（管理员操作）
     */
    @PostMapping("/gift")
    @RequiresPermission("fund:account:gift")
    public BaseResponse<Void> gift(@RequestBody Map<String, Object> request) {
        Long fromUserId = request.get("fromUserId") != null ? 
            Long.valueOf(request.get("fromUserId").toString()) : null;
        Long toUserId = Long.valueOf(request.get("toUserId").toString());
        Long fundTypeId = Long.valueOf(request.get("fundTypeId").toString());
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        String description = (String) request.get("description");
        
        userFundAccountService.gift(fromUserId, toUserId, fundTypeId, amount, description);
        return BaseResponse.success(null);
    }
}

