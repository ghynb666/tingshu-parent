# 听书项目功能实现接口分割规则

## 一、规则适用范围

本规则适用于听书项目（tingshu-parent）中所有新功能的开发，包括但不限于：
- 新增业务功能
- 现有功能扩展
- 接口重构与优化

## 二、核心原则

1. **接口粒度拆分**：每个功能点必须拆分为多个独立接口，避免单个大接口实现
2. **分层设计**：严格遵循 Controller → Service → Repository 分层架构
3. **单一职责**：每个接口只负责一个具体功能点
4. **依赖倒置**：基于接口编程，高层模块不依赖低层模块的具体实现
5. **可测试性**：每个接口独立可测试，便于单元测试和集成测试

## 三、接口分割标准

### 1. 功能维度拆分

| 功能模块 | 接口类型 | 分割示例 |
|---------|---------|---------|
| 用户管理 | 控制器接口 | - `UserController.getUserInfo()`<br>- `UserController.updateUserInfo()`<br>- `UserController.deleteUser()` |
|  | 服务接口 | - `UserService.getUserInfo()`<br>- `UserService.updateUserInfo()`<br>- `UserService.deleteUser()` |
|  | 数据访问接口 | - `UserMapper.selectById()`<br>- `UserMapper.updateById()`<br>- `UserMapper.deleteById()` |
| 专辑管理 | 控制器接口 | - `AlbumController.getAlbumInfo()`<br>- `AlbumController.createAlbum()`<br>- `AlbumController.updateAlbumStatus()` |
|  | 服务接口 | - `AlbumService.getAlbumInfo()`<br>- `AlbumService.createAlbum()`<br>- `AlbumService.updateAlbumStatus()` |
|  | 数据访问接口 | - `AlbumMapper.selectById()`<br>- `AlbumMapper.insert()`<br>- `AlbumMapper.updateStatus()` |

### 2. 调用链拆分

每个功能实现必须拆分为完整的调用链，包括：

```
Controller 接口 → Service 接口 → Repository 接口
```

**示例**：用户信息查询功能

| 层级 | 接口名称 | 职责 |
|------|---------|------|
| Controller | `UserController.getUserInfo(Long userId)` | 处理HTTP请求，参数校验，返回响应 |
| Service | `UserService.getUserInfo(Long userId)` | 业务逻辑处理，缓存管理 |
| Repository | `UserMapper.selectById(Long userId)` | 数据库查询操作 |
| 外部调用 | `UserFeignClient.getUserInfo(Long userId)` | 服务间调用接口 |

## 四、实现流程

1. **需求分析**：明确功能点和业务流程
2. **接口规划**：根据功能拆分为多个接口，定义接口签名和参数
3. **接口设计**：编写接口文档，定义请求/响应格式
4. **实现顺序**：
   - 先实现底层 Repository 接口
   - 再实现 Service 接口
   - 最后实现 Controller 接口
5. **测试验证**：每个接口独立测试，确保功能正确性
6. **集成测试**：验证完整调用链的正确性

## 五、接口设计规范

### 1. 命名规范

- **接口名称**：使用动词+名词形式，如 `getUserInfo()`、`createAlbum()`
- **参数命名**：清晰描述参数含义，如 `userId`、`albumId`
- **返回值命名**：使用明确的类型，如 `UserInfoVo`、`AlbumInfoDto`

### 2. 参数验证

- **Controller 层**：使用 `@Valid` 注解和 JSR-303 校验
- **Service 层**：业务规则验证
- **Repository 层**：数据完整性验证

### 3. 异常处理

- 定义统一的异常类型和错误码
- 每个接口明确异常抛出情况
- 统一的全局异常处理机制

### 4. 文档规范

- 使用 Swagger/Knife4j 生成接口文档
- 每个接口添加详细的 Javadoc 注释
- 说明接口功能、参数、返回值、异常情况

## 六、示例实现计划

以「新增专辑评论功能」为例，实现计划分割如下：

### 1. 接口规划

| 接口类型 | 接口名称 | 职责 |
|---------|---------|------|
| Controller | `CommentController.addComment()` | 添加评论 |
| Controller | `CommentController.getCommentList()` | 获取评论列表 |
| Controller | `CommentController.likeComment()` | 点赞评论 |
| Service | `CommentService.addComment()` | 评论业务逻辑 |
| Service | `CommentService.getCommentList()` | 获取评论列表 |
| Service | `CommentService.likeComment()` | 点赞逻辑 |
| Repository | `CommentMapper.insert()` | 插入评论 |
| Repository | `CommentMapper.selectListByAlbumId()` | 查询专辑评论 |
| Repository | `CommentMapper.updateLikeCount()` | 更新点赞数 |

### 2. 实现顺序

| 阶段 | 实现内容 | 依赖关系 |
|------|---------|---------|
| 1 | 实现 `CommentMapper` 接口 | 无 |
| 2 | 实现 `CommentService` 接口 | 依赖 `CommentMapper` |
| 3 | 实现 `CommentController` 接口 | 依赖 `CommentService` |
| 4 | 编写单元测试 | 依赖所有接口 |
| 5 | 编写集成测试 | 依赖完整调用链 |

## 七、验证与检查

1. **代码审查**：新功能实现必须经过代码审查，重点检查接口分割是否合理
2. **测试覆盖**：每个接口必须有对应的单元测试，覆盖率不低于80%
3. **文档完整性**：所有接口必须有完整的文档描述
4. **性能测试**：关键接口必须进行性能测试，确保满足性能要求

## 八、例外情况

以下情况可以适当调整接口分割规则：

1. **简单查询功能**：单一表查询可以合并简单接口
2. **性能敏感功能**：为了性能优化，可以合并部分接口
3. **第三方集成**：与第三方系统集成时，可根据对方接口设计调整

## 九、工具支持

1. **IDE插件**：使用 IDEA 插件如 SonarLint 进行代码质量检查
2. **测试框架**：使用 JUnit 5 + Mockito 进行单元测试
3. **文档工具**：使用 Knife4j 生成在线接口文档
4. **代码生成**：使用 MyBatis-Plus Generator 生成基础接口代码

## 十、实施要求

1. **团队培训**：所有开发人员必须学习并遵守本规则
2. **代码模板**：提供标准化的接口设计模板
3. **审查机制**：代码审查中必须包含接口分割检查项
4. **持续改进**：定期回顾和优化接口设计规则

---

**创建日期**：2026-01-24
**适用版本**：听书项目 v1.0+
**维护责任人**：项目开发团队