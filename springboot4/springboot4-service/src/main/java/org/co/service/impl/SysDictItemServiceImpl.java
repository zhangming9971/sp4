package org.co.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysDictItem;
import org.co.service.SysDictItemService;
import org.co.service.mapper.SysDictItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统字典项服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysDictItemServiceImpl extends ServiceImpl<SysDictItemMapper, SysDictItem> implements SysDictItemService {
    
    @Autowired
    private SysDictItemMapper sysDictItemMapper;
    
    @Override
    public List<SysDictItem> getListByDictCode(String dictCode) {
        return sysDictItemMapper.selectListByDictCode(dictCode);
    }
    
    @Override
    public List<SysDictItem> getListByDictId(Long dictId) {
        return sysDictItemMapper.selectListByDictId(dictId);
    }
    
    @Override
    public SysDictItem getByDictCodeAndValue(String dictCode, String value) {
        return this.getOne(
            new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictCode, dictCode)
                .eq(SysDictItem::getValue, value)
        );
    }
    
    @Override
    public List<SysDictItem> getEnabledListByDictCode(String dictCode) {
        return this.list(
            new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictCode, dictCode)
                .eq(SysDictItem::getStatus, 1)
                .orderByAsc(SysDictItem::getSort)
        );
    }
}


