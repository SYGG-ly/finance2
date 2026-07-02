# Feature Spec: 后台权限管理与财务收支记账系统

## 1. Background

本项目是一个前后端分离的后台管理系统，用于完成实习项目中常见的全栈开发能力考核。系统将后台权限管理和财务收支记账业务结合在一起，既覆盖用户、角色、菜单、权限等后台基础模块，也覆盖收支分类、收支记录、金额统计、图表展示、Excel 导出、操作日志和 AI 日志审计等业务能力。

当前代码位于 `F:\实习项目`，前端使用 Vue 3、TypeScript、Vite、Element Plus、Pinia、Vue Router、Axios、ECharts；后端使用 Spring Boot 3、Spring Security、JWT、MyBatis-Plus、MySQL、Apache POI。数据库使用 MySQL 8.0，接口风格为 RESTful API，权限模型为 RBAC。

该系统需要解决以下问题：

- 用户登录后需要根据角色看到不同菜单。
- 管理员需要维护用户、角色、菜单和权限。
- 财务相关用户需要维护收入、支出分类和收支记录。
- 系统需要根据筛选条件统计收入、支出和结余。
- 工作台需要用图表直观展示财务数据。
- 关键操作需要记录日志，并支持 AI 审计辅助分析。

## 2. Goals

- 实现一套可运行、可演示、可验收的后台权限管理系统。
- 实现登录认证、JWT 鉴权、动态菜单、角色授权和接口权限校验。
- 实现用户管理、角色管理、菜单管理等后台基础模块。
- 实现收支分类、收支记录、多条件筛选、金额统计、批量删除和 Excel 导出。
- 实现工作台数据展示，包括总收入、总支出、当前结余、月度趋势、支出分类占比、近 7 日收支柱状图。
- 实现操作日志记录、日志分页查询和 AI 日志审计。
- 规划银行卡管理模块，为后续收支记录绑定资金账户、按银行卡统计收支做扩展准备。
- 保持前后端分层清晰，接口返回结构统一，便于维护和答辩说明。

## 3. Non-goals

- 不接入真实支付、银行流水或第三方财务系统。
- 不直接连接真实银行接口，不自动同步银行卡流水。
- 不实现发票、报销、预算、审批流等复杂财务模块。
- 不实现多租户、部门组织树、岗位体系等企业级组织架构。
- 不实现移动端 App。
- 不实现分布式、微服务、高并发架构。
- 不实现完整 BI 报表平台，仅提供基础图表统计。
- 不把真实数据库密码、DeepSeek API Key 等敏感信息写入文档或提交到 GitHub。

## 4. Users / Actors

- 超级管理员 `SUPER_ADMIN`

  默认账号为 `admin / 123456`。可以管理用户、角色、菜单、分类、收支记录、操作日志，并可使用 AI 日志审计。超级管理员拥有全部权限。

- 财务管理员 `FINANCE_ADMIN`

  默认账号为 `finance / 123456`。可以查看工作台，管理收支分类和收支记录，导出财务数据。银行卡模块实现后，可维护银行卡基础信息并查看银行卡维度的收支数据。不能使用超级管理员专属的 AI 日志审计能力。

- 普通用户 `NORMAL_USER`

  默认账号为 `user01 / 123456`。可以查看工作台，维护自己创建的收支记录。银行卡模块实现后，可维护自己名下的银行卡信息。不能查看、编辑或删除他人记录。

- 未登录用户

  只能访问登录页和登录接口。访问受保护页面或接口时必须被拦截。

## 5. Requirements

### R1: 登录认证

Description:

系统必须提供账号密码登录、JWT 签发、当前用户查询、退出登录和未登录拦截能力。前端登录成功后保存 token 和用户信息，后续请求自动携带 `Authorization: Bearer <token>`。

Acceptance Criteria:

- Given 用户输入正确账号和密码，When 提交登录请求，Then 后端返回 JWT token、用户信息、角色信息和菜单权限。
- Given 用户输入错误密码，When 提交登录请求，Then 后端拒绝登录并返回错误提示。
- Given 用户未登录，When 访问受保护页面或接口，Then 系统拒绝访问并跳转登录页或返回未认证错误。
- Given token 非法或过期，When 前端请求受保护接口，Then 前端清空本地登录状态并跳转登录页。
- Given 用户刷新页面，When localStorage 中存在有效 token 和用户信息，Then 登录状态保持。

### R2: 用户管理

Description:

系统必须支持用户分页查询、新增、编辑、状态切换、重置密码和详情查看。用户密码使用 BCrypt 加密保存。

Acceptance Criteria:

- Given 管理员进入用户管理页面，When 查询用户列表，Then 系统按分页返回用户数据。
- Given 管理员输入用户名、姓名、角色或状态条件，When 点击查询，Then 用户列表按条件过滤。
- Given 管理员新增用户，When 用户名唯一且字段合法，Then 用户创建成功并可登录。
- Given 管理员重置用户密码，When 操作成功，Then 用户密码恢复为默认密码 `123456`。
- Given 用户被禁用，When 该用户尝试登录，Then 系统拒绝登录。

### R3: 角色管理

Description:

系统必须支持角色列表、新增、编辑、删除和菜单权限分配。角色通过 `sys_role_menu` 绑定菜单和按钮权限。

Acceptance Criteria:

- Given 管理员新增角色，When 角色编码唯一且字段合法，Then 角色创建成功。
- Given 管理员编辑角色，When 修改角色名称、备注或状态，Then 角色信息保存成功。
- Given 角色已被用户绑定，When 管理员尝试删除该角色，Then 系统拒绝删除并返回提示。
- Given 管理员为角色分配菜单权限，When 用户重新登录，Then 用户菜单与新权限保持一致。
- Given 用户没有某个权限标识，When 直接请求该权限对应接口，Then 后端拒绝访问。

### R4: 菜单与权限管理

Description:

系统必须提供菜单树维护能力。菜单既用于前端侧边栏展示，也用于后端接口权限校验。按钮权限以 `BUTTON` 类型菜单保存。

Acceptance Criteria:

- Given 管理员进入菜单管理页面，When 查询菜单树，Then 系统返回树形菜单结构。
- Given 管理员新增或编辑菜单，When 路由、权限标识、排序等字段合法，Then 菜单保存成功。
- Given 菜单存在子节点，When 管理员尝试删除该菜单，Then 系统拒绝删除。
- Given 不同角色登录系统，When 前端加载菜单，Then 只展示该角色拥有权限的菜单。
- Given 菜单被禁用或逻辑删除，When 查询菜单树，Then 默认不作为可用菜单展示。

### R5: 收支分类管理

Description:

系统必须支持收入分类和支出分类维护，为收支记录录入提供标准化选项。

Acceptance Criteria:

- Given 财务管理员新增分类，When 分类名称、类型、排序等字段合法，Then 分类创建成功。
- Given 同一类型下存在相同分类名称，When 再次新增或编辑为相同名称，Then 系统拒绝保存。
- Given 分类被收支记录引用，When 管理员尝试删除分类，Then 系统拒绝删除。
- Given 用户新增收支记录，When 选择记录类型，Then 分类选项只展示对应类型分类。
- Given 分类被禁用，When 用户新增记录，Then 该分类不应作为可选项使用。

### R6: 收支记录管理

Description:

系统必须支持收入和支出记录的新增、编辑、删除、详情查看、分页展示和创建人归属控制。

Acceptance Criteria:

- Given 用户新增收支记录，When 金额大于 0、类型与分类匹配且字段合法，Then 记录创建成功。
- Given 用户查看记录列表，When 数据存在，Then 列表展示记录编号、类型、分类、金额、业务日期、备注、创建人和创建时间。
- Given 普通用户尝试修改或删除他人记录，When 提交请求，Then 系统拒绝越权操作。
- Given 管理员查看记录，When 管理员具备对应权限，Then 可以查看权限范围内记录。
- Given 用户删除记录，When 删除成功，Then 记录被逻辑删除，列表和统计结果同步更新。

### R7: 多条件筛选

Description:

系统必须支持按收支类型、分类、备注关键字、开始日期、结束日期等条件筛选收支记录，并驱动统计区域同步刷新。

Acceptance Criteria:

- Given 用户选择收支类型，When 查询列表，Then 只返回对应类型记录。
- Given 用户选择分类，When 查询列表，Then 只返回对应分类记录。
- Given 用户输入备注关键字，When 查询列表，Then 只返回备注匹配的记录。
- Given 用户选择日期区间，When 开始日期小于或等于结束日期，Then 系统按业务日期区间筛选。
- Given 开始日期大于结束日期，When 用户查询，Then 系统阻止查询并返回校验提示。

### R8: 金额统计

Description:

系统必须根据当前筛选条件统计总收入、总支出和当前结余。统计结果必须与列表筛选条件保持一致。

Acceptance Criteria:

- Given 当前条件下存在收入记录，When 查询统计，Then 总收入等于收入金额之和。
- Given 当前条件下存在支出记录，When 查询统计，Then 总支出等于支出金额之和。
- Given 当前条件下同时存在收入和支出，When 查询统计，Then 当前结余等于总收入减总支出。
- Given 当前条件下无数据，When 查询统计，Then 收入、支出和结余均返回 0。
- Given 普通用户查询统计，When 其只拥有个人数据权限，Then 统计结果只包含该用户自己的记录。

### R9: 工作台图表

Description:

系统必须在工作台展示财务概览和 ECharts 图表，包括月度收支趋势、支出分类占比和近 7 日收支柱状图。

Acceptance Criteria:

- Given 用户打开工作台，When 仪表盘接口返回数据，Then 页面展示总收入、总支出和当前结余。
- Given 最近 6 个月存在收支数据，When 渲染月度趋势图，Then 图表展示收入和支出折线。
- Given 支出记录存在分类，When 渲染支出分类占比，Then 图表按分类聚合支出金额。
- Given 最近 7 天存在业务日期落在范围内的记录，When 渲染近 7 日图表，Then 柱状图展示每日收入和支出。
- Given 最近 7 天没有业务日期范围内的数据，When 渲染图表，Then 图表数据为 0，不应报错。

### R10: Excel 导出

Description:

系统必须支持将当前筛选条件下的收支记录导出为 Excel 文件。后端使用 Apache POI 生成文件，前端以 blob 方式下载。

Acceptance Criteria:

- Given 用户设置筛选条件，When 点击导出，Then 系统导出当前筛选结果。
- Given 用户具备导出权限，When 导出完成，Then Excel 文件可以正常打开。
- Given Excel 文件生成成功，When 用户打开文件，Then 中文内容、金额和日期格式显示正常。
- Given 普通用户导出，When 文件生成，Then 文件不包含他人数据。

### R11: 批量删除

Description:

系统必须支持收支记录批量删除。批量删除仍需要逐条执行权限校验，删除方式为逻辑删除。

Acceptance Criteria:

- Given 用户未选择任何记录，When 点击批量删除，Then 前端阻止提交并提示选择数据。
- Given 用户选择多条有权限记录，When 执行批量删除，Then 系统将这些记录逻辑删除。
- Given 用户选择了无权限记录，When 执行批量删除，Then 后端拒绝越权操作。
- Given 批量删除完成，When 刷新列表，Then 已删除记录不再展示。

### R12: 操作日志

Description:

系统必须记录关键业务操作，并提供日志分页查询能力。日志用于追踪用户行为，也为 AI 日志审计提供数据来源。

Acceptance Criteria:

- Given 用户执行新增、编辑、删除、批量删除、授权等关键操作，When 操作完成，Then 系统写入操作日志。
- Given 超级管理员进入操作日志页面，When 查询日志列表，Then 系统分页返回日志数据。
- Given 日志记录存在，When 页面展示，Then 包含模块名称、操作类型、操作人、请求地址、请求方法、请求参数摘要、结果和时间。
- Given 用户没有 `log:view` 权限，When 请求日志接口，Then 后端拒绝访问。

### R13: AI 日志审计

Description:

系统必须支持对最近 7 天操作日志进行 AI 审计。审计接口使用 SSE 流式返回。当前实现调用 DeepSeek，当 API Key 未配置、调用失败或无内容返回时，后端使用本地规则生成兜底审计结论。

Acceptance Criteria:

- Given 超级管理员进入工作台，When 系统加载 AI 日志审计，Then 前端调用 `/api/logs/audit-stream`。
- Given 最近 7 天存在操作日志，When DeepSeek 调用成功，Then 页面展示 AI 返回的审计内容。
- Given DeepSeek API Key 未配置或调用失败，When 审计接口执行，Then 后端返回本地规则生成的审计结论。
- Given 财务管理员或普通用户访问审计接口，When 用户不是超级管理员，Then 后端拒绝访问。
- Given 审计内容流式返回，When 前端读取 SSE，Then 页面逐步展示审计文本。

### R14: 银行卡管理（规划）

Description:

银行卡模块用于维护用户或财务主体的银行卡基础信息，并为收支记录提供资金账户绑定能力。当前已实现银行卡新增、编辑、解绑、设置默认银行卡、列表查询、用户绑定、初始余额、当前余额、收支记录关联和银行卡操作日志。系统会记录银行卡创建、修改、解绑、设置默认、收入和支出明细，日志只读，不提供编辑和删除入口。银行卡余额随收入和支出自动变化，支出不能导致余额为负数。

Acceptance Criteria:

- Given 用户进入银行卡管理页面，When 查询银行卡列表，Then 系统按权限范围返回银行卡名称、开户行、卡号后四位、账户类型、状态、备注和创建时间。
- Given 用户新增银行卡，When 银行名称、卡号、账户类型、持卡人等字段合法，Then 银行卡创建成功，完整卡号不应在列表中明文展示。
- Given 用户编辑银行卡，When 修改别名、开户行、状态或备注，Then 系统保存修改并记录操作日志。
- Given 银行卡已被收支记录引用，When 用户尝试删除该银行卡，Then 系统拒绝删除，建议改为停用。
- Given 用户新增或编辑收支记录，When 选择银行卡，Then 收支记录与银行卡建立关联。
- Given 普通用户访问银行卡数据，When 该银行卡不属于当前用户，Then 后端拒绝查看、编辑或删除。
- Given 银行卡被停用，When 用户新增收支记录，Then 该银行卡不应作为可选账户展示，但历史记录仍可正常查看。
- Given 系统统计银行卡收支，When 指定银行卡和日期区间，Then 返回该银行卡范围内的收入、支出和结余。
- Given 管理员创建银行卡，When 绑定用户 ID 对应系统已有启用用户，Then 银行卡与该用户绑定。
- Given 管理员创建银行卡，When 绑定用户 ID 不存在或用户不可用，Then 银行卡保存成功但不绑定用户。
- Given 用户填写初始余额，When 初始余额大于或等于 0，Then 银行卡创建后当前余额等于初始余额。
- Given 收支记录绑定银行卡，When 新增收入，Then 银行卡余额增加对应金额。
- Given 收支记录绑定银行卡，When 新增支出且余额充足，Then 银行卡余额减少对应金额。
- Given 收支记录绑定银行卡，When 支出后余额小于 0，Then 系统拒绝保存并提示余额不能为负数。
- Given 用户查看银行卡列表，When 数据存在，Then 系统展示每张卡的当前余额、总收入、总支出和收支笔数。
- Given 用户查看银行卡统计，When 数据存在，Then 系统展示余额变化和银行卡消费排行。

## 6. Constraints

- 技术约束

  前端使用 Vue 3、TypeScript、Vite、Element Plus、Pinia、Vue Router、Axios、ECharts。后端使用 Spring Boot 3、Spring Security、JWT、MyBatis-Plus、MySQL、Apache POI。数据库使用 MySQL 8.0。

- 业务约束

  用户绑定单个角色。角色通过菜单权限授权。收支记录必须绑定分类。收支类型必须与分类类型一致。记录金额必须大于 0。近 7 日图表按 `business_date` 统计。
  银行卡模块实现后，收支记录可选绑定银行卡；银行卡停用后不能用于新增记录，但不影响历史记录查询。

- 安全约束

  密码必须加密保存。受保护接口必须携带 JWT。前端隐藏无权限入口，但后端必须再次校验权限。普通用户不能越权操作他人数据。真实数据库密码和 API Key 不应提交到 GitHub。

- 性能约束

  当前项目面向实习演示和中小数据量场景，分页查询、筛选和统计在 1000 条以内数据量下应保持流畅。Excel 导出以同步导出为主，不设计异步任务队列。

- 可维护性约束

  Controller、Service、Mapper、Entity、DTO、VO 分层清晰。API 返回结构统一。前端 API 调用集中封装。当前 Service 层直接使用类实现，暂未拆分为接口加实现类。

## 7. Design

### Architecture

系统采用前后端分离架构。

前端负责：

- 页面渲染。
- 路由跳转。
- 登录状态保存。
- 动态菜单展示。
- 表单校验。
- 接口调用。
- 图表渲染。
- Excel 下载触发。

后端负责：

- 登录认证。
- JWT 生成和解析。
- 接口鉴权。
- 业务规则校验。
- 数据权限控制。
- MySQL 数据持久化。
- 统计计算。
- Excel 文件生成。
- 操作日志记录。
- AI 日志审计。

前端主要目录：

```text
frontend/src
  api/
  assets/
  components/
  layouts/
  router/
  store/
  types/
  utils/
  views/
```

后端主要目录：

```text
backend/src/main/java/com/intern/finance
  common/
  config/
  controller/
  dto/
  entity/
  mapper/
  security/
  service/
  vo/
```

### Data Model

核心数据表：

- `sys_user`：用户表，保存登录账号、加密密码、姓名、手机号、角色 ID、状态、逻辑删除标记。
- `sys_role`：角色表，保存角色名称、角色编码、备注、状态、逻辑删除标记。
- `sys_menu`：菜单权限表，保存菜单名称、类型、父级 ID、路由、组件路径、图标、排序、权限标识、显示状态、启用状态。
- `sys_role_menu`：角色菜单关系表，保存角色和菜单/按钮权限的绑定关系。
- `finance_category`：收支分类表，保存分类名称、分类类型、排序、状态、备注、逻辑删除标记。
- `finance_record`：收支记录表，保存收支类型、分类 ID、金额、业务日期、备注、创建人、逻辑删除标记。
- `sys_operation_log`：操作日志表，保存模块名称、操作类型、操作人、请求路径、请求方法、请求参数摘要、执行结果、操作时间。

规划扩展数据表：

- `finance_bank_card`：银行卡表，保存银行卡别名、开户行、卡号脱敏信息、卡号后四位、持卡人、账户类型、绑定用户、初始余额、当前余额、默认卡标记、状态、备注、创建人、逻辑删除标记。
- `finance_record.bank_card_id`：收支记录银行卡关联字段，计划用于记录某笔收入或支出归属的资金账户。

银行卡字段设计建议：

- `id`：主键。
- `card_name`：银行卡别名，例如“工资卡”“日常消费卡”。
- `bank_name`：开户银行名称。
- `card_no_masked`：脱敏卡号，例如 `**** **** **** 1234`。
- `card_no_last4`：银行卡号后四位，用于查询和辅助识别；当前实现不保存完整银行卡号明文。
- `holder_name`：持卡人姓名。
- `account_type`：账户类型，例如借记卡、信用卡、现金账户、支付宝、微信。
- `bind_user_id`：绑定用户 ID，用户不存在时可以为空。
- `bind_username`：绑定用户账号冗余字段。
- `bind_real_name`：绑定用户姓名冗余字段。
- `initial_balance`：初始余额，必须大于或等于 0。
- `balance`：当前余额，由收支记录自动维护，不能小于 0。
- `status`：状态，启用或停用。
- `remark`：备注。
- `creator_id`：创建人 ID，用于普通用户数据隔离。
- `deleted`：逻辑删除标记。

数据访问方式：

- 当前项目主要使用 MyBatis-Plus `BaseMapper`。
- 当前项目没有 XML Mapper SQL 文件。
- 查询条件主要通过 `LambdaQueryWrapper` 构造。
- 审查实际 SQL 时查看后端控制台输出。

### API

统一返回结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

认证接口：

- `POST /api/auth/login`
- `GET /api/auth/currentUser`
- `POST /api/auth/logout`

用户接口：

- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `PUT /api/users/{id}/status`
- `PUT /api/users/{id}/reset-password`

角色接口：

- `GET /api/roles`
- `POST /api/roles`
- `PUT /api/roles/{id}`
- `DELETE /api/roles/{id}`
- `GET /api/roles/{id}/menus`
- `PUT /api/roles/{id}/menus`

菜单接口：

- `GET /api/menus/tree`
- `POST /api/menus`
- `PUT /api/menus/{id}`
- `DELETE /api/menus/{id}`

分类接口：

- `GET /api/finance/categories`
- `GET /api/finance/categories/options`
- `POST /api/finance/categories`
- `PUT /api/finance/categories/{id}`
- `DELETE /api/finance/categories/{id}`

收支记录接口：

- `GET /api/finance/records`
- `GET /api/finance/records/{id}`
- `POST /api/finance/records`
- `PUT /api/finance/records/{id}`
- `DELETE /api/finance/records/{id}`
- `POST /api/finance/records/batch-delete`
- `GET /api/finance/records/statistics`

工作台与导出接口：

- `GET /api/finance/dashboard`
- `GET /api/finance/export/records`

日志接口：

- `GET /api/logs`
- `GET /api/logs/audit-stream`

规划银行卡接口：

- `GET /api/finance/bank-cards`：分页查询银行卡列表。
- `GET /api/finance/bank-cards/options`：查询可用于收支记录表单的银行卡选项。
- `GET /api/finance/bank-cards/{id}`：查询银行卡详情。
- `POST /api/finance/bank-cards`：新增银行卡。
- `PUT /api/finance/bank-cards/{id}`：编辑银行卡。
- `PUT /api/finance/bank-cards/{id}/status`：启用或停用银行卡。
- `DELETE /api/finance/bank-cards/{id}`：删除未被引用的银行卡。
- `GET /api/finance/bank-cards/{id}/statistics`：查询指定银行卡收支统计。
- `GET /api/finance/bank-cards/{id}/balance-trend`：查询指定银行卡最近 7 日余额变化。
- `GET /api/finance/bank-cards/expense-rank`：查询银行卡消费排行。

### State Flow

登录流程：

1. 用户打开登录页。
2. 用户输入账号密码。
3. 前端调用 `POST /api/auth/login`。
4. 后端校验用户状态和密码。
5. 后端生成 JWT，并返回用户、角色、菜单信息。
6. 前端保存 token 和用户信息到 localStorage。
7. 前端跳转工作台。
8. 后续请求通过 Axios 自动携带 token。

权限流程：

1. 管理员维护菜单和按钮权限。
2. 管理员创建角色。
3. 管理员给角色分配菜单权限。
4. 管理员创建用户并绑定角色。
5. 用户登录后获得角色菜单。
6. 前端按菜单渲染页面入口。
7. 后端按权限标识进行接口校验。

收支记录流程：

1. 用户进入收支记录页面。
2. 前端加载分类选项。
3. 用户新增或编辑收支记录。
4. 后端校验金额、类型、分类、权限。
5. 后端保存记录并写操作日志。
6. 前端刷新列表和统计。

AI 日志审计流程：

1. 超级管理员进入工作台。
2. 前端请求 `/api/logs/audit-stream`。
3. 后端读取最近 7 天操作日志。
4. 后端构造审计提示词和统计摘要。
5. 后端调用 DeepSeek 流式接口。
6. 前端读取 SSE 并展示审计文本。
7. 如果 AI 调用失败，后端返回本地规则审计结论。

银行卡管理流程（规划）：

1. 用户进入银行卡管理页面。
2. 前端请求银行卡分页列表。
3. 用户新增或编辑银行卡信息。
4. 后端校验卡号格式、账户归属、权限范围和重复数据。
5. 后端保存银行卡脱敏卡号、后四位、绑定用户、初始余额和当前余额，列表仅返回脱敏卡号。
6. 用户新增收支记录时，前端加载启用状态的银行卡选项。
7. 后端保存收支记录与银行卡的关联关系。
8. 收入记录增加银行卡余额，支出记录扣减银行卡余额。
9. 如果扣减后余额小于 0，后端拒绝保存。
10. 工作台、银行卡页面或记录页面可按银行卡维度筛选、统计和展示数据。

### Error Handling

- 参数校验失败：返回统一错误结构，提示参数错误。
- 登录失败：返回业务错误，提示账号或密码错误。
- 用户禁用：拒绝登录。
- 未登录或 token 无效：返回未认证错误，前端清空登录状态并跳转登录页。
- 无权限访问：后端拒绝接口请求。
- 数据不存在：返回业务错误提示。
- 数据冲突：如用户名、角色编码、分类名称重复，返回业务错误。
- 删除受限：如分类被记录引用、角色被用户绑定、菜单存在子节点，拒绝删除。
- 银行卡删除受限：银行卡已被收支记录引用时拒绝删除，只允许停用。
- 银行卡敏感信息保护：列表和详情默认返回脱敏卡号，不返回完整卡号明文。
- 银行卡余额保护：支出导致余额小于 0 时拒绝保存。
- 用户绑定容错：创建或编辑银行卡时，如果绑定用户 ID 不存在或不可用，则保存银行卡但不绑定用户。
- DeepSeek 调用失败：返回本地规则生成的审计结论。
- 数据库连接失败：后端日志会出现 JDBC 连接异常，需要检查 MySQL 服务、账号、密码和环境变量。

## 8. Tasks

- [x] Task 1：初始化前后端项目结构

  已建立 `frontend` 和 `backend` 项目，完成 Vue 3、Spring Boot 3、MySQL、统一返回结构等基础配置。

- [x] Task 2：实现数据库表结构

  已提供 `schema.sql`，包含用户、角色、菜单、角色菜单关系、分类、收支记录、操作日志等表。

- [x] Task 3：实现登录认证模块

  已实现登录、当前用户、退出登录、JWT 生成解析、请求过滤器和前端 token 保存。

- [x] Task 4：实现用户管理模块

  已实现用户分页、新增、编辑、状态切换、重置密码和详情接口。

- [x] Task 5：实现角色管理模块

  已实现角色列表、新增、编辑、删除、角色菜单查询和授权保存。

- [x] Task 6：实现菜单权限模块

  已实现菜单树、新增、编辑、删除和基于角色的动态菜单。

- [x] Task 7：实现收支分类模块

  已实现分类列表、分类选项、新增、编辑、删除。

- [x] Task 8：实现收支记录模块

  已实现记录分页、新增、编辑、删除、详情、批量删除和数据权限控制。

- [x] Task 9：实现筛选与金额统计

  已实现收支类型、分类、关键字、日期区间筛选，以及收入、支出、结余统计。

- [x] Task 10：实现工作台图表

  已实现概览卡片、月度趋势、支出分类占比、近 7 日收支柱状图。

- [x] Task 11：实现 Excel 导出

  已实现收支记录 Excel 导出。

- [x] Task 12：实现操作日志和 AI 审计

  已实现操作日志记录、分页查询、DeepSeek AI 审计和本地兜底审计。

- [x] Task 13：实现银行卡管理模块

  已实现银行卡表、银行卡操作日志表、后端接口、权限标识、前端银行卡列表页面、银行卡操作日志页面、收支记录银行卡关联、用户绑定、初始余额、当前余额、余额变化、消费排行和收入/支出日志写入。银行卡号在列表、详情和日志中均以脱敏形式展示；银行卡操作日志只读，不支持编辑和删除。

- [x] Task 14：权限管理模块开发与优化
  完成用户管理、角色管理、菜单管理三个子模块的完整 CRUD 功能开发，实现 RBAC 权限模型落地。
  修复“取消某个子菜单权限后，父菜单及所有兄弟菜单连带消失”的权限过滤逻辑缺陷，优化前端菜单树递归渲染算法，确保父菜单可见性判断准确（至少一个子菜单可见时才显示父菜单）。

- [x] Task 15：财务记账模块开发与联调
  完成收支分类与收支记录的增删改查、多条件筛选（类型、分类、日期范围、关键词）及分页功能。
  开发月度趋势、每日趋势、分类占比三项统计接口，前端集成 ECharts 实现看板图表展示（支持折线/柱状切换）。
  修复分类占比图首次加载显示“暂无数据”的问题，通过设置默认类型参数并优化数据加载时序，确保首次进入即展示正确图表。

- [x] Task 16：操作日志模块设计与实现
  基于 FastAPI HTTP 中间件实现操作日志自动记录功能，覆盖所有 CUD 操作（增/删/改），支持分页查询与详情查看。
  完成操作日志与权限模块的联调验证，确认日志记录完整准确（含操作人、操作类型、目标表、目标ID、描述、IP、时间）。

- [x] Task 17：功能增强与工具集成
  前端实现 Excel 导出功能（ExcelJS 方案），支持按当前筛选条件导出数据，无需后端参与，减轻服务端压力。
  实现收支记录批量删除功能（单次最多 500 条），采用一次查询 + 一次更新策略，减少数据库往返次数。
  集成 Redis 实现 Token 黑名单与登录失败锁定（5 次失败锁定 15 分钟），并支持 Redis 不可用时自动降级运行。

- [x] Task 18：关键缺陷修复与稳定性提升
  修复“收支记录二次进入导致页面卡死”问题，通过在组件卸载时取消未完成请求并添加 isMounted 标志位，解决异步回调更新已毁灭 DOM 的根因。
  修复后端启动时 CORS_ORIGINS 属性缺失报错，在 config.py 中补全配置项定义，确保服务正常启动。
  修复 SQL 日志开关无效问题，在 main.py 中补充 load_dotenv() 调用，确保环境变量被正确读取。

- [x] Task 19：后端分层架构设计理解与实践
  \u6DF1\u5165\u5B66\u4E60\u4E86\u4E09\u5C42\u67B6\u6784\uFF08\u8868\u73B0\u5C42/\u4E1A\u52A1\u903B\u8F91\u5C42/\u6570\u636E\u8BBF\u95EE\u5C42\uFF09\u5728 FastAPI \u9879\u76EE\u4E2D\u7684\u843D\u5730\u65B9\u5F0F\uFF0C\u660E\u786E\u4E86\u5404\u5C42\u804C\u8D23\u8FB9\u754C\u3002
  \u638C\u63E1\u4E86\u4F9D\u8D56\u6CE8\u5165\uFF08Depends\uFF09\u5728\u8BA4\u8BC1\u3001\u6743\u9650\u6821\u9A8C\u3001\u6570\u636E\u5E93\u4F1A\u8BDD\u7BA1\u7406\u4E2D\u7684\u5B9E\u9645\u5E94\u7528\uFF0C\u7406\u89E3\u4E86\u5176\u89E3\u8026\u548C\u53EF\u6D4B\u8BD5\u6027\u4F18\u52BF\u3002
  \u6DF1\u5165\u638C\u63E1\u4E86 FastAPI \u9879\u76EE\u7684\u4E09\u5C42\u67B6\u6784\uFF08\u8868\u73B0\u5C42/\u4E1A\u52A1\u903B\u8F91\u5C42/\u6570\u636E\u8BBF\u95EE\u5C42\uFF09\u53CA\u5176\u5728\u9879\u76EE\u4E2D\u7684\u5B9E\u9645\u843D\u5730\u65B9\u5F0F\uFF0C\u80FD\u6E05\u6670\u5212\u5206\u5404\u5C42\u804C\u8D23\u8FB9\u754C\uFF0C\u72EC\u7ACB\u5B8C\u6210\u65B0\u6A21\u5757\u7684\u76EE\u5F55\u8BBE\u8BA1

## 9. Verification

- Unit tests

  验证 JWT 生成解析、密码加密校验、权限判断、金额统计、分类类型校验、AI 审计兜底逻辑。

- Integration tests

  验证登录后携带 token 访问受保护接口；验证用户、角色、菜单权限闭环；验证分类和收支记录关联；验证筛选条件与统计结果一致。
  银行卡模块实现后，需要验证银行卡 CRUD、停用状态、收支记录关联、删除引用保护和普通用户数据隔离。需要验证银行卡绑定用户、初始余额、收入增加余额、支出扣减余额、余额不能为负、编辑和删除收支记录时余额回滚。

- E2E tests

  验证管理员登录、创建角色、分配菜单、创建用户、用户登录查看动态菜单的完整流程。验证用户新增记录、筛选记录、查看统计、导出 Excel 的完整流程。

- Manual checks

  手动检查登录页、主布局、菜单、列表、弹窗、删除确认、空数据提示、图表显示、Excel 文件打开、日志审计结果展示。
  银行卡模块实现后，需要手动检查银行卡列表脱敏显示、表单校验、状态切换、收支记录表单银行卡选项和银行卡维度统计。需要手动检查银行卡当前余额、总收入、总支出、收支笔数、余额变化和消费排行展示。

当前已执行过的验证方式：

- 后端执行 `mvn test`。
- 前端执行 `npm run build`。
- 使用接口手动验证登录、工作台、仪表盘数据。

## 10. Open Questions

- 是否需要将 Service 层调整为 `Service 接口 + impl 实现类` 的企业项目结构？
- 是否需要修复 `schema.sql` 中历史乱码种子数据？
- 是否需要引入 Swagger/OpenAPI 自动生成接口文档？
- 是否需要增加 `.env.example`，统一说明 `DB_PASSWORD` 和 `DEEPSEEK_API_KEY` 配置方式？
- 是否需要补充更完整的单元测试和接口集成测试？
- 是否需要给 ECharts 空数据状态增加更明显的空提示？
- 是否需要将 Excel 导出改为异步任务，还是保持当前同步导出即可？
- 是否需要继续完善 GitHub 推送和远程仓库可视化展示？
- 银行卡模块是否只做本地手工录入，还是需要支持导入银行流水文件？
- 银行卡卡号是否需要完整加密保存，还是只保存脱敏卡号和后四位？
- 收支记录绑定银行卡是否设为必填，还是保持可选以兼容已有历史数据？
- 工作台是否需要新增“银行卡余额分布”“银行卡收支排行”等图表？
