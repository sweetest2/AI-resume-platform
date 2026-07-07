import request from '../utils/request'

// 上传简历（文本方式）
export const uploadResume = (params) => request.post('/resume/upload', null, { params })

// 上传简历（文件方式）
export const uploadResumeFile = (formData) => request.post('/resume/upload-file', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})

// 获取我的简历列表
export const getMyResumes = () => request.get('/resume/my')

// 获取单个简历详情
export const getResume = (id) => request.get(`/resume/${id}`)

// 删除简历
export const deleteResume = (id) => request.delete(`/resume/${id}`)

// AI优化（传入简历文本 + JD内容）
export const aiOptimize = (data) => request.post('/resume/ai-optimize', data)

// AI优化（按简历ID + JD内容）
export const optimizeById = (id, jdContent) => request.post(`/resume/${id}/optimize`, { jdContent })

// ==================== 版本管理 ====================

// 获取简历版本列表
export const getResumeVersions = (id) => request.get(`/resume/${id}/versions`)

// 获取指定版本详情
export const getResumeVersion = (id, versionId) => request.get(`/resume/${id}/versions/${versionId}`)

// 回滚到指定版本
export const rollbackVersion = (id, versionId) => request.post(`/resume/${id}/versions/${versionId}/rollback`)
