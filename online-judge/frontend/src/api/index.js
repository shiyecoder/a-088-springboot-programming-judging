import request from '../utils/request'

// 认证相关接口
export const login = data => request.post('/auth/login', data)
export const register = data => request.post('/auth/register', data)

// 个人信息（要求14）
export const getProfile = () => request.get('/profile')
export const updateProfile = data => request.put('/profile', data)
export const changePassword = data => request.put('/profile/password', data)
export const updateAvatar = avatar => request.put('/profile/avatar', { avatar })

// 动态菜单（要求8）
export const getNavMenus = () => request.get('/menu/nav')

// 用户管理
export const userPage = params => request.get('/user/page', { params })
export const userAdd = data => request.post('/user', data)
export const userUpdate = data => request.put('/user', data)
export const userDelete = id => request.delete('/user/' + id)
export const userReset = id => request.put('/user/reset/' + id)

// 角色管理
export const rolePage = params => request.get('/role/page', { params })
export const roleAll = () => request.get('/role/all')
export const roleAdd = data => request.post('/role', data)
export const roleUpdate = data => request.put('/role', data)
export const roleDelete = id => request.delete('/role/' + id)
export const roleMenus = id => request.get('/role/' + id + '/menus')
export const roleAssignMenus = (id, menuIds) => request.put('/role/' + id + '/menus', { menuIds })

// 菜单管理
export const menuList = () => request.get('/menu/list')
export const menuTree = () => request.get('/menu/tree')
export const menuAdd = data => request.post('/menu', data)
export const menuUpdate = data => request.put('/menu', data)
export const menuDelete = id => request.delete('/menu/' + id)

// 题目管理
export const problemPage = params => request.get('/problem/page', { params })
export const problemGet = id => request.get('/problem/' + id)
export const problemAdd = data => request.post('/problem', data)
export const problemUpdate = data => request.put('/problem', data)
export const problemDelete = id => request.delete('/problem/' + id)

// 测试用例
export const testcasePage = params => request.get('/testcase/page', { params })
export const testcaseAdd = data => request.post('/testcase', data)
export const testcaseUpdate = data => request.put('/testcase', data)
export const testcaseDelete = id => request.delete('/testcase/' + id)
export const testcaseImport = (problemId, list) => request.post('/testcase/import/' + problemId, list)

// 提交记录与判题
export const submissionPage = params => request.get('/submission/page', { params })
export const submissionMy = params => request.get('/submission/my', { params })
export const submissionDetail = id => request.get('/submission/' + id + '/detail')
export const submit = data => request.post('/submission', data)

// 首页统计
export const dashboardStatistics = () => request.get('/dashboard/statistics')

// 文件上传地址
export const uploadUrl = '/api/file/upload'
