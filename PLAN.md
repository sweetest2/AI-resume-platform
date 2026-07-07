# 简历管理模块完善计划

## 概述
修复文件上传（PDF/DOCX解析）、添加本地文件存储、修复前后端接口不匹配、实现简历版本管理功能。

---

## 第一阶段：后端 — 添加依赖 & 文件解析/存储

### 1.1 pom.xml 添加依赖
- **Apache PDFBox 3.0.x** — PDF 文本提取
- **Apache POI 5.2.x** (`poi` + `poi-ooxml`) — DOC/DOCX 文本提取

### 1.2 新建 `FileStorageService` 文件存储服务
**路径**: `service/FileStorageService.java` + `service/impl/FileStorageServiceImpl.java`
- 存储上传文件到本地磁盘 `{project-root}/uploads/{userId}/{timestamp}_{originalFileName}`
- 返回相对路径 `fileUrl`（如 `/uploads/123/xxx_resume.pdf`）
- 配置项 `file.upload-dir` 添加到 `application.yml`

### 1.3 新建 `ResumeParserService` 简历解析服务
**路径**: `service/ResumeParserService.java` + `service/impl/ResumeParserServiceImpl.java`
- 根据文件后缀自动选择解析器：
  - `.pdf` → PDFBox `PDFTextStripper`
  - `.docx` → POI `XWPFDocument`
  - `.doc` → POI `HWPFDocument`
  - `.txt` → 直接读取 UTF-8 文本
- 返回解析后的纯文本内容

### 1.4 修改 `ResumeController.uploadFile`
- 调用 `FileStorageService` 保存文件到磁盘，获取 `fileUrl`
- 调用 `ResumeParserService` 解析文件文本内容
- 将 `fileUrl` + 解析后的文本 `content` 一起存入数据库

### 1.5 修改 `ResumeService` 接口 & 实现
- `uploadResume` 增加 `fileUrl` 参数
- `uploadResume` 方法同时保存初始版本到 `resume_version` 表（version=1, changeLog="初始上传"）

---

## 第二阶段：后端 — 版本管理

### 2.1 新建 `ResumeVersionService`
**路径**: `service/ResumeVersionService.java` + `service/impl/ResumeVersionServiceImpl.java`

方法：
- `saveVersion(Long resumeId, String content, String structuredData, String changeLog)` — 保存新版本，自动递增版本号
- `getVersions(Long resumeId)` — 获取某简历的所有版本列表（按版本号降序）
- `getVersion(Long versionId)` — 获取指定版本详情
- `rollback(Long resumeId, Long versionId)` — 回滚到指定版本：将简历表的 content/structuredData 更新为目标版本的值，同时版本号 +1 并记录 changeLog

### 2.2 修改 `ResumeServiceImpl` 的 AI 优化方法
- `optimizeById` / `optimizeResume` 方法中：
  - AI 优化**前**先调用 `resumeVersionService.saveVersion()` 保存当前版本
  - changeLog 记录 "AI优化前自动保存"
- 优化完成后更新 resume 表的 content 和 version

### 2.3 修改 `ResumeController` 添加版本管理接口
- `GET /api/resume/{id}/versions` — 获取简历版本列表
- `GET /api/resume/{id}/versions/{versionId}` — 获取指定版本详情
- `POST /api/resume/{id}/versions/{versionId}/rollback` — 回滚到指定版本

---

## 第三阶段：前端修复 & 版本管理 UI

### 3.1 修复 `Resume.vue` 现有问题
- 表格列 `fileName` → `title`（对应后端实体字段）
- `handleOptimize` 方法：改为调用 `POST /api/resume/{id}/optimize` 接口，传入 `jdContent`（弹出输入框让用户输入 JD 内容，可选）
- 修复 `aiOptimize` API 调用参数

### 3.2 修改 `api/resume.js`
- 新增 API 方法：
  - `getResumeVersions(id)` — `GET /resume/{id}/versions`
  - `getResumeVersion(id, versionId)` — `GET /resume/{id}/versions/{versionId}`
  - `rollbackVersion(id, versionId)` — `POST /resume/{id}/versions/{versionId}/rollback`
- 修改 `aiOptimize` 或新增 `optimizeById(id, jdContent)` — `POST /resume/{id}/optimize`

### 3.3 `Resume.vue` 添加版本管理 UI
- 表格操作列增加"版本历史"按钮
- 新增版本历史 Dialog：
  - 展示版本列表（版本号、变更说明、创建时间）
  - 点击版本可查看该版本内容
  - "回滚"按钮回滚到指定版本
- AI 优化 Dialog 增加可选的 JD 输入框

### 3.4 `application.yml` 添加配置
```yaml
file:
  upload-dir: ./uploads
```

---

## 第四阶段：静态资源映射

### 4.1 `WebMvcConfig` 添加静态资源映射
- 映射 `/uploads/**` → 本地文件存储目录，方便前端访问已上传文件

---

## 涉及修改的文件清单

| 文件 | 操作 | 说明 |
|------|------|------|
| `pom.xml` | 修改 | 添加 PDFBox + POI 依赖 |
| `application.yml` | 修改 | 添加 `file.upload-dir` 配置 |
| `service/FileStorageService.java` | 新建 | 文件存储接口 |
| `service/impl/FileStorageServiceImpl.java` | 新建 | 文件存储实现 |
| `service/ResumeParserService.java` | 新建 | 文件解析接口 |
| `service/impl/ResumeParserServiceImpl.java` | 新建 | PDF/DOCX/TXT 解析实现 |
| `service/ResumeVersionService.java` | 新建 | 版本管理接口 |
| `service/impl/ResumeVersionServiceImpl.java` | 新建 | 版本管理实现 |
| `service/ResumeService.java` | 修改 | uploadResume 增加 fileUrl 参数 |
| `service/impl/ResumeServiceImpl.java` | 修改 | 集成文件存储+解析+版本管理 |
| `controller/ResumeController.java` | 修改 | 修改上传逻辑+添加版本管理接口 |
| `config/WebMvcConfig.java` | 修改 | 添加静态资源映射 |
| `frontend/src/views/Resume.vue` | 修改 | 修复字段+优化交互+版本管理UI |
| `frontend/src/api/resume.js` | 修改 | 添加版本管理API方法 |

## 执行顺序
1. 后端依赖 → 文件存储 → 文件解析 → 修改上传流程
2. 版本管理后端
3. 前端修复 + 版本管理 UI
4. 静态资源映射 + 联调测试
