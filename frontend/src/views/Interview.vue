<template>
  <div class="interview-page">
    <!-- Session List -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><ChatDotRound /></el-icon>
            <span>模拟面试</span>
          </div>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon> 开始面试
          </el-button>
        </div>
      </template>

      <el-table :data="sessionList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roundType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="roundTypeTag(row.roundType)">{{ roundTypeLabel(row.roundType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="questionCount" label="题目数" width="100" />
        <el-table-column prop="totalScore" label="总分" width="100">
          <template #default="{ row }">
            <span v-if="row.totalScore !== null" class="score">{{ row.totalScore }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'completed' ? 'success' : 'warning'" size="small">
              {{ row.status === 'completed' ? '已完成' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewSession(row)">查看详情</el-button>
            <el-button v-if="row.status === 'ongoing'" size="small" type="success" @click="continueSession(row)">
              继续答题
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create Session Dialog -->
    <el-dialog v-model="showCreateDialog" title="开始面试" width="500">
      <el-form label-width="100px">
        <el-form-item label="选择简历">
          <el-select v-model="createForm.resumeId" placeholder="请选择简历" style="width: 100%">
            <el-option v-for="r in resumeList" :key="r.id" :label="r.title" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择岗位">
          <el-select v-model="createForm.jdId" placeholder="请选择岗位" style="width: 100%">
            <el-option v-for="j in jdList" :key="j.id" :label="j.jobTitle + ' - ' + (j.companyName || '')" :value="j.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试类型">
          <el-radio-group v-model="createForm.roundType">
            <el-radio value="technical">技术面试</el-radio>
            <el-radio value="behavioral">行为面试</el-radio>
            <el-radio value="comprehensive">综合面试</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="createSession">开始面试</el-button>
      </template>
    </el-dialog>

    <!-- Session Detail Dialog -->
    <el-dialog v-model="showDetailDialog" title="面试详情" width="800" destroy-on-close>
      <div v-if="sessionDetail" class="session-detail">
        <div class="detail-summary">
          <el-descriptions :column="3" border size="small">
            <el-descriptions-item label="面试类型">{{ roundTypeLabel(sessionDetail.session?.roundType) }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="sessionDetail.session?.status === 'completed' ? 'success' : 'warning'" size="small">
                {{ sessionDetail.session?.status === 'completed' ? '已完成' : '进行中' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="总分">
              <span class="score-large">{{ sessionDetail.session?.totalScore ?? '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider />

        <div v-for="(qa, idx) in sessionDetail.questions" :key="idx" class="qa-block">
          <div class="qa-header">
            <span class="qa-num">Q{{ idx + 1 }}</span>
            <div class="qa-meta">
              <el-tag v-if="qa.question?.type" :type="qa.question.type === 'technical' ? '' : 'warning'" size="small">
                {{ qa.question.type === 'technical' ? '技术题' : '行为题' }}
              </el-tag>
              <el-tag v-if="qa.question?.difficulty" :type="diffTag(qa.question.difficulty)" size="small" effect="dark">
                {{ diffLabel(qa.question.difficulty) }}
              </el-tag>
            </div>
          </div>
          <div class="qa-question">{{ qa.question?.question }}</div>

          <div v-if="qa.answer" class="qa-answer-section">
            <div class="qa-label">
              <el-icon><ChatLineSquare /></el-icon> 我的回答
            </div>
            <div class="qa-answer">{{ qa.answer.answer }}</div>
            <div v-if="qa.answer.score !== null" class="qa-score">
              得分：<span class="score-value">{{ qa.answer.score }}</span>
            </div>
            <div v-if="qa.answer.suggestion" class="qa-suggestion">
              <div class="qa-label"><el-icon><MagicStick /></el-icon> AI 建议</div>
              <MdRender :content="qa.answer.suggestion" />
            </div>
          </div>
          <div v-else class="qa-no-answer">未回答</div>
        </div>
      </div>
    </el-dialog>

    <!-- Answer Dialog -->
    <el-dialog v-model="showAnswerDialog" title="答题" width="700" destroy-on-close>
      <div v-if="currentQuestion" class="answer-dialog">
        <div class="current-question">
          <div class="qa-header">
            <span class="qa-num">Q{{ currentQuestionIdx + 1 }}</span>
            <div class="qa-meta">
              <el-tag v-if="currentQuestion.type" size="small">{{ currentQuestion.type === 'technical' ? '技术题' : '行为题' }}</el-tag>
              <el-tag v-if="currentQuestion.difficulty" :type="diffTag(currentQuestion.difficulty)" size="small" effect="dark">
                {{ diffLabel(currentQuestion.difficulty) }}
              </el-tag>
            </div>
          </div>
          <div class="qa-question">{{ currentQuestion.question }}</div>
          <div v-if="currentQuestion.expectedPoints?.length" class="expected-points">
            <div class="qa-label"><el-icon><Aim /></el-icon> 评分要点</div>
            <ul>
              <li v-for="(p, i) in currentQuestion.expectedPoints" :key="i">{{ p }}</li>
            </ul>
          </div>
        </div>

        <el-divider />

        <div class="answer-input">
          <div class="qa-label">我的回答</div>
          <el-input v-model="answerText" type="textarea" :rows="6" placeholder="请输入您的回答..." />
        </div>

        <div v-if="answerResult" class="answer-result">
          <el-divider />
          <div class="qa-label"><el-icon><CircleCheck /></el-icon> AI 评分结果</div>
          <MdRender :content="answerResult" />
        </div>
      </div>

      <template #footer>
        <el-button @click="showAnswerDialog = false">关闭</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCurrentAnswer">
          提交回答
        </el-button>
        <el-button v-if="hasNextQuestion" type="success" @click="nextQuestion">
          下一题
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Plus, ChatLineSquare, MagicStick, Aim, CircleCheck } from '@element-plus/icons-vue'
import { createSession as apiCreateSession, getMySessions, getSessionDetail, getQuestions, submitAnswer, completeSession } from '../api/interview'
import { getMyResumes } from '../api/resume'
import { getMyJds } from '../api/jd'
import MdRender from '../components/MdRender.vue'

const loading = ref(false)
const creating = ref(false)
const submitting = ref(false)
const sessionList = ref([])
const resumeList = ref([])
const jdList = ref([])

const showCreateDialog = ref(false)
const showDetailDialog = ref(false)
const showAnswerDialog = ref(false)

const createForm = reactive({ resumeId: null, jdId: null, roundType: 'comprehensive' })
const sessionDetail = ref(null)

const currentSessionId = ref(null)
const questionList = ref([])
const currentQuestionIdx = ref(0)
const answerText = ref('')
const answerResult = ref(null)

const currentQuestion = computed(() => questionList.value[currentQuestionIdx.value])
const hasNextQuestion = computed(() => currentQuestionIdx.value < questionList.value.length - 1)

const roundTypeLabel = (t) => ({ technical: '技术面试', behavioral: '行为面试', comprehensive: '综合面试' }[t] || t)
const roundTypeTag = (t) => ({ technical: '', behavioral: 'warning', comprehensive: 'success' }[t] || 'info')
const diffTag = (d) => ({ easy: 'success', medium: 'warning', hard: 'danger' }[d] || 'info')
const diffLabel = (d) => ({ easy: '简单', medium: '中等', hard: '困难' }[d] || d)

const loadSessions = async () => {
  loading.value = true
  try {
    const res = await getMySessions()
    sessionList.value = res.data || []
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
  loadSessions()
  loadResumesAndJds()
})

const createSession = async () => {
  if (!createForm.resumeId || !createForm.jdId) {
    ElMessage.warning('请选择简历和岗位')
    return
  }
  creating.value = true
  try {
    const res = await apiCreateSession(createForm.resumeId, createForm.jdId, createForm.roundType)
    const session = res.data
    ElMessage.success('面试会话创建成功，正在生成题目...')
    showCreateDialog.value = false

    // 开始答题
    currentSessionId.value = session.id
    const qRes = await getQuestions(session.id)
    questionList.value = qRes.data || []
    currentQuestionIdx.value = 0
    answerText.value = ''
    answerResult.value = null

    if (questionList.value.length > 0) {
      showAnswerDialog.value = true
    } else {
      ElMessage.info('题目生成中，请稍后查看')
    }

    loadSessions()
  } catch (e) {
    ElMessage.error('创建面试失败')
  } finally {
    creating.value = false
  }
}

const viewSession = async (row) => {
  try {
    const res = await getSessionDetail(row.id)
    sessionDetail.value = res.data
    showDetailDialog.value = true
  } catch (e) {
    ElMessage.error('获取详情失败')
  }
}

const continueSession = async (row) => {
  currentSessionId.value = row.id
  try {
    const qRes = await getQuestions(row.id)
    questionList.value = qRes.data || []

    // 找到第一个未回答的题目
    currentQuestionIdx.value = 0
    answerText.value = ''
    answerResult.value = null

    if (questionList.value.length > 0) {
      showAnswerDialog.value = true
    } else {
      ElMessage.info('暂无题目')
    }
  } catch (e) {
    ElMessage.error('获取题目失败')
  }
}

const submitCurrentAnswer = async () => {
  if (!answerText.value.trim()) {
    ElMessage.warning('请输入回答')
    return
  }
  submitting.value = true
  try {
    const q = currentQuestion.value
    const res = await submitAnswer(q.id, answerText.value)
    answerResult.value = res.data?.scoreBreakdown || `得分：${res.data?.score ?? '-'}`
    ElMessage.success('回答已提交')
  } catch (e) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

const nextQuestion = async () => {
  if (currentQuestionIdx.value < questionList.value.length - 1) {
    currentQuestionIdx.value++
    answerText.value = ''
    answerResult.value = null
  } else {
    // 所有题目答完，完成会话
    try {
      await completeSession(currentSessionId.value)
      ElMessage.success('面试已完成！')
      showAnswerDialog.value = false
      loadSessions()
    } catch (e) {
      ElMessage.error('完成面试失败')
    }
  }
}
</script>

<style scoped>
.interview-page { max-width: 1000px; margin: 0 auto; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.header-left { display: flex; align-items: center; gap: 8px; font-size: 16px; font-weight: 600; }
.header-icon { color: #409eff; font-size: 20px; }
.score { font-weight: 600; color: #409eff; font-size: 16px; }
.score-large { font-weight: 700; color: #409eff; font-size: 24px; }
.text-muted { color: #c0c4cc; }

.session-detail { max-height: 600px; overflow-y: auto; }
.qa-block { padding: 20px; margin-bottom: 16px; background: #f9fafc; border-radius: 10px; border: 1px solid #e4e7ed; }
.qa-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.qa-num {
  flex-shrink: 0; width: 36px; height: 36px; border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #6366f1);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700;
}
.qa-meta { display: flex; gap: 6px; }
.qa-question { font-size: 15px; font-weight: 500; color: #303133; line-height: 1.7; margin-bottom: 12px; }
.qa-label { display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
.qa-answer { padding: 12px; background: #fff; border-radius: 6px; border: 1px solid #ebeef5; font-size: 14px; line-height: 1.7; margin-bottom: 8px; }
.qa-score { font-size: 14px; color: #606266; margin-bottom: 8px; }
.score-value { font-weight: 700; color: #67c23a; font-size: 18px; }
.qa-suggestion { padding: 12px; background: #f0f9eb; border-radius: 6px; border: 1px solid #c2e7b0; }
.qa-no-answer { color: #c0c4cc; font-style: italic; font-size: 14px; padding: 12px; }

.answer-dialog { max-height: 500px; overflow-y: auto; }
.expected-points { margin-top: 12px; padding: 12px; background: #f5f7fa; border-radius: 6px; }
.expected-points ul { margin: 8px 0 0 18px; padding: 0; font-size: 13px; color: #606266; line-height: 1.8; }
.answer-input { margin-top: 12px; }
.answer-result { margin-top: 16px; padding: 16px; background: #f0f9eb; border-radius: 6px; border: 1px solid #c2e7b0; }
</style>
