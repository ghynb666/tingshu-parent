package ${package.Controller};

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import ${package.Entity}.${entity};
import ${package.Entity}.${entity}QueryVo;
import ${package.Service}.${entity}Service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * ${table.comment!} API控制器
 *
 * @author ${author}
 */
@Tag(name = "${table.comment!}管理")
@RestController
@RequestMapping("/api/${moduleName}/${entity?uncap_first}")
@SuppressWarnings({"all"})
public class ${entity}ApiController {

    @Autowired
    private ${entity}Service ${entity?uncap_first}Service;

    @PostMapping("/find${entity}Page/{page}/{limit}")
    @Operation(summary = "${table.comment!}分页查询")
    @GuiguLogin(required = true)
    public Result<Page<${entity}>> find${entity}Page(@PathVariable Long page,
                                                      @PathVariable Long limit,
                                                      ${entity}QueryVo ${entity?uncap_first}QueryVo) {
        Page<${entity}> pageParam = new Page<>(page, limit);
        pageParam = (Page<${entity}>) ${entity?uncap_first}Service.find${entity}Page(pageParam, ${entity?uncap_first}QueryVo);
        return Result.ok(pageParam);
    }

    @PostMapping("/save${entity}")
    @Operation(summary = "新增${table.comment!}")
    @GuiguLogin(required = true)
    public Result save${entity}(@RequestBody ${entity} ${entity?uncap_first}) {
        ${entity?uncap_first}Service.save${entity}(${entity?uncap_first});
        return Result.ok();
    }

    @PutMapping("/update${entity}/{id}")
    @Operation(summary = "更新${table.comment!}")
    @GuiguLogin(required = true)
    public Result update${entity}(@PathVariable Long id, @RequestBody ${entity} ${entity?uncap_first}) {
        ${entity?uncap_first}Service.update${entity}(id, ${entity?uncap_first});
        return Result.ok();
    }

    @DeleteMapping("/remove${entity}/{id}")
    @Operation(summary = "删除${table.comment!}")
    @GuiguLogin(required = true)
    public Result remove${Entity}(@PathVariable Long id) {
        ${entity?uncap_first}Service.remove${entity}(id);
        return Result.ok();
    }

    @GetMapping("/get${entity}/{id}")
    @Operation(summary = "根据ID查询${table.comment!}")
    @GuiguLogin(required = true)
    public Result<${entity}> get${entity}(@PathVariable Long id) {
        ${entity} ${entity?uncap_first} = ${entity?uncap_first}Service.get${entity}ById(id);
        return Result.ok(${entity?uncap_first});
    }
}
