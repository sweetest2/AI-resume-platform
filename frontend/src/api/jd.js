import request from '../utils/request'

export const createJd = (data) => request.post('/jd', data)
export const getMyJds = () => request.get('/jd/my')
export const getJd = (id) => request.get(`/jd/${id}`)
export const deleteJd = (id) => request.delete(`/jd/${id}`)
export const parseJd = (id) => request.post(`/jd/${id}/parse`)
export const updateJd = (id, data) => request.put(`/jd/${id}`, data)
