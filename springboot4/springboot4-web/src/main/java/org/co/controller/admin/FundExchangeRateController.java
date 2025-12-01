package org.co.controller.admin;

import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.FundExchangeRate;
import org.co.framework.entity.FundExchangeRateHistory;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.framework.util.UserContext;
import org.co.service.FundExchangeRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 汇率管理控制器
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/fund/exchange-rate")
public class FundExchangeRateController {
    
    @Autowired
    private FundExchangeRateService fundExchangeRateService;
    
    /**
     * 分页查询汇率配置
     */
    @GetMapping
    @RequiresPermission("fund:exchange-rate:query")
    public BaseResponse<PageResult<FundExchangeRate>> page(PageParam pageParam,
            @RequestParam(required = false) Integer status) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FundExchangeRate> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(status != null, FundExchangeRate::getStatus, status);
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<FundExchangeRate> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                pageParam.getPageNo() != null ? pageParam.getPageNo() : PageParam.DEFAULT_PAGE_NO,
                pageParam.getPageSize() != null ? pageParam.getPageSize() : PageParam.DEFAULT_PAGE_SIZE
            );
        fundExchangeRateService.getBaseMapper().selectPage(page, wrapper);
        return BaseResponse.success(new PageResult<>(page.getRecords(), page.getTotal()));
    }
    
    /**
     * 获取所有启用的汇率
     */
    @GetMapping("/enabled")
    public BaseResponse<List<FundExchangeRate>> listEnabled() {
        return BaseResponse.success(fundExchangeRateService.listEnabled());
    }
    
    /**
     * 获取汇率
     */
    @GetMapping("/rate")
    public BaseResponse<Map<String, Object>> getRate(
            @RequestParam Long fromFundTypeId,
            @RequestParam Long toFundTypeId) {
        BigDecimal rate = fundExchangeRateService.getRate(fromFundTypeId, toFundTypeId);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("rate", rate);
        result.put("fromFundTypeId", fromFundTypeId);
        result.put("toFundTypeId", toFundTypeId);
        return BaseResponse.success(result);
    }
    
    /**
     * 设置汇率
     */
    @PostMapping
    @RequiresPermission("fund:exchange-rate:edit")
    public BaseResponse<Void> setRate(@RequestBody Map<String, Object> request) {
        Long fromFundTypeId = Long.valueOf(request.get("fromFundTypeId").toString());
        Long toFundTypeId = Long.valueOf(request.get("toFundTypeId").toString());
        BigDecimal rate = new BigDecimal(request.get("rate").toString());
        String remark = (String) request.get("remark");
        Long operatorId = UserContext.getUserId();
        
        fundExchangeRateService.setRate(fromFundTypeId, toFundTypeId, rate, operatorId, remark);
        return BaseResponse.success(null);
    }
    
    /**
     * 更新汇率（通过API）
     */
    @PutMapping("/update-from-api")
    @RequiresPermission("fund:exchange-rate:edit")
    public BaseResponse<Map<String, Object>> updateFromApi() {
        int updatedCount = fundExchangeRateService.updateRateFromApi();
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("updatedCount", updatedCount);
        return BaseResponse.success(result);
    }
    
    /**
     * 获取汇率历史
     */
    @GetMapping("/{exchangeRateId}/history")
    @RequiresPermission("fund:exchange-rate:query")
    public BaseResponse<List<FundExchangeRateHistory>> getHistory(@PathVariable Long exchangeRateId) {
        return BaseResponse.success(fundExchangeRateService.getRateHistory(exchangeRateId));
    }
    
    /**
     * 计算转换金额
     */
    @GetMapping("/calculate")
    public BaseResponse<Map<String, Object>> calculate(
            @RequestParam BigDecimal fromAmount,
            @RequestParam Long fromFundTypeId,
            @RequestParam Long toFundTypeId) {
        BigDecimal toAmount = fundExchangeRateService.calculateAmount(fromAmount, fromFundTypeId, toFundTypeId);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("fromAmount", fromAmount);
        result.put("toAmount", toAmount);
        result.put("fromFundTypeId", fromFundTypeId);
        result.put("toFundTypeId", toFundTypeId);
        return BaseResponse.success(result);
    }
}

