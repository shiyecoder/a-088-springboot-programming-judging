<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="标题">
          <el-input v-model="query.title" placeholder="题目标题" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="query.difficulty" placeholder="全部" clearable>
            <el-option label="简单" value="简单" /><el-option label="中等" value="中等" /><el-option label="困难" value="困难" />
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
        <el-table-column prop="title" label="题目标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="difficulty" label="难度" min-width="90">
          <template #default="{ row }"><el-tag :type="diffType(row.difficulty)" effect="light">{{ row.difficulty }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="tags" label="知识点" min-width="140" show-overflow-tooltip />
        <el-table-column prop="languages" label="支持语言" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" min-width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" :icon="EditPen" @click="goCoding(row)">开始答题</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh, EditPen } from '@element-plus/icons-vue'
import { problemPage } from '../../api'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, title: '', difficulty: '', status: 1 })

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
function resetQuery() { query.title = ''; query.difficulty = ''; query.pageNum = 1; loadData() }
function goCoding(row) { router.push('/coding/' + row.id) }

onMounted(loadData)
</script>
