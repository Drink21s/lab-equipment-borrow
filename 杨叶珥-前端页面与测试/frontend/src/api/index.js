import request from '../utils/request'

// 认证
export const login = (data) => request.post('/auth/login', data)
export const getInfo = () => request.get('/auth/info')

// 用户
export const pageUsers = (params) => request.get('/users', { params })
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const updateUserStatus = (id, status) => request.put(`/users/${id}/status`, null, { params: { status } })
export const changePassword = (data) => request.put('/users/password', data)

// 分类
export const listCategories = () => request.get('/categories')
export const createCategory = (data) => request.post('/categories', data)
export const updateCategory = (id, data) => request.put(`/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/categories/${id}`)

// 设备
export const pageEquipments = (params) => request.get('/equipments', { params })
export const listAvailableEquipments = () => request.get('/equipments/available')
export const createEquipment = (data) => request.post('/equipments', data)
export const updateEquipment = (id, data) => request.put(`/equipments/${id}`, data)
export const updateEquipmentStatus = (id, status) => request.put(`/equipments/${id}/status`, null, { params: { status } })
export const scrapEquipment = (id, remark) => request.put(`/equipments/${id}/scrap`, null, { params: { remark } })
export const deleteEquipment = (id) => request.delete(`/equipments/${id}`)

// 借用
export const submitApply = (data) => request.post('/borrow/apply', data)
export const myApplies = (params) => request.get('/borrow/my', { params })
export const pendingApplies = (params) => request.get('/borrow/pending', { params })
export const borrowRecords = (params) => request.get('/borrow/records', { params })
export const auditApply = (id, data) => request.put(`/borrow/${id}/audit`, data)
export const lendApply = (id) => request.put(`/borrow/${id}/lend`)
export const returnApply = (id, equipmentIds) => request.put(`/borrow/${id}/return`, { equipmentIds })

// 统计与公告
export const usageStats = (params) => request.get('/stats/usage', { params })
export const pageNotices = (params) => request.get('/notices', { params })
export const createNotice = (data) => request.post('/notices', data)
export const deleteNotice = (id) => request.delete(`/notices/${id}`)
