<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="用户名">
          <el-input v-model="query.username" placeholder="用户名" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部" clearable>
            <el-option label="管理员" value="admin" /><el-option label="教师" value="teacher" /><el-option label="学生" value="student" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="正常" :value="1" /><el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="toolbar"><el-button type="primary" :icon="Plus" @click="openDialog()">新增用户</el-button></div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username" label="用户名" min-width="110" />
        <el-table-column prop="realName" label="真实姓名" min-width="110" />
        <el-table-column label="头像" min-width="80">
          <template #default="{ row }">
            <el-avatar :size="34" :src="row.avatar ? fileBase + row.avatar : ''">{{ row.realName?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" min-width="90">
          <template #default="{ row }"><el-tag effect="light">{{ roleText(row.role) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" min-width="70" />
        <el-table-column prop="phone" label="电话" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button link type="warning" :icon="Key" @click="handleReset(row)">重置密码</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="用户名" prop="username"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="真实姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="角色" prop="role">
              <el-select v-model="form.role" style="width: 100%">
                <el-option label="管理员" value="admin" /><el-option label="教师" value="teacher" /><el-option label="学生" value="student" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender" style="width: 100%"><el-option label="男" value="男" /><el-option label="女" value="女" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
        </el-row>
        <el-form-item v-if="!form.id" label="初始密码"><el-input value="123456" disabled /><span class="tip">新用户默认密码为 123456</span></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :value="1">正常</el-radio><el-radio :value="0">禁用</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="头像"><image-upload v-model="form.avatar" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Key } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userPage, userAdd, userUpdate, userDelete, userReset } from '../../api'
import ImageUpload from '../../components/ImageUpload.vue'
import { fileBase } from '../../utils/const'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', role: '', status: '' })

const dialogVisible = ref(false)
const formRef = ref()
const defaultForm = () => ({ id: null, username: '', realName: '', role: 'student', gender: '男', phone: '', email: '', avatar: '', status: 1 })
const form = reactive(defaultForm())
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

function roleText(r) { return { admin: '管理员', teacher: '教师', student: '学生' }[r] || r }

async function loadData() {
  loading.value = true
  try {
    const res = await userPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
function resetQuery() { query.username = ''; query.role = ''; query.status = ''; query.pageNum = 1; loadData() }

function openDialog(row) {
  Object.assign(form, defaultForm())
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) await userUpdate(form)
  else await userAdd(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}
function handleDelete(row) {
  ElMessageBox.confirm(`确定删除用户「${row.realName}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await userDelete(row.id); ElMessage.success('删除成功'); loadData()
  })
}
function handleReset(row) {
  ElMessageBox.confirm(`确定将「${row.realName}」密码重置为 123456 吗？`, '提示', { type: 'warning' }).then(async () => {
    await userReset(row.id); ElMessage.success('密码已重置为 123456')
  })
}

onMounted(loadData)
</script>

<style scoped>
.tip { margin-left: 10px; color: #909399; font-size: 12px; }
</style>
