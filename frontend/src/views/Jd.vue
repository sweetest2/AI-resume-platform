<template>
  <div class="jd-page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="header-icon"><Briefcase /></el-icon>
            <span>岗位管理</span>
          </div>
          <el-button type="primary" @click="showAdd = true">
            <el-icon><Plus /></el-icon> 添加岗位
          </el-button>
        </div>
      </template>

      <el-table :data="jdList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="jobTitle" label="岗位名称" width="200">
          <template #default="{ row }">
            <span class="jd-title">{{ row.jobTitle }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="公司" width="160" />
        <el-table-column prop="content" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewJd(row)">查看</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button size="small" type="success" @click="handleParse(row)">
              <el-icon><MagicStick /></el-icon> AI解析
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Add JD Dialog -->
    <el-dialog v-model="showAdd" title="添加岗位" width="600" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="岗位名称" prop="jobTitle">
          <el-input v-model="form.jobTitle" placeholder="如：Java后端开发" />
        </el-form-item>
        <el-form-item label="公司" prop="companyName">
          <el-input v-model="form.companyName" placeholder="公司名称（选填）" />
        </el-form-item>
        <el-form-item label="JD内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="粘贴岗位描述（JD）..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doAdd">确认添加</el-button>
      </template>
    </el-dialog>

    <!-- View JD Dialog -->
    <el-dialog v-model="showDetail" title="岗位详情" width="700" destroy-on-close>
      <div class="detail-header">
        <h3>{{ detail.jobTitle }}</h3>
        <el-tag v-if="detail.companyName" type="info">{{ detail.companyName }}</el-tag>
      </div>
      <el-divider />
      <div class="detail-body">
        <MdRender :content="detail.content" />
      </div>
    </el-dialog>

    <!-- Edit JD Dialog -->
    <el-dialog v-model="showEdit" title="编辑岗位" width="600" destroy-on-close>
      <el-form :model="editForm" :rules="formRules" ref="editFormRef" label-width="80px">
        <el-form-item label="岗位名称" prop="jobTitle">
          <el-input v-model="editForm.jobTitle" placeholder="如：Java后端开发" />
        </el-form-item>
        <el-form-item label="公司" prop="companyName">
          <el-input v-model="editForm.companyName" placeholder="公司名称（选填）" />
        </el-form-item>
        <el-form-item label="JD内容" prop="content">
          <el-input v-model="editForm.content" type="textarea" :rows="12" placeholder="粘贴岗位描述（JD）..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doUpdate">确认更新</el-button>
      </template>
    </el-dialog>

    <!-- AI Parse Result Dialog -->
    <el-dialog v-model="showParseResult" title="AI 解析结果" width="700" destroy-on-close>
      <div class="parse-result">
        <div class="parse-banner">
          <el-icon><MagicStick /></el-icon>
          <span>AI 已完成岗位解析</span>
        </div>
        <div class="parse-body">
          <MdRender :content="parseResult" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, shallowRef, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Briefcase, Plus, MagicStick, Edit } from '@element-plus/icons-vue'
import { getMyJds, createJd, deleteJd, parseJd, updateJd } from '../api/jd'
import MdRender from '../components/MdRender.vue'

const loading = ref(false)
const jdList = ref([])
const showAdd = ref(false)
const submitting = ref(false)
const formRef = shallowRef()

// 编辑相关
const showEdit = ref(false)
const editForm = ref({ id: null, jobTitle: '', companyName: '', content: '' })
const editFormRef = shallowRef()

const form = ref({ jobTitle: '', companyName: '', content: '' })
const formRules = {
  jobTitle: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  content: [{ required: true, message: '请输入JD内容', trigger: 'blur' }]
}

const showDetail = ref(false)
const detail = ref({})

const showParseResult = ref(false)
const parseResult = ref('')

const loadList = async () => {
  loading.value = true
  try {
    const res = await getMyJds()
    jdList.value = res.data || []
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadList)

const doAdd = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    await createJd(form.value)
    ElMessage.success('添加成功')
    showAdd.value = false
    form.value = { jobTitle: '', companyName: '', content: '' }
    loadList()
  } catch (e) {} finally {
    submitting.value = false
  }
}

const viewJd = (row) => {
  detail.value = row
  showDetail.value = true
}

const handleEdit = (row) => {
  editForm.value = {
    id: row.id,
    jobTitle: row.jobTitle,
    companyName: row.companyName || '',
    content: row.content || ''
  }
  showEdit.value = true
}

const doUpdate = async () => {
  await editFormRef.value.validate()
  submitting.value = true
  try {
    await updateJd(editForm.value.id, editForm.value)
    ElMessage.success('更新成功')
    showEdit.value = false
    loadList()
  } catch (e) {
    ElMessage.error('更新失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该岗位？', '提示', { type: 'warning' })
  try {
    await deleteJd(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {}
}

const handleParse = async (row) => {
  const loadingMsg = ElMessage({ message: '正在 AI 解析，请稍候...', type: 'info', duration: 0 })
  try {
    const res = await parseJd(row.id)
    parseResult.value = res.data || '解析完成'
    showParseResult.value = true
    loadList() // 刷新列表以更新 keywords
  } catch (e) {
    ElMessage.error('AI 解析失败')
  } finally {
    loadingMsg.close()
  }
}
</script>

<style scoped>
.jd-page { max-width: 960px; margin: 0 auto; }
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
.header-icon { color: #67c23a; font-size: 20px; }
.jd-title { font-weight: 500; color: #303133; }
.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.detail-header h3 { margin: 0; font-size: 18px; color: #1a1a2e; }
.detail-body {
  max-height: 500px;
  overflow-y: auto;
}
.parse-result {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}
.parse-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 20px;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
  font-weight: 500;
}
.parse-banner .el-icon { font-size: 18px; }
.parse-body {
  padding: 20px;
  max-height: 500px;
  overflow-y: auto;
}
</style>
