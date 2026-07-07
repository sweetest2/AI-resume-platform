<template>
  <div class="report-page">
    <!-- Report List -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><DataAnalysis /></el-icon>
            <span>分析报告</span>
          </div>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon> 生成报告
          </el-button>
        </div>
      </template>

      <el-table :data="reportList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="matchScore" label="匹配度" width="120">
          <template #default="{ row }">
            <span v-if="row.matchScore !== null" class="match-score">
              <span class="score-value">{{ row.matchScore }}</span>
              <span class="score-unit">分</span>
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              :disabled="row.status !== 'completed'"
              @click="viewReport(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create Report Dialog -->
    <el-dialog v-model="showCreateDialog" title="生成分析报告" width="500">
      <el-form label-width="100px">
        <el-form-item label="选择简历">
          <el-select v-model="createForm.resumeId" placeholder="请选择简历" style="width: 100%">
            <el-option v-for="r in resumeList" :key="r.id" :label="r.title" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择岗位">
          <el-select v-model="createForm.jdId" placeholder="请选择岗位" style="width: 100%">
            <el-option
              v-for="j in jdList"
              :key="j.id"
              :label="j.jobTitle + ' - ' + (j.companyName || '')"
              :value="j.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="generateReport">
          开始分析
        </el-button>
      </template>
    </el-dialog>

    <!-- Report Detail Dialog -->
    <el-dialog v-model="showDetailDialog" title="分析报告详情" width="900" destroy-on-close>
      <div v-if="currentReport" class="report-detail">
        <!-- Summary -->
        <div class="report-summary">
          <el-descriptions :column="3" border size="small">
            <el-descriptions-item label="匹配度">
              <span class="score-large">{{ currentReport.matchScore ?? '-' }}</span>
              <span v-if="currentReport.matchScore !== null" class="score-unit">分</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="statusTag(currentReport.status)" size="small">
                {{ statusLabel(currentReport.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="生成时间">
              {{ currentReport.createTime }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider />

        <!-- JD Analysis -->
        <div v-if="currentReport.jdAnalysis" class="report-section">
          <h3 class="section-title">
            <el-icon><Briefcase /></el-icon>
            岗位分析
          </h3>
          <MdRender :content="currentReport.jdAnalysis" />
        </div>

        <!-- Optimization Suggestions -->
        <div v-if="currentReport.optimizationSuggestions" class="report-section">
          <h3 class="section-title">
            <el-icon><MagicStick /></el-icon>
            优化建议
          </h3>
          <MdRender :content="currentReport.optimizationSuggestions" />
        </div>

        <!-- Interview Summary -->
        <div v-if="currentReport.interviewSummary" class="report-section">
          <h3 class="section-title">
            <el-icon><ChatDotRound /></el-icon>
            面试总结
          </h3>
          <MdRender :content="currentReport.interviewSummary" />
        </div>

        <!-- Full Report Content -->
        <div v-if="currentReport.reportContent" class="report-section">
          <h3 class="section-title">
            <el-icon><Document /></el-icon>
            完整报告
          </h3>
          <MdRender :content="currentReport.reportContent" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  Plus,
  Briefcase,
  MagicStick,
  ChatDotRound,
  Document
} from '@element-plus/icons-vue'
import { generateReport as apiGenerateReport, getReport, getMyReports } from '../api/report'
import { getMyResumes } from '../api/resume'
import { getMyJds } from '../api/jd'
import MdRender from '../components/MdRender.vue'

const loading = ref(false)
const generating = ref(false)
const reportList = ref([])
const resumeList = ref([])
const jdList = ref([])

const showCreateDialog = ref(false)
const showDetailDialog = ref(false)

const createForm = reactive({ resumeId: null, jdId: null })
const currentReport = ref(null)

const statusTag = (s) =>
  ({ completed: 'success', generating: 'warning', failed: 'danger' }[s] || 'info')

const statusLabel = (s) =>
  ({ completed: '已完成', generating: '生成中', failed: '失败' }[s] || s)

const loadReports = async () => {
  loading.value = true
  try {
    const res = await getMyReports()
    reportList.value = res.data || []
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

const loadResumesAndJds = async () => {
  try {
    const [r, j] = await Promise.all([getMyResumes(), getMyJds()])
    resumeList.value = r.data || []
    jdList.value = j.data || []
  } catch (e) {
    // ignore
  }
}

onMounted(() => {
  loadReports()
  loadResumesAndJds()
})

const generateReport = async () => {
  if (!createForm.resumeId || !createForm.jdId) {
    ElMessage.warning('请选择简历和岗位')
    return
  }
  generating.value = true
  try {
    const res = await apiGenerateReport(createForm.resumeId, createForm.jdId)
    ElMessage.success('报告生成任务已提交，请稍后刷新查看')
    showCreateDialog.value = false
    loadReports()

    // 轮询检查报告状态
    const reportId = res.data
    pollReportStatus(reportId)
  } catch (e) {
    ElMessage.error('生成报告失败')
  } finally {
    generating.value = false
  }
}

const pollReportStatus = async (reportId) => {
  const maxAttempts = 30 // 最多轮询 30 次（约 60 秒）
  let attempts = 0

  const poll = async () => {
    if (attempts >= maxAttempts) {
      ElMessage.info('报告生成时间较长，请稍后刷新查看')
      return
    }

    attempts++
    try {
      const res = await getReport(reportId)
      const report = res.data
      if (report.status === 'completed') {
        ElMessage.success('报告生成完成！')
        loadReports()
        return
      } else if (report.status === 'failed') {
        ElMessage.error('报告生成失败')
        loadReports()
        return
      }
    } catch (e) {
      // ignore
    }

    // 继续轮询
    setTimeout(poll, 2000)
  }

  poll()
}

const viewReport = async (row) => {
  try {
    const res = await getReport(row.id)
    currentReport.value = res.data
    showDetailDialog.value = true
  } catch (e) {
    ElMessage.error('获取报告详情失败')
  }
}
</script>

<style scoped>
.report-page {
  max-width: 1000px;
  margin: 0 auto;
}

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

.header-icon {
  color: #409eff;
  font-size: 20px;
}

.match-score {
  display: inline-flex;
  align-items: baseline;
  gap: 2px;
}

.score-value {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
}

.score-unit {
  font-size: 12px;
  color: #909399;
}

.text-muted {
  color: #c0c4cc;
}

.report-detail {
  max-height: 600px;
  overflow-y: auto;
  padding: 0 20px;
}

.report-summary {
  margin-bottom: 24px;
}

.score-large {
  font-size: 28px;
  font-weight: 700;
  color: #409eff;
}

.report-section {
  margin-bottom: 32px;
  padding: 20px;
  background: #f9fafc;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #409eff;
}

.section-title .el-icon {
  color: #409eff;
  font-size: 18px;
}
</style>
