# 岗位管理模块完善计划

## 发现的问题

### 1. 前后端字段名不匹配 ❌
- **前端发送**: `{ title, company, description }`
- **后端期望**: `{ jobTitle, companyName, content }`
- **前端表格显示**: `row.title`, `row.company`, `row.description`
- **后端返回实体**: `jobTitle`, `companyName`, `content`

这导致创建 JD 时会失败，列表也无法正确显示数据。

### 2. 缺少 AI 智能解析功能
JD 通常是大段文本，可以调用 AI 自动提取：
- 技能要求
- 经验年限
- 学历要求
- 薪资范围
- 关键职责

## 完善方案

### 第一阶段：修复前后端字段映射

#### 方案：修改前端匹配后端（推荐）
后端实体 `JobDescription` 的字段名是合理的（`jobTitle`, `companyName`, `content`），修改前端保持一致。

**修改文件：**
1. `frontend/src/views/Jd.vue`
   - 表单字段: `title` → `jobTitle`, `company` → `companyName`, `description` → `content`
   - 表格列: `row.title` → `row.jobTitle`, `row.company` → `row.companyName`, `row.description` → `row.content`
   - 详情弹窗: 同步修改字段绑定

2. `frontend/src/api/jd.js`
   - 无需修改（已经透传 data 对象）

### 第二阶段：添加 AI 智能解析功能

#### 2.1 后端新增 AI 解析接口

**文件：** `JdController.java`
- 新增 `POST /api/jd/{id}/parse` - 对已创建的 JD 进行 AI 解析
- 新增 `POST /api/jd/parse-text` - 直接传入文本进行 AI 解析（不保存）

**文件：** `JdService.java` + `JdServiceImpl.java`
- 新增 `parseJd(Long jdId)` - 解析指定 JD
- 新增 `parseJdText(String content)` - 解析 JD 文本

**解析逻辑：**
使用 `AiClientService` + `PromptFactory` 调用 AI 模型，提取：
```json
{
  "skills": ["Java", "Spring Boot", "MySQL"],
  "experience": "3年以上",
  "education": "本科及以上",
  "salary": "15k-25k",
  "responsibilities": ["负责后端开发", "..."],
  "requirements": ["熟悉微服务架构", "..."]
}
```

解析结果存入 `parsedData` 字段（JSON），`keywords` 字段存入逗号分隔的技能关键词。

#### 2.2 前端添加 AI 解析 UI

**文件：** `frontend/src/views/Jd.vue`
- 添加"AI解析"按钮到操作列
- 新增解析结果弹窗，展示结构化信息：
  - 技能标签（Tag 形式）
  - 经验要求
  - 学历要求
  - 薪资范围
  - 职责列表
  - 要求列表

**文件：** `frontend/src/api/jd.js`
- 新增 `parseJd(id)` - 调用解析接口
- 新增 `parseJdText(content)` - 直接解析文本

### 第三阶段：添加编辑功能（可选）

**后端：**
- `JdController` 新增 `PUT /api/jd/{id}` - 更新 JD
- `JdService` 新增 `updateJd(Long jdId, String jobTitle, String companyName, String content)`

**前端：**
- 表格操作列添加"编辑"按钮
- 复用添加弹窗，预填充数据
- `api/jd.js` 新增 `updateJd(id, data)`

## 涉及修改的文件

| 文件 | 操作 | 说明 |
|------|------|------|
| `frontend/src/views/Jd.vue` | 修改 | 修复字段映射 + AI解析UI |
| `frontend/src/api/jd.js` | 修改 | 新增解析接口调用 |
| `JdController.java` | 修改 | 新增AI解析接口 |
| `JdService.java` | 修改 | 新增解析方法签名 |
| `JdServiceImpl.java` | 修改 | 实现AI解析逻辑 |
| `PromptFactory.java` | 修改 | 新增JD解析Prompt模板 |

## 执行顺序
1. 修复前端字段映射（立即修复 bug）
2. 后端实现 AI 解析功能
3. 前端添加 AI 解析 UI
4. （可选）添加编辑功能
