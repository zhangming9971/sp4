package org.co.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.co.framework.entity.TranslateMessage;
import org.co.framework.mybatis.core.mapper.BaseMapperX;

/**
 * 翻译消息Mapper接口
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public interface TranslateMessageMapper extends BaseMapperX<TranslateMessage> {
    // 继承 BaseMapperX 即可使用 selectPage 方法
}
