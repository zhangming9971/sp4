package org.co.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.co.framework.entity.SysDict;
import org.co.service.SysDictService;
import org.co.service.mapper.SysDictMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统字典类型服务实现类
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {
    
    @Override
    public SysDict getByCode(String code) {
        return this.getBaseMapper().selectOne(SysDict::getCode, code);
    }
    
    @Override
    public List<SysDict> getEnabledList() {
        return this.getBaseMapper().selectList(SysDict::getStatus, 1);
    }
}
