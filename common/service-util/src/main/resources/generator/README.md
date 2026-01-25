# 听书项目代码生成器

基于 MyBatis-Plus 3.5.3.1 官方代码生成器，为听书项目量身定制的代码生成工具。

## 功能特点

- **自动生成完整 CRUD 代码**：Entity、Mapper、Service、ServiceImpl、Controller
- **符合项目代码规范**：继承 BaseEntity、使用 @Schema 注解、集成 Swagger 3
- **交互式配置**：通过命令行交互输入数据库连接信息和模块名
- **Freemarker 模板引擎**：支持自定义模板，灵活扩展
- **集成项目特性**：自动添加 @GuiguLogin 注解、统一返回 Result

## 使用方法

### 1. 确保依赖已添加

在 `common/service-util/pom.xml` 中已添加以下依赖：

```xml
<!-- 代码生成器 -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-generator</artifactId>
    <version>3.5.3.1</version>
</dependency>
<dependency>
    <groupId>org.freemarker</groupId>
    <artifactId>freemarker</artifactId>
</dependency>
```

### 2. 运行代码生成器

运行 `TingshuCodeGenerator` 的 main 方法：

```java
com.atguigu.tingshu.common.generator.TingshuCodeGenerator
```

### 3. 按提示输入配置信息

```
================================================
        听书项目代码生成器 - MyBatis-Plus
================================================

请输入数据库URL (如: jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true):
jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true

请输入数据库用户名:
root

请输入数据库密码:
your_password

请输入模块名 (如: point, user, album):
point

请输入表名，多个表用逗号分隔 (如: points_rule,points_record):
points_rule,points_record

请输入作者名:
YourName

请输入生成路径 (直接回车使用默认路径):
D:\develop\code\202512_project\tingshu\tingshu-parent
```

## 配置说明

### 数据库连接配置

| 参数 | 说明 | 示例 |
|------|------|------|
| URL | JDBC 连接字符串 | `jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true` |
| 用户名 | 数据库用户名 | `root` |
| 密码 | 数据库密码 | `your_password` |

### 模块配置

| 参数 | 说明 | 示例 |
|------|------|------|
| 模块名 | 业务模块名 | `point`、`user`、`album` |
| 表名 | 要生成代码的表名，多个用逗号分隔 | `points_rule,points_record` |
| 作者名 | 代码作者注释 | `YourName` |
| 生成路径 | 代码输出目录 | 默认当前项目 src/main/java |

### 数据库连接优化建议

为了更好地读取表注释，建议在 URL 中添加以下参数：

**MySQL:**
```properties
useInformationSchema=true
```

**完整示例:**
```properties
jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useInformationSchema=true
```

## 生成代码结构

### 目录结构

```
com.atguigu.tingshu
├── model
│   └── {模块名}
│       └── {Entity}.java          # 实体类
├── vo
│   └── {模块名}
│       └── {Entity}QueryVo.java   # 查询VO
├── mapper
│   └── {模块名}
│       └── {Entity}Mapper.java    # Mapper接口
├── service
│   └── {模块名}
│       ├── {Entity}Service.java   # 服务接口
│       └── impl
│           └── {Entity}ServiceImpl.java  # 服务实现
└── api
    └── {模块名}
        └── {Entity}ApiController.java    # API控制器
```

### Entity 实体类

```java
@Data
@Schema(description = "积分规则")
@TableName("points_rule")
public class PointsRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规则名称")
    @TableField("rule_name")
    private String ruleName;

    @Schema(description = "规则类型")
    @TableField("rule_type")
    private Integer ruleType;
}
```

### Mapper 接口

```java
public interface PointsRuleMapper extends BaseMapper<PointsRule> {
}
```

### Service 接口

```java
public interface PointsRuleService extends IService<PointsRule> {
    IPage<PointsRule> findPointsRulePage(Page<PointsRule> pageParam, PointsRuleQueryVo pointsRuleQueryVo);
    void savePointsRule(PointsRule pointsRule);
    void updatePointsRule(Long id, PointsRule pointsRule);
    void removePointsRule(Long id);
    PointsRule getPointsRuleById(Long id);
}
```

### Service 实现类

```java
@Service
public class PointsRuleServiceImpl extends ServiceImpl<PointsRuleMapper, PointsRule> implements PointsRuleService {
    @Override
    public IPage<PointsRule> findPointsRulePage(Page<PointsRule> pageParam, PointsRuleQueryVo pointsRuleQueryVo) {
        return baseMapper.selectPage(pageParam, new LambdaQueryWrapper<PointsRule>());
    }
    // ... 其他方法实现
}
```

### Controller 控制器

```java
@Tag(name = "积分规则管理")
@RestController
@RequestMapping("/api/points/rule")
public class PointsRuleApiController {

    @Autowired
    private PointsRuleService pointsRuleService;

    @PostMapping("/findPointsRulePage/{page}/{limit}")
    @Operation(summary = "积分规则分页查询")
    @GuiguLogin(required = true)
    public Result<Page<PointsRule>> findPointsRulePage(@PathVariable Long page, @PathVariable Long limit, PointsRuleQueryVo pointsRuleQueryVo) {
        // 实现代码
    }
}
```

## API 接口规范

### 接口路径

```
POST   /api/{模块名}/{实体小写}/find{实体名}Page/{page}/{limit}  # 分页查询
POST   /api/{模块名}/{实体小写}/save{实体名}                     # 新增
PUT    /api/{模块名}/{实体小写}/update{实体名}/{id}              # 更新
DELETE /api/{模块名}/{实体小写}/remove{实体名}/{id}              # 删除
GET    /api/{模块名}/{实体小写}/get{实体名}/{id}                 # 根据ID查询
```

### 请求示例

```json
// 新增请求
POST /api/points/rule/savePointsRule
Content-Type: application/json

{
    "ruleName": "充值积分规则",
    "ruleType": 1,
    "ratio": 0.1,
    "minAmount": 0.0,
    "maxAmount": 10000.0,
    "status": 1
}

// 分页查询请求
POST /api/points/rule/findPointsRulePage/1/10
Content-Type: application/x-www-form-urlencoded

ruleType=1
status=1
```

## 注意事项

1. **表名前缀**：代码生成器会自动过滤 `tingshu_` 和 `sys_` 前缀的表
2. **继承 BaseEntity**：所有实体类都会自动继承 `BaseEntity`，包含 `id`、`createTime`、`updateTime`、`isDeleted` 字段
3. **Swagger 注解**：自动添加 `@Schema`、`@Operation` 等 Swagger 3 注解
4. **权限控制**：所有接口自动添加 `@GuiguLogin(required = true)` 注解
5. **软删除**：使用 `@TableLogic` 注解实现软删除功能

## 自定义模板

模板文件位于 `src/main/resources/templates/` 目录：

- `entity.java.ftl` - 实体类模板
- `mapper.java.ftl` - Mapper接口模板
- `service.java.ftl` - Service接口模板
- `serviceImpl.java.ftl` - Service实现类模板
- `controller.java.ftl` - Controller控制器模板
- `vo.java.ftl` - QueryVo查询对象模板

如需自定义模板，可修改对应的 `.ftl` 文件。

## 常见问题

### Q: 生成的代码放在哪里？
A: 默认生成到项目的 `src/main/java` 目录，您也可以指定完整的绝对路径。

### Q: 如何只生成部分代码？
A: 目前代码生成器会生成完整的 CRUD 代码，如需选择性生成，可以注释掉对应的模板配置。

### Q: 生成的代码不符合项目规范怎么办？
A: 您可以修改 `templates` 目录下的 Freemarker 模板文件来调整生成规则。

### Q: 如何添加自定义字段处理？
A: 在 `TingshuCodeGenerator` 的 `strategyConfig` 中可以配置字段处理规则。

## 版本信息

- MyBatis-Plus: 3.5.3.1
- Spring Boot: 3.0.5
- Java: 17
- Freemarker: 最新版本
