import request from '../utils/request'

export const runFullPipeline = (data) => request.post('/test/agent/full-pipeline', data)
export const stepJdAnalyze = (data) => request.post('/test/agent/step/jd-analyze', data)
export const stepResume = (data) => request.post('/test/agent/step/resume', data)
export const stepQuestions = (data) => request.post('/test/agent/step/questions', data)
export const evaluateAnswer = (data) => request.post('/test/agent/evaluate', data)
