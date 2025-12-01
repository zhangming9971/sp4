package org.co.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.co.common.dto.BaseResponse;
import org.co.framework.annotation.RequiresPermission;
import org.co.framework.entity.TranslateMessage;
import org.co.framework.pojo.PageParam;
import org.co.framework.pojo.PageResult;
import org.co.service.TranslateMessageService;
import org.co.service.mapper.TranslateMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 翻译消息控制器（后台管理）
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@RestController
@RequestMapping("/admin/system/translate-messages")
public class TranslateMessageController {
    
    @Autowired
    private TranslateMessageService translateMessageService;
    
    @Autowired
    private TranslateMessageMapper translateMessageMapper;
    
    /**
     * 获取翻译消息列表（分页）
     */
    @GetMapping
    @RequiresPermission("system:translate:query")
    public BaseResponse<PageResult<TranslateMessage>> getTranslateMessageList(
            PageParam pageParam,
            @RequestParam(required = false) Integer errorCode,
            @RequestParam(required = false) String messageKey,
            @RequestParam(required = false) String sourceLanguage,
            @RequestParam(required = false) String targetLanguage) {
        LambdaQueryWrapper<TranslateMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(errorCode != null, TranslateMessage::getErrorCode, errorCode)
               .like(messageKey != null && !messageKey.isEmpty(), TranslateMessage::getMessageKey, messageKey)
               .eq(sourceLanguage != null && !sourceLanguage.isEmpty(), TranslateMessage::getSourceLanguage, sourceLanguage)
               .eq(targetLanguage != null && !targetLanguage.isEmpty(), TranslateMessage::getTargetLanguage, targetLanguage)
               .orderByDesc(TranslateMessage::getCreateTime);
        
        PageResult<TranslateMessage> pageResult = translateMessageMapper.selectPage(pageParam, wrapper);
        return BaseResponse.success(pageResult);
    }
    
    /**
     * 根据ID获取翻译消息详情
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:translate:query")
    public BaseResponse<TranslateMessage> getTranslateMessageById(@PathVariable Long id) {
        TranslateMessage message = translateMessageService.getById(id);
        return BaseResponse.success(message);
    }
    
    /**
     * 创建翻译消息
     */
    @PostMapping
    @RequiresPermission("system:translate:add")
    public BaseResponse<TranslateMessage> createTranslateMessage(@RequestBody TranslateMessage message) {
        translateMessageService.save(message);
        return BaseResponse.success(message);
    }
    
    /**
     * 更新翻译消息
     */
    @PutMapping("/{id}")
    @RequiresPermission("system:translate:edit")
    public BaseResponse<TranslateMessage> updateTranslateMessage(@PathVariable Long id, @RequestBody TranslateMessage message) {
        message.setId(id);
        translateMessageService.updateById(message);
        return BaseResponse.success(message);
    }
    
    /**
     * 删除翻译消息
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:translate:delete")
    public BaseResponse<Void> deleteTranslateMessage(@PathVariable Long id) {
        translateMessageService.removeById(id);
        return BaseResponse.success(null);
    }
    
    /**
     * 批量删除翻译消息
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:translate:delete")
    public BaseResponse<Void> batchDeleteTranslateMessages(@RequestBody java.util.List<Long> ids) {
        translateMessageService.removeByIds(ids);
        return BaseResponse.success(null);
    }
}

