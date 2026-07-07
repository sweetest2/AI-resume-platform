<template>
  <div class="resume-page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><Document /></el-icon>
            <span>简历管理</span>
          </div>
          <el-button type="primary" @click="showUpload = true">
            <el-icon><Upload /></el-icon> 上传简历
          </el-button>
        </div>
      </template>

      <el-table :data="resumeList" v-loading="loading" stripe class="table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="文件名" min-width="200">
          <template #default="{ row }">
            <div class="file-name">
              <el-icon class="file-icon"><Document /></el-icon>
              {{ row.title }}
              <el-tag v-if="row.version" size="small" type="info" style="margin-left: 6px">
                v{{ row.version }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="340" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewResume(row)">查看</el-button>
            <el-button size="small" type="warning" @click="showVersionDialog(row)">
              <el-icon><Clock /></el-icon> 版本
            </el-button>
            <el-button size="small" type="success" @click="handleOptimize(row)">
              <el-icon><MagicStick /></el-icon> AI优化
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Upload Dialog -->
    <el-dialog v-model="showUpload" title="上传简历" width="500" destroy-on-close>
      <el-upload
        drag
        :auto-upload="false"
        :file-list="fileList"
        :on-change="onFileChange"
        accept=".pdf,.doc,.docx,.txt"
      >
        <el-icon style="font-size: 48px; color: #409eff; margin-bottom: 8px"><UploadFilled /></el-icon>
        <div style="font-size: 15px">拖拽文件到此处，或<em>点击上传</em></div>
        <template #tip>
          <div style="color: #909399; font-size: 12px; margin-top: 8px">支持 PDF / Word / TXT，最大 10MB</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="showUpload = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="doUpload">确认上传</el-button>
      </template>
    </el-dialog>

    <!-- View Resume Dialog -->
    <el-dialog v-model="showDetail" title="简历详情" width="700" destroy-on-close>
      <div class="detail-content">
        <MdRender :content="detailContent" />
      </div>
    </el-dialog>

    <!-- AI Optimize Dialog -->
    <el-dialog v-model="showOptimize" title="AI 简历优化" width="600" destroy-on-close>
      <div class="optimize-form">
        <div class="optimize-info">
          <el-icon><Document /></el-icon>
          <span>正在优化简历：<strong>{{ optimizeTarget?.title }}</strong></span>
        </div>
        <el-form label-position="top">
          <el-form-item label="岗位 JD（可选，填写后优化更有针对性）">
            <el-input
              v-model="jdContent"
              type="textarea"
              :rows="6"
              placeholder="粘贴目标岗位的 JD 内容，AI 会根据岗位要求来优化您的简历..."
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showOptimize = false">取消</el-button>
        <el-button type="primary" :loading="optimizing" @click="doOptimize">
          <el-icon><MagicStick /></el-icon> 开始优化
        </el-button>
      </template>
    </el-dialog>

    <!-- AI Optimize Result Dialog -->
    <el-dialog v-model="showOptResult" title="AI 优化结果" width="800" destroy-on-close>
      <div class="optimize-result">
        <div class="opt-banner">
          <el-icon><MagicStick /></el-icon>
          <span>AI 已为您生成优化建议</span>
          <el-button size="small" @click="copyText(optResult)">
            <el-icon><CopyDocument /></el-icon> 复制全部
          </el-button>
        </div>
        <div class="opt-body">
          <MdRender :content="optResult" />
        </div>
      </div>
    </el-dialog>

    <!-- Version History Dialog -->
    <el-dialog v-model="showVersions" title="版本历史" width="750" destroy-on-close>
      <div class="version-header">
        <el-icon><Document /></el-icon>
        <span>{{ versionTarget?.title }}</span>
        <el-tag size="small">当前 v{{ versionTarget?.version }}</el-tag>
      </div>
      <el-table :data="versionList" v-loading="versionLoading" stripe size="small" style="margin-top: 12px">
        <el-table-column prop="version" label="版本" width="80" align="center">
          <template #default="{ row }">
            <span>v{{ row.version }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="changeLog" label="变更说明" min-width="200">
          <template #default="{ row }">
            <span>{{ row.changeLog || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewVersion(row)">查看</el-button>
            <el-button size="small" type="warning" @click="doRollback(row)">回滚</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- Version Content Dialog -->
    <el-dialog v-model="showVersionDetail" title="版本内容详情" width="700" destroy-on-close>
      <div class="version-detail-header">
        <el-tag>v{{ versionDetail?.version }}</el-tag>
        <span>{{ versionDetail?.changeLog }}</span>
        <span class="version-time">{{ versionDetail?.createTime }}</span>
      </div>
      <div class="detail-content" style="margin-top: 12px">
        <MdRender :content="versionDetail?.content || '（无内容）'" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UploadFilled, Document, MagicStick, Upload, CopyDocument, Clock
} from '@element-plus/icons-vue'
import {
  getMyResumes, getResume, deleteResume, uploadResumeFile,
  optimizeById, getResumeVersions, getResumeVersion, rollbackVersion
} from '../api/resume'
import MdRender from '../components/MdRender.vue'

// ==================== 列表 & 上传 ====================
const loading = ref(false)
const resumeList = ref([])
const showUpload = ref(false)
const uploading = ref(false)
const fileList = ref([])
const uploadFile = ref(null)

const loadList = async () => {
  loading.value = true
  try {
    const res = await getMyResumes()
    resumeList.value = res.data || []
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadList)

const onFileChange = (file) => {
  uploadFile.value = file.raw
}

const doUpload = async () => {
  if (!uploadFile.value) {
    ElMessage.warning('请选择文件')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', uploadFile.value)
    await uploadResumeFile(fd)
    ElMessage.success('上传成功')
    showUpload.value = false
    fileList.value = []
    uploadFile.value = null
    loadList()
  } catch (e) {} finally {
    uploading.value = false
  }
}

// ==================== 查看详情 ====================
const showDetail = ref(false)
const detailContent = ref('')

const viewResume = async (row) => {
  try {
    const res = await getResume(row.id)
    detailContent.value = res.data.content || JSON.stringify(res.data, null, 2)
    showDetail.value = true
  } catch (e) {}
}

// ==================== AI 优化 ====================
const showOptimize = ref(false)
const optimizing = ref(false)
const optimizeTarget = ref(null)
const jdContent = ref('')

const showOptResult = ref(false)
const optResult = ref('')

const handleOptimize = (row) => {
  optimizeTarget.value = row
  jdContent.value = ''
  showOptimize.value = true
}

const doOptimize = async () => {
  optimizing.value = true
  try {
    const res = await optimizeById(optimizeTarget.value.id, jdContent.value)
    optResult.value = res.data || ''
    showOptimize.value = false
    showOptResult.value = true
    loadList() // 刷新列表（版本号可能更新）
  } catch (e) {
    ElMessage.error('AI 优化失败，请重试')
  } finally {
    optimizing.value = false
  }
}

// ==================== 删除 ====================
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该简历？', '提示', { type: 'warning' })
  try {
    await deleteResume(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {}
}

// ==================== 版本管理 ====================
const showVersions = ref(false)
const versionLoading = ref(false)
const versionTarget = ref(null)
const versionList = ref([])

const showVersionDetail = ref(false)
const versionDetail = ref(null)

const showVersionDialog = async (row) => {
  versionTarget.value = row
  versionList.value = []
  showVersions.value = true
  versionLoading.value = true
  try {
    const res = await getResumeVersions(row.id)
    versionList.value = res.data || []
  } catch (e) {
    ElMessage.error('获取版本列表失败')
  } finally {
    versionLoading.value = false
  }
}

const viewVersion = async (row) => {
  try {
    const res = await getResumeVersion(versionTarget.value.id, row.id)
    versionDetail.value = res.data
    showVersionDetail.value = true
  } catch (e) {
    ElMessage.error('获取版本详情失败')
  }
}

const doRollback = async (row) => {
  await ElMessageBox.confirm(
    `确定回滚到版本 v${row.version}？当前内容将自动保存为新版本。`,
    '确认回滚',
    { type: 'warning' }
  )
  try {
    await rollbackVersion(versionTarget.value.id, row.id)
    ElMessage.success('回滚成功')
    showVersions.value = false
    loadList()
  } catch (e) {
    ElMessage.error('回滚失败，请重试')
  }
}

// ==================== 工具 ====================
const copyText = (text) => {
  navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制'))
}
</script>

<style scoped>
.resume-page { max-width: 1100px; margin: 0 auto; }
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
}
.header-icon { color: #409eff; font-size: 20px; }
.file-name {
  display: flex;
  align-items: center;
  gap: 6px;
}
.file-icon { color: #409eff; }

.detail-content {
  max-height: 600px;
  overflow-y: auto;
  padding: 4px;
}

/* AI Optimize Form */
.optimize-form .optimize-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #f0f9ff;
  border-radius: 6px;
  margin-bottom: 16px;
  color: #409eff;
}

/* AI Optimize Result */
.optimize-result {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}
.opt-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-weight: 500;
}
.opt-banner .el-icon { font-size: 18px; }
.opt-banner .el-button {
  margin-left: auto;
  background: rgba(255,255,255,0.2);
  border: 1px solid rgba(255,255,255,0.4);
  color: #fff;
}
.opt-body {
  padding: 20px;
  max-height: 500px;
  overflow-y: auto;
}

/* Version History */
.version-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #f5f7fa;
  border-radius: 6px;
  font-weight: 500;
}

/* Version Detail */
.version-detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}
.version-time {
  margin-left: auto;
  color: #909399;
  font-size: 13px;
}
</style>
