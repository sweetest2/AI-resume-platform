import request from '../utils/request'

export const createSession = (resumeId, jdId, roundType = 'comprehensive') =>
  request.post('/interview/session', null, { params: { resumeId, jdId, roundType } })

export const getQuestions = (sessionId) =>
  request.get(`/interview/session/${sessionId}/questions`)

export const submitAnswer = (questionId, answer) =>
  request.post('/interview/answer', answer, {
    params: { questionId },
    headers: { 'Content-Type': 'text/plain' }
  })

export const completeSession = (sessionId) =>
  request.post(`/interview/session/${sessionId}/complete`)

export const getMySessions = () =>
  request.get('/interview/my-sessions')

export const getSessionDetail = (sessionId) =>
  request.get(`/interview/session/${sessionId}`)

export const getSessionReport = (sessionId) =>
  request.get(`/interview/session/${sessionId}/report`)
