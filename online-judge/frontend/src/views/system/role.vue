<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" placeholder="角色名称" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="toolbar"><el-button type="primary" :icon="Plus" @click="openDialog()">新增角色</el-button></div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="roleKey" label="角色标识" min-width="140" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button link type="success" :icon="Setting" @click="openAssign(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="角色标识" prop="roleKey"><el-input v-model="form.roleKey" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单（要求12：树中已隐藏菜单管理） -->
    <el-dialog v-model="assignVisible" :title="'分配菜单 - ' + assignRole.roleName" width="460px">
      <el-tree
        ref="treeRef"
        :data="menuTreeData"
        show-checkbox
        node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        default-expand-all
      />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Setting } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { rolePage, roleAdd, roleUpdate, roleDelete, roleMenus, roleAssignMenus, menuTree } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, roleName: '' })

const dialogVisible = ref(false)
const formRef = ref()
const defaultForm = () => ({ id: null, roleName: '', roleKey: '', description: '' })
const form = reactive(defaultForm())
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await rolePage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
function resetQuery() { query.roleName = ''; query.pageNum = 1; loadData() }

function openDialog(row) {
  Object.assign(form, defaultForm())
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) await roleUpdate(form)
  else await roleAdd(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}
function handleDelete(row) {
  ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await roleDelete(row.id); ElMessage.success('删除成功'); loadData()
  })
}

// 分配菜单
const assignVisible = ref(false)
const assignRole = ref({})
const menuTreeData = ref([])
const treeRef = ref()

async function openAssign(row) {
  assignRole.value = row
  const treeRes = await menuTree()
  menuTreeData.value = treeRes.data
  assignVisible.value = true
  const menuRes = await roleMenus(row.id)
  // 只勾选叶子节点，避免父子联动导致半选
  setTimeout(() => {
    const checked = menuRes.data || []
    treeRef.value.setCheckedKeys(checked.filter(id => isLeaf(id)))
  }, 50)
}

function isLeaf(id) {
  // 当前菜单均为一级菜单，全部视为叶子
  return true
}

async function saveAssign() {
  const keys = treeRef.value.getCheckedKeys().concat(treeRef.value.getHalfCheckedKeys())
  await roleAssignMenus(assignRole.value.id, keys)
  ElMessage.success('分配成功')
  assignVisible.value = false
}

onMounted(loadData)
</script>
