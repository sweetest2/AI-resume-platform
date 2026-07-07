import request from '../utils/request'

export const generateReport = (resumeId, jdId) =>
  request.post('/report/generate', null, { params: { resumeId, jdId } })

export const getReport = (id) =>
  request.get(`/report/${id}`)

export const getMyReports = () =>
  request.get('/report/my-reports')
