package ${package};

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * ${table.comment!}查询VO
 *
 * @author ${author}
 */
@Data
@Schema(description = "${table.comment!}查询")
public class ${entity}QueryVo implements Serializable {

    private static final long serialVersionUID = 1L;

<#list table.fields as field>
    <#if field.keyFlag || field.name == 'create_time' || field.name == 'update_time' || field.name == 'is_deleted'>
        <#continue>
    </#if>
    /**
     * ${field.comment!}
     */
    @Schema(description = "${field.comment!}")
    private ${field.propertyType} ${field.propertyName};
</#list>
}
