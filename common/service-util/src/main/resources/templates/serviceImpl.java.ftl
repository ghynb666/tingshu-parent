package ${package.ServiceImpl};

import ${package.Entity}.${entity};
import ${package.Entity}.${entity}QueryVo;
import ${package.Mapper}.${entity}Mapper;
import ${package.Service}.${entity}Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * ${table.comment!} 服务实现类
 *
 * @author ${author}
 */
@Service
public class ${entity}ServiceImpl extends ServiceImpl<${entity}Mapper, ${entity}> implements ${entity}Service {

    /**
     * ${table.comment!}分页查询
     * @param pageParam 分页参数
     * @param ${entity?uncap_first}QueryVo 查询条件
     * @return 分页结果
     */
    @Override
    public IPage<${entity}> find${entity}Page(Page<${entity}> pageParam, ${entity}QueryVo ${entity?uncap_first}QueryVo) {
        return baseMapper.selectPage(pageParam, new LambdaQueryWrapper<${entity}>());
    }

    /**
     * 保存${table.comment!}
     * @param ${entity?uncap_first} ${table.comment!}信息
     */
    @Override
    public void save${entity}(${entity} ${entity?uncap_first}) {
        baseMapper.insert(${entity?uncap_first});
    }

    /**
     * 更新${table.comment!}
     * @param id 主键ID
     * @param ${entity?uncap_first} ${table.comment!}信息
     */
    @Override
    public void update${entity}(Long id, ${entity} ${entity?uncap_first}) {
        ${entity} existing${entity} = baseMapper.selectById(id);
        if (existing${entity} != null) {
            ${entity?uncap_first}.setId(id);
            baseMapper.updateById(${entity?uncap_first});
        }
    }

    /**
     * 删除${table.comment!}
     * @param id 主键ID
     */
    @Override
    public void remove${entity}(Long id) {
        baseMapper.deleteById(id);
    }

    /**
     * 根据ID查询${table.comment!}
     * @param id 主键ID
     * @return ${table.comment!}信息
     */
    @Override
    public ${entity} get${entity}ById(Long id) {
        return baseMapper.selectById(id);
    }
}
