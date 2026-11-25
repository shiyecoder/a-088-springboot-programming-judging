<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="标题">
          <el-input v-model="query.title" placeholder="题目标题" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="query.difficulty" placeholder="全部" clearable>
            <el-option label="简单" value="简单" />
            <el-option label="中等" value="中等" />
            <el-option label="困难" value="困难" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增题目</el-button>
      </div>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="difficulty" label="难度" min-width="90">
          <template #default="{ row }">
            <el-tag :type="diffType(row.difficulty)" effect="light">{{ row.difficulty }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="知识点" min-width="120" show-overflow-tooltip />
        <el-table-column prop="languages" label="支持语言" min-width="140" show-overflow-tooltip />
        <el-table-column prop="timeLimit" label="时间(ms)" min-width="90" />
        <el-table-column prop="memoryLimit" label="内存(MB)" min-width="90" />
        <el-table-column prop="creatorName" label="创建人" min-width="100" />
        <el-table-column prop="status" label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button link type="warning" :icon="List" @click="openTestCase(row)">测试用例</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页（要求3） -->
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑题目' : '新增题目'" width="720px" top="6vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-select v-model="form.difficulty" style="width: 100%">
                <el-option label="简单" value="简单" /><el-option label="中等" value="中等" /><el-option label="困难" value="困难" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="知识点"><el-input v-model="form.tags" placeholder="如:数组,排序" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="支持语言"><el-input v-model="form.languages" placeholder="如:python,java,cpp" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="时间(ms)"><el-input-number v-model="form.timeLimit" :min="100" :step="100" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="内存(MB)"><el-input-number v-model="form.memoryLimit" :min="16" :step="16" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%"><el-option label="上架" :value="1" /><el-option label="下架" :value="0" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="题目描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="示例输入"><el-input v-model="form.sampleInput" type="textarea" :rows="3" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="示例输出"><el-input v-model="form.sampleOutput" type="textarea" :rows="3" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 测试用例管理弹窗 -->
    <el-dialog v-model="tcVisible" :title="'测试用例 - ' + tcProblem.title" width="780px" top="6vh">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="addTestCase">新增用例</el-button>
      </div>
      <el-table :data="tcList" border max-height="380">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="inputData" label="输入" min-width="180" show-overflow-tooltip />
        <el-table-column prop="expectedOutput" label="期望输出" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="delTestCase(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pagination-wrap"
        v-model:current-page="tcQuery.pageNum"
        :page-size="tcQuery.pageSize"
        :total="tcTotal"
        layout="total, prev, pager, next"
        @current-change="loadTestCase"
      />
    </el-dialog>

    <!-- 新增用例弹窗 -->
    <el-dialog v-model="tcAddVisible" title="新增测试用例" width="500px">
      <el-form :model="tcForm" label-width="90px">
        <el-form-item label="输入"><el-input v-model="tcForm.inputData" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="期望输出"><el-input v-model="tcForm.expectedOutput" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tcAddVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTestCase">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, List } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { problemPage, problemAdd, problemUpdate, problemDelete, testcasePage, testcaseAdd, testcaseDelete } from '../../api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, title: '', difficulty: '', status: '' })

const dialogVisible = ref(false)
const formRef = ref()
const defaultForm = () => ({ id: null, title: '', difficulty: '简单', tags: '', languages: 'python,java,cpp', timeLimit: 1000, memoryLimit: 128, status: 1, description: '', sampleInput: '', sampleOutput: '' })
const form = reactive(defaultForm())
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  description: [{ required: true, message: '请输入题目描述', trigger: 'blur' }]
}

function diffType(d) { return d === '简单' ? 'success' : d === '中等' ? 'warning' : 'danger' }

async function loadData() {
  loading.value = true
  try {
    const res = await problemPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.title = ''; query.difficulty = ''; query.status = ''; query.pageNum = 1
  loadData()
}

function openDialog(row) {
  Object.assign(form, defaultForm())
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) await problemUpdate(form)
  else await problemAdd(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除题目「${row.title}」吗？`, '提示', { type: 'warning' }).then(async () => {
    await problemDelete(row.id)
    ElMessage.success('删除成功')
    loadData()
  })
}

// 测试用例管理
const tcVisible = ref(false)
const tcProblem = ref({})
const tcList = ref([])
const tcTotal = ref(0)
const tcQuery = reactive({ pageNum: 1, pageSize: 5 })
const tcAddVisible = ref(false)
const tcForm = reactive({ inputData: '', expectedOutput: '' })

function openTestCase(row) {
  tcProblem.value = row
  tcQuery.pageNum = 1
  tcVisible.value = true
  loadTestCase()
}
async function loadTestCase() {
  const res = await testcasePage({ ...tcQuery, problemId: tcProblem.value.id })
  tcList.value = res.data.records
  tcTotal.value = res.data.total
}
function addTestCase() {
  Object.assign(tcForm, { inputData: '', expectedOutput: '' })
  tcAddVisible.value = true
}
async function saveTestCase() {
  await testcaseAdd({ ...tcForm, problemId: tcProblem.value.id })
  ElMessage.success('新增成功')
  tcAddVisible.value = false
  loadTestCase()
}
function delTestCase(row) {
  ElMessageBox.confirm('确定删除该用例吗？', '提示', { type: 'warning' }).then(async () => {
    await testcaseDelete(row.id)
    ElMessage.success('删除成功')
    loadTestCase()
  })
}

onMounted(loadData)
</script>
