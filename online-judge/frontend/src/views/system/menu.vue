<template>
  <div class="page-container">
    <div class="table-card">
      <div class="toolbar"><el-button type="primary" :icon="Plus" @click="openDialog()">新增菜单</el-button></div>
      <!-- 菜单列表（要求12：已在后端隐藏“菜单管理”自身） -->
      <el-table :data="list" v-loading="loading" row-key="id" stripe>
        <el-table-column prop="menuName" label="菜单名称" min-width="160" />
        <el-table-column prop="icon" label="图标" min-width="120">
          <template #default="{ row }"><el-icon><component :is="row.icon || 'Menu'" /></el-icon> {{ row.icon }}</template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="160" />
        <el-table-column prop="perms" label="权限标识" min-width="150" />
        <el-table-column prop="orderNum" label="排序" min-width="80" />
        <el-table-column prop="hidden" label="是否隐藏" min-width="100">
          <template #default="{ row }"><el-tag :type="row.hidden === 1 ? 'info' : 'success'" effect="light">{{ row.hidden === 1 ? '隐藏' : '显示' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item label="路由路径" prop="path"><el-input v-model="form.path" placeholder="如:/problem" /></el-form-item>
        <el-form-item label="前端组件"><el-input v-model="form.component" placeholder="如:problem/index" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="如:Document" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" placeholder="如:problem:list" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="排序"><el-input-number v-model="form.orderNum" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="是否隐藏">
              <el-radio-group v-model="form.hidden"><el-radio :value="0">显示</el-radio><el-radio :value="1">隐藏</el-radio></el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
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
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { menuList, menuAdd, menuUpdate, menuDelete } from '../../api'

const loading = ref(false)
const list = ref([])

const dialogVisible = ref(false)
const formRef = ref()
const defaultForm = () => ({ id: null, parentId: 0, menuName: '', path: '', component: '', icon: '', perms: '', menuType: 'C', orderNum: 0, hidden: 0 })
const form = reactive(defaultForm())
const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await menuList()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, defaultForm())
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) await menuUpdate(form)
  else await menuAdd(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}
function handleDelete(row) {
  ElMessageBox.confirm(`确定删除菜单「${row.menuName}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await menuDelete(row.id); ElMessage.success('删除成功'); loadData()
  })
}

onMounted(loadData)
</script>
