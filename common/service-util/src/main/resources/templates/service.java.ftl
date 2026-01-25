package ${package.Service};

import ${package.Entity}.${entity};
import ${package.Entity}.${entity}QueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * ${table.comment!} 服务接口
 *
 * @author ${author}
 */
public interface ${entity}Service extends IService<${entity}> {

    /**
     * ${table.comment!}分页查询
     * @param pageParam 分页参数
     * @param ${entity}QueryVo 查询条件
     * @return 分页结果
     */
    IPage<${entity}> find${entity}Page(Page<${entity}> pageParam, ${entity}QueryVo ${entity?uncap_first}QueryVo);

    /**
     * 保存${table.comment!}
     * @param ${entity?uncap_first} ${table.comment!}信息
     */
    void save${entity}(${entity} ${entity?uncap_first});

    /**
     * 更新${table.comment!}
     * @param id 主键ID
     * @param ${entity?uncap_first} ${table.comment!}信息
     */
    void update${entity}(Long id, ${entity} ${entity?uncap_first});

    /**
     * 删除${table.comment!}
     * @param id 主键ID
     */
    void remove${entity}(Long id);

    /**
     * 根据ID查询${table.comment!}
     * @param id 主键ID
     * @return ${table.comment!}信息
     */
    ${entity} get${entity}ById(Long id);
}
