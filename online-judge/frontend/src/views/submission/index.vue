<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="答案正确" value="AC" /><el-option label="答案错误" value="WA" />
            <el-option label="编译错误" value="CE" /><el-option label="运行超时" value="TLE" />
            <el-option label="运行错误" value="RE" />
          </el-select>
        </el-form-item>
        <el-form-item label="语言">
          <el-select v-model="query.language" placeholder="全部" clearable>
            <el-option label="Python" value="python" /><el-option label="Java" value="java" />
            <el-option label="C++" value="cpp" /><el-option label="C" value="c" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column v-if="!isStudent" prop="userName" label="提交人" min-width="110" />
        <el-table-column prop="problemTitle" label="题目" min-width="170" show-overflow-tooltip />
        <el-table-column prop="language" label="语言" min-width="90" />
        <el-table-column prop="status" label="结果" min-width="110">
          <template #default="{ row }"><el-tag :type="statusType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="score" label="得分" min-width="80" />
        <el-table-column prop="timeUsed" label="耗时(ms)" min-width="100" />
        <el-table-column prop="createTime" label="提交时间" min-width="160">
          <template #default="{ row }">{{ $formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="viewDetail(row)">查看</el-button>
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

    <el-dialog v-model="detailVisible" title="提交详情" width="700px" top="6vh">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="题目">{{ detail.submission?.problemTitle }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ detail.submission?.userName }}</el-descriptions-item>
        <el-descriptions-item label="语言">{{ detail.submission?.language }}</el-descriptions-item>
        <el-descriptions-item label="结果">
          <el-tag :type="statusType(detail.submission?.status)" effect="light">{{ statusText(detail.submission?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="得分">{{ detail.submission?.score }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.submission?.timeUsed }} ms</el-descriptions-item>
      </el-descriptions>
      <h4>提交代码</h4>
      <pre class="code-box">{{ detail.submission?.code }}</pre>
      <template v-if="detail.log">
        <h4>判题日志</h4>
        <pre class="log-box">{{ detail.log.errorDetail || detail.log.compileInfo || detail.log.runInfo || '无' }}</pre>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Refresh, View } from '@element-plus/icons-vue'
import { submissionPage, submissionMy, submissionDetail } from '../../api'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isStudent = computed(() => userStore.role === 'student')

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, status: '', language: '' })

const detailVisible = ref(false)
const detail = ref({})

function statusType(s) { return s === 'AC' ? 'success' : s === 'CE' ? 'warning' : s === 'pending' || s === 'judging' ? 'info' : 'danger' }
function statusText(s) {
  const map = { AC: '答案正确', WA: '答案错误', CE: '编译错误', TLE: '超时', MLE: '内存超限', RE: '运行错误', pending: '等待中', judging: '判题中' }
  return map[s] || s
}

async function loadData() {
  loading.value = true
  try {
    const api = isStudent.value ? submissionMy : submissionPage
    const res = await api(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
function resetQuery() { query.status = ''; query.language = ''; query.pageNum = 1; loadData() }

async function viewDetail(row) {
  const res = await submissionDetail(row.id)
  detail.value = res.data
  detailVisible.value = true
}

onMounted(loadData)
</script>

<style scoped>
.code-box, .log-box {
  background: #1e293b; color: #e2e8f0; padding: 14px; border-radius: 6px;
  font-family: 'Consolas', monospace; font-size: 13px; white-space: pre-wrap; max-height: 240px; overflow-y: auto;
}
.log-box { background: #fef2f2; color: #b91c1c; }
h4 { color: #1e293b; }
</style>
