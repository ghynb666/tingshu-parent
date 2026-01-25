package ${package.Entity};

<#if swagger>
import io.swagger.v3.oas.annotations.media.Schema;
</#if>
import lombok.Data;
<#if entityLombokModel>

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
</#if>
<#if superEntityClass??>
import ${superEntityClass};
<#else>
import java.io.Serializable;
</#if>

<#if entityTableModel>
import java.util.Map;
import java.util.HashMap;
</#if>

/**
 * ${table.comment!}
 *
 * @author ${author}
 */
@Data
<#if swagger>
@Schema(description = "${table.comment!}")
</#if>
<#if entityLombokModel>
@TableName("${table.name}")
</#if>
<#if superEntityClass??>
public class ${entity} extends ${superEntityClass} <#if entityTableModel>implements Serializable</#if> {
<#else>
public class ${entity} <#if entityTableModel>implements Serializable</#if> {
</#if>

    private static final long serialVersionUID = 1L;

<#-- 循环遍历字段 -->
<#list table.fields as field>
    <#if field.keyFlag>
        <#assign keyPropertyName="${field.propertyName}">
    </#if>

    <#if field.keyFlag>
    /**
     * ${field.comment!}
     */
    <#if swagger>
    @Schema(description = "${field.comment!}")
    </#if>
    <#if field.keyIdentityFlag>
    @TableId(type = IdType.AUTO)
    </#if>
    <#if !field.keyIdentityFlag && field.keyFlag>
    @TableId(type = IdType.ASSIGN_ID)
    </#if>
    <#if field.convert>
    @TableField("${field.name}")
    </#if>
    <#if field.propertyType == 'Integer'>
    private ${field.propertyType} ${field.propertyName};
    <#else>
    private ${field.propertyType} ${field.propertyName};
    </#if>
    <#elseif field.fill?? || field.convert>
    /**
     * ${field.comment!}
     */
    <#if swagger>
    @Schema(description = "${field.comment!}")
    </#if>
    <#if field.convert>
    @TableField("${field.name}")
    </#if>
    <#if field.propertyType == 'Integer'>
    private ${field.propertyType} ${field.propertyName};
    <#else>
    private ${field.propertyType} ${field.propertyName};
    </#if>
    <#else>
    <#if field.propertyType != 'Date' && field.propertyType != 'LocalDateTime' && field.propertyType != 'BigDecimal'>
    /**
     * ${field.comment!}
     */
    <#if swagger>
    @Schema(description = "${field.comment!}")
    </#if>
    <#if field.convert>
    @TableField("${field.name}")
    </#if>
    private ${field.propertyType} ${field.propertyName};
    </#if>
    </#if>
</#list>

<#if entityTableModel>
    @TableField(exist = false)
    private Map<String,Object> param = new HashMap<>();
</#if>
}
