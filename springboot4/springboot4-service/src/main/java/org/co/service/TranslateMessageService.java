package org.co.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.co.framework.entity.TranslateMessage;

/**
 * 翻译消息服务接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface TranslateMessageService extends IService<TranslateMessage> {
    // 继承 IService 即可使用基本的 CRUD 方法
}
