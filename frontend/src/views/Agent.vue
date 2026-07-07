<template>
  <div class="agent-page">
    <!-- Input Card -->
    <el-card class="input-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><MagicStick /></el-icon>
            <span>AI Agent 一键分析</span>
          </div>
          <el-tag type="info" size="small">JD分析 → 简历诊断+优化 → 面试题</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="input-label">
            简历内容
            <el-select v-model="selectedResumeId" placeholder="或选择已保存的简历" size="small" clearable style="width: 200px; margin-left: 12px;" @change="onResumeSelect">
              <el-option v-for="r in resumeList" :key="r.id" :label="r.title" :value="r.id" />
            </el-select>
          </div>
          <el-input v-model="form.resumeText" type="textarea" :rows="10" placeholder="粘贴您的简历内容或从上方选择..." class="input-area" />
        </el-col>
        <el-col :span="12">
          <div class="input-label">
            岗位 JD
            <el-select v-model="selectedJdId" placeholder="或选择已保存的岗位" size="small" clearable style="width: 200px; margin-left: 12px;" @change="onJdSelect">
              <el-option v-for="j in jdList" :key="j.id" :label="j.jobTitle + ' - ' + (j.companyName || '')" :value="j.id" />
            </el-select>
          </div>
          <el-input v-model="form.jdText" type="textarea" :rows="10" placeholder="粘贴目标岗位描述或从上方选择..." class="input-area" />
        </el-col>
      </el-row>
      <div class="action-bar">
        <el-button @click="reset" :disabled="running">清空</el-button>
        <el-button type="primary" :loading="running" @click="runPipeline" size="large">
          <el-icon v-if="!running"><VideoPlay /></el-icon>
          {{ running ? '分析中...' : '开始分析' }}
        </el-button>
      </div>
    </el-card>

    <!-- Pipeline Steps (real progress) -->
    <el-card v-if="running || stepResults" class="result-card" shadow="never">
      <div class="pipeline-steps">
        <div
          v-for="(step, i) in steps"
          :key="i"
          class="step-item"
          :class="step.status"
        >
          <div class="step-dot">{{ i + 1 }}</div>
          <div class="step-info">
            <div class="step-title">{{ step.title }}</div>
            <div class="step-desc">{{ step.desc }}</div>
          </div>
          <el-icon v-if="step.status === 'active'" class="spin"><Loading /></el-icon>
          <el-icon v-else-if="step.status === 'done'" class="step-check"><CircleCheck /></el-icon>
          <el-icon v-else-if="step.status === 'failed'" class="step-fail"><CircleClose /></el-icon>
        </div>
      </div>
    </el-card>

    <!-- Results -->
    <template v-if="stepResults && !running">
      <!-- JD Analysis -->
      <el-card v-if="stepResults.jdAnalysis" class="result-card" shadow="never">
        <template #header>
          <div class="result-header">
            <el-icon><DataAnalysis /></el-icon>
            <span>JD 分析</span>
          </div>
        </template>
        <MdRender :content="stepResults.jdAnalysis" />
      </el-card>

      <!-- Resume Diagnosis -->
      <el-card v-if="stepResults.diagnosis" class="result-card" shadow="never">
        <template #header>
          <div class="result-header">
            <el-icon><Document /></el-icon>
            <span>简历诊断</span>
          </div>
        </template>
        <MdRender :content="stepResults.diagnosis" />
      </el-card>

      <!-- Optimized Resume -->
      <el-card v-if="stepResults.optimized" class="result-card" shadow="never">
        <template #header>
          <div class="result-header">
            <el-icon><MagicStick /></el-icon>
            <span>优化后简历</span>
            <el-button size="small" class="copy-btn" @click="copyText(stepResults.optimized)">
              <el-icon><CopyDocument /></el-icon> 复制
            </el-button>
          </div>
        </template>
        <MdRender :content="stepResults.optimized" />
      </el-card>

      <!-- Interview Questions -->
      <el-card v-if="stepResults.questions?.length" class="result-card" shadow="never">
        <template #header>
          <div class="result-header">
            <el-icon><ChatDotRound /></el-icon>
            <span>模拟面试题</span>
            <el-tag size="small" type="info" style="margin-left: 8px">{{ stepResults.questions.length }} 题</el-tag>
          </div>
        </template>
        <div v-for="(q, i) in stepResults.questions" :key="i" class="question-block">
          <div class="question-header">
            <span class="question-num">{{ q.questionId || ('Q' + (i + 1)) }}</span>
            <div class="question-meta">
              <el-tag v-if="q.type" :type="q.type === 'technical' ? '' : 'warning'" size="small" effect="plain">
                {{ q.type === 'technical' ? '技术题' : '行为题' }}
              </el-tag>
              <el-tag v-if="q.difficulty" :type="diffTag(q.difficulty)" size="small" effect="dark">
                {{ diffLabel(q.difficulty) }}
              </el-tag>
            </div>
          </div>
          <div class="question-text">{{ q.question }}</div>

          <div v-if="q.expectedPoints?.length" class="expected-section">
            <div class="expected-title">
              <el-icon><Aim /></el-icon> 评分要点
            </div>
            <ul class="expected-list">
              <li v-for="(p, j) in q.expectedPoints" :key="j">{{ p }}</li>
            </ul>
          </div>

          <div v-if="q.followUp" class="followup-section">
            <div class="followup-title">
              <el-icon><ChatLineSquare /></el-icon> 追问方向
            </div>
            <div class="followup-text">{{ q.followUp }}</div>
          </div>

          <div class="answer-area">
            <el-input v-model="answers[i]" type="textarea" :rows="4" placeholder="输入您的回答，然后点击 AI 评分..." />
            <div class="answer-actions">
              <el-button type="primary" size="small" :loading="evalLoading[i]" @click="evaluate(i)">
                <el-icon><EditPen /></el-icon> AI 评分
              </el-button>
            </div>
          </div>

          <div v-if="evalResults[i]" class="eval-result">
            <div class="eval-header">
              <el-icon><CircleCheck /></el-icon> AI 评分反馈
            </div>
            <MdRender :content="evalResults[i]" />
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, VideoPlay, Loading, CircleCheck, CircleClose, DataAnalysis, Document, ChatDotRound, CopyDocument, EditPen, Aim, ChatLineSquare } from '@element-plus/icons-vue'
import { onMounted } from 'vue'
import { stepJdAnalyze, stepResume, stepQuestions, evaluateAnswer } from '../api/agent'
import { getMyResumes, getResume } from '../api/resume'
import { getMyJds, getJd } from '../api/jd'
import MdRender from '../components/MdRender.vue'

const form = ref({ resumeText: '', jdText: '' })
const running = ref(false)
const stepResults = ref(null)
const resumeList = ref([])
const jdList = ref([])
const selectedResumeId = ref(null)
const selectedJdId = ref(null)

onMounted(async () => {
  try {
    const [r, j] = await Promise.all([getMyResumes(), getMyJds()])
    resumeList.value = r.data || []
    jdList.value = j.data || []
  } catch (e) {
    console.warn('加载简历/岗位列表失败', e)
  }
})

const onResumeSelect = async (id) => {
  if (!id) { form.value.resumeText = ''; return }
  try {
    const res = await getResume(id)
    form.value.resumeText = res.data.content || ''
  } catch (e) {
    ElMessage.error('加载简历内容失败')
  }
}

const onJdSelect = async (id) => {
  if (!id) { form.value.jdText = ''; return }
  try {
    const res = await getJd(id)
    form.value.jdText = res.data.content || ''
  } catch (e) {
    ElMessage.error('加载岗位内容失败')
  }
}

const steps = ref([
  { title: 'JD 分析', desc: '提取岗位核心要求', status: 'pending' },
  { title: '简历诊断 + 优化', desc: '匹配度分析与优化建议', status: 'pending' },
  { title: '面试题生成', desc: '基于 JD 定制面试题', status: 'pending' }
])

const answers = reactive({})
const evalLoading = reactive({})
const evalResults = reactive({})

const diffTag = (d) => ({ easy: 'success', medium: 'warning', hard: 'danger' }[d] || 'info')
const diffLabel = (d) => ({ easy: '简单', medium: '中等', hard: '困难' }[d] || d)

const setStep = (index, status) => {
  steps.value[index].status = status
}

const runPipeline = async () => {
  if (!form.value.resumeText || !form.value.jdText) {
    ElMessage.warning('请填写简历内容和岗位 JD')
    return
  }
  running.value = true
  stepResults.value = null
  steps.value.forEach(s => s.status = 'pending')

  const payload = {
    resumeText: form.value.resumeText,
    jdText: form.value.jdText
  }

  try {
    // Step 1: JD分析
    setStep(0, 'active')
    const step1 = await stepJdAnalyze({ jdText: form.value.jdText })
    if (step1.code !== 200) throw new Error(step1.message)
    setStep(0, 'done')
    Object.assign(payload, { jdAnalysis: step1.data })

    // Step 2: 简历诊断 + 优化
    setStep(1, 'active')
    const step2 = await stepResume(payload)
    if (step2.code !== 200) throw new Error(step2.message)
    setStep(1, 'done')

    // Step 3: 面试题生成
    setStep(2, 'active')
    const step3 = await stepQuestions(payload)
    if (step3.code !== 200) throw new Error(step3.message)
    setStep(2, 'done')

    stepResults.value = {
      jdAnalysis: step1.data,
      diagnosis: step2.data.diagnosis,
      optimized: step2.data.optimized,
      questions: step3.data.interviewQuestions || []
    }
    ElMessage.success('分析完成')
  } catch (e) {
    const failedIdx = steps.value.findIndex(s => s.status === 'active')
    if (failedIdx >= 0) setStep(failedIdx, 'failed')
    ElMessage.error(e.message || '分析失败')
  } finally {
    running.value = false
  }
}

const evaluate = async (index) => {
  if (!answers[index]) {
    ElMessage.warning('请输入回答')
    return
  }
  evalLoading[index] = true
  try {
    const q = stepResults.value.questions[index]
    const res = await evaluateAnswer({
      question: q.question,
      answer: answers[index],
      expectedPoints: q.expectedPoints || []
    })
    evalResults[index] = res.data
  } catch (e) {
    ElMessage.error('评分失败')
  } finally {
    evalLoading[index] = false
  }
}

const copyText = (text) => {
  navigator.clipboard.writeText(text).then(() => ElMessage.success('已复制'))
}

const reset = () => {
  form.value = { resumeText: '', jdText: '' }
  selectedResumeId.value = null
  selectedJdId.value = null
  stepResults.value = null
  steps.value.forEach(s => s.status = 'pending')
  Object.keys(answers).forEach(k => delete answers[k])
  Object.keys(evalResults).forEach(k => delete evalResults[k])
}
</script>

<style scoped>
.agent-page {
  max-width: 960px;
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
.header-icon { color: #409eff; font-size: 20px; }
.input-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
}
.input-card { margin-bottom: 20px; }
.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.pipeline-steps {
  display: flex;
  gap: 24px;
  justify-content: center;
  padding: 10px 0;
  flex-wrap: wrap;
}
.step-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  border-radius: 8px;
  background: #f5f7fa;
  transition: all 0.3s;
}
.step-item.active {
  background: #ecf5ff;
  border: 1px solid #b3d8ff;
}
.step-item.done {
  background: #f0f9eb;
  border: 1px solid #c2e7b0;
}
.step-item.failed {
  background: #fef0f0;
  border: 1px solid #fbc4c4;
}
.step-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #dcdfe6;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
}
.step-item.active .step-dot { background: #409eff; }
.step-item.done .step-dot { background: #67c23a; }
.step-item.failed .step-dot { background: #f56c6c; }
.step-title { font-size: 14px; font-weight: 600; color: #303133; }
.step-desc { font-size: 12px; color: #909399; }
.step-check { color: #67c23a; font-size: 20px; }
.step-fail { color: #f56c6c; font-size: 20px; }
.spin { animation: rotate 1s linear infinite; color: #409eff; font-size: 20px; }
@keyframes rotate { to { transform: rotate(360deg); } }

.result-card { margin-bottom: 20px; }
.result-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
}
.result-header .el-icon { color: #409eff; font-size: 18px; }
.copy-btn { margin-left: auto; }

.question-block {
  padding: 24px;
  margin-bottom: 20px;
  background: #f9fafc;
  border-radius: 10px;
  border: 1px solid #e4e7ed;
}
.question-block:last-child { margin-bottom: 0; }
.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.question-num {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #6366f1);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
}
.question-meta { display: flex; gap: 6px; }
.question-text {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  line-height: 1.7;
  margin-bottom: 16px;
}

.expected-section {
  margin-bottom: 14px;
  padding: 14px 16px;
  background: #fff;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}
.expected-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 8px;
}
.expected-list {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
}

.followup-section {
  margin-bottom: 14px;
  padding: 14px 16px;
  background: #fdf6ec;
  border-radius: 6px;
  border: 1px solid #faecd8;
}
.followup-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #e6a23c;
  margin-bottom: 6px;
}
.followup-text { font-size: 13px; color: #909399; line-height: 1.7; }

.answer-area {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #dcdfe6;
}
.answer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}
.eval-result {
  margin-top: 14px;
  padding: 16px;
  background: #f0f9eb;
  border-radius: 6px;
  border: 1px solid #c2e7b0;
}
.eval-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #67c23a;
  margin-bottom: 10px;
  font-size: 14px;
}
</style>
