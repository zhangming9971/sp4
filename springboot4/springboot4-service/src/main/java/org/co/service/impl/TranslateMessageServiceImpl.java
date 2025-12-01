package org.co.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.TranslateMessage;
import org.co.service.TranslateMessageService;
import org.co.service.mapper.TranslateMessageMapper;
import org.springframework.stereotype.Service;

/**
 * 翻译消息服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class TranslateMessageServiceImpl extends ServiceImpl<TranslateMessageMapper, TranslateMessage> implements TranslateMessageService {
    // 继承 ServiceImpl 即可使用基本的 CRUD 方法
}
