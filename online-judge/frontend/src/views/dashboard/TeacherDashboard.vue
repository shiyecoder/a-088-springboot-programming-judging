<template>
  <div class="teacher-dash">
    <!-- 欢迎横幅 -->
    <div class="welcome-bar">
      <div class="welcome-text">
        <h2>{{ greeting }}，{{ userStore.user.realName || '老师' }} 👩‍🏫</h2>
        <p>教学工作台 · 管理题目、跟踪学生提交与判题数据</p>
      </div>
      <div class="quick-actions">
        <el-button type="primary" :icon="Plus" round @click="$router.push('/problem')">管理题目</el-button>
        <el-button :icon="Tickets" round @click="$router.push('/submission')">查看提交</el-button>
      </div>
    </div>

    <!-- 概览卡片 -->
    <div class="overview">
      <div class="stat-card" v-for="s in stats" :key="s.label">
        <div class="stat-icon" :style="{ background: s.bg }"><el-icon size="24"><component :is="s.icon" /></el-icon></div>
        <div class="stat-info">
          <div class="stat-num">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <div class="main-grid">
      <!-- 左侧图表 -->
      <div class="left-col">
        <div class="chart-card">
          <div class="chart-head"><span class="dot"></span>近 7 天提交趋势</div>
          <div ref="trendRef" class="chart h280"></div>
        </div>
        <div class="chart-row2">
          <div class="chart-card">
            <div class="chart-head"><span class="dot"></span>题目难度分布</div>
            <div ref="difficultyRef" class="chart h240"></div>
          </div>
          <div class="chart-card">
            <div class="chart-head"><span class="dot"></span>判题结果分布</div>
            <div ref="statusRef" class="chart h240"></div>
          </div>
        </div>
      </div>

      <!-- 右侧最新提交 -->
      <div class="right-col">
        <div class="list-card">
          <div class="chart-head"><span class="dot"></span>最新学生提交</div>
          <div class="sub-list">
            <div class="sub-item" v-for="s in recentSubs" :key="s.id">
              <el-avatar :size="34" class="sub-avatar">{{ (s.userName || '?').charAt(0) }}</el-avatar>
              <div class="sub-mid">
                <div class="sub-title">{{ s.userName }} · {{ s.problemTitle }}</div>
                <div class="sub-meta">{{ s.language }} · {{ $formatDate(s.createTime) }}</div>
              </div>
              <el-tag :type="statusType(s.status)" effect="light" size="small">{{ statusText(s.status) }}</el-tag>
            </div>
            <el-empty v-if="!recentSubs.length" description="暂无提交" :image-size="80" />
          </div>
          <div class="card-foot"><el-button link type="primary" @click="$router.push('/submission')">查看全部提交 →</el-button></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, markRaw } from 'vue'
import { Document, Promotion, CircleCheck, User, Plus, Tickets } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { dashboardStatistics, submissionPage } from '../../api'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const trendRef = ref(); const difficultyRef = ref(); const statusRef = ref()
const charts = []
const recentSubs = ref([])

const stats = ref([
  { label: '题目总数', value: 0, icon: markRaw(Document), bg: 'linear-gradient(135deg,#0ea5e9,#0284c7)' },
  { label: '提交总数', value: 0, icon: markRaw(Promotion), bg: 'linear-gradient(135deg,#14b8a6,#0d9488)' },
  { label: '平均通过率', value: '0%', icon: markRaw(CircleCheck), bg: 'linear-gradient(135deg,#6366f1,#4f46e5)' },
  { label: '学生人数', value: 0, icon: markRaw(User), bg: 'linear-gradient(135deg,#2563eb,#1d4ed8)' }
])

const now = new Date()
const greeting = (() => { const h = now.getHours(); return h < 6 ? '凌晨好' : h < 12 ? '早上好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好' })()

const BLUE = ['#2563eb', '#0ea5e9', '#14b8a6', '#6366f1', '#60a5fa', '#1e40af']

function statusType(s) { return s === 'AC' ? 'success' : s === 'CE' ? 'warning' : 'danger' }
function statusText(s) {
  const map = { AC: '答案正确', WA: '答案错误', CE: '编译错误', TLE: '超时', MLE: '内存超限', RE: '运行错误' }
  return map[s] || s
}

function initChart(el, option) { const c = echarts.init(el); c.setOption(option); charts.push(c) }

function pieOption(data) {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, left: 'center', icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#64748b' } },
    color: BLUE,
    series: [{ type: 'pie', radius: ['45%', '70%'], center: ['50%', '44%'], label: { show: false }, itemStyle: { borderColor: '#fff', borderWidth: 2 }, data }]
  }
}

async function load() {
  const res = await dashboardStatistics()
  const d = res.data
  stats.value[0].value = d.overview.problemCount
  stats.value[1].value = d.overview.submissionCount
  stats.value[2].value = d.overview.acRate + '%'
  const studentRole = (d.roleDist || []).find(r => r.name === '学生')
  stats.value[3].value = studentRole ? studentRole.value : 0

  // 最新提交
  try {
    const sr = await submissionPage({ pageNum: 1, pageSize: 8 })
    recentSubs.value = sr.data.records || []
  } catch (e) { recentSubs.value = [] }

  await nextTick()
  initChart(trendRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 24, top: 24, bottom: 28, containLabel: true },
    xAxis: { type: 'category', data: (d.submitTrend || []).map(i => i.name), boundaryGap: false, axisLine: { lineStyle: { color: '#e2e8f0' } }, axisLabel: { color: '#64748b' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#94a3b8' } },
    series: [{
      type: 'line', smooth: true, symbol: 'circle', symbolSize: 7, data: (d.submitTrend || []).map(i => i.value),
      lineStyle: { width: 3, color: '#2563eb' }, itemStyle: { color: '#2563eb', borderColor: '#fff', borderWidth: 2 },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(37,99,235,0.28)' }, { offset: 1, color: 'rgba(37,99,235,0.02)' }]) }
    }]
  })
  initChart(difficultyRef.value, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 36, right: 24, top: 20, bottom: 24, containLabel: true },
    xAxis: { type: 'category', data: (d.difficultyDist || []).map(i => i.name), axisLabel: { color: '#64748b' }, axisLine: { lineStyle: { color: '#e2e8f0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#94a3b8' } },
    series: [{
      type: 'bar', data: (d.difficultyDist || []).map(i => i.value), barWidth: '46%',
      itemStyle: { borderRadius: [6, 6, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#60a5fa' }, { offset: 1, color: '#2563eb' }]) }
    }]
  })
  initChart(statusRef.value, pieOption(d.statusDist || []))
  nextTick(() => setTimeout(resize, 80))
}

function resize() { charts.forEach(c => c.resize()) }

onMounted(() => { load(); window.addEventListener('resize', resize) })
onBeforeUnmount(() => { window.removeEventListener('resize', resize); charts.forEach(c => c.dispose()) })
</script>

<style scoped>
.teacher-dash { display: flex; flex-direction: column; gap: 16px; }
.welcome-bar {
  background: linear-gradient(120deg, #0d9488, #0ea5e9 60%, #2563eb);
  border-radius: 14px; padding: 22px 28px; color: #fff;
  display: flex; justify-content: space-between; align-items: center;
  box-shadow: 0 10px 26px rgba(13, 148, 136, 0.25);
}
.welcome-text h2 { margin: 0 0 6px; font-size: 22px; font-weight: 700; }
.welcome-text p { margin: 0; font-size: 13px; color: rgba(255, 255, 255, 0.85); }
.quick-actions :deep(.el-button) { font-weight: 500; }

.overview { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.stat-card {
  background: #fff; border-radius: 12px; padding: 20px; display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.05); transition: transform .2s, box-shadow .2s;
}
.stat-card:hover { transform: translateY(-3px); box-shadow: 0 8px 22px rgba(15, 23, 42, 0.1); }
.stat-icon { width: 54px; height: 54px; border-radius: 14px; display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.stat-num { font-size: 28px; font-weight: 700; color: #0f172a; line-height: 1.1; }
.stat-label { font-size: 13px; color: #64748b; margin-top: 5px; }

.main-grid { display: grid; grid-template-columns: 1.6fr 1fr; gap: 16px; align-items: start; }
.left-col { display: flex; flex-direction: column; gap: 16px; }
.chart-row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.chart-card, .list-card { background: #fff; border-radius: 12px; padding: 16px 18px; box-shadow: 0 2px 10px rgba(15, 23, 42, 0.05); }
.chart-head { font-size: 14px; font-weight: 600; color: #1e293b; margin-bottom: 6px; display: flex; align-items: center; gap: 8px; }
.dot { width: 8px; height: 8px; border-radius: 3px; background: #2563eb; }
.chart { width: 100%; }
.h280 { height: 280px; }
.h240 { height: 240px; }

.sub-list { margin-top: 10px; min-height: 360px; }
.sub-item { display: flex; align-items: center; gap: 12px; padding: 10px 6px; border-bottom: 1px solid #f1f5f9; }
.sub-item:last-child { border-bottom: none; }
.sub-avatar { background: #2563eb; color: #fff; font-size: 14px; flex-shrink: 0; }
.sub-mid { flex: 1; min-width: 0; }
.sub-title { font-size: 13px; color: #1e293b; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sub-meta { font-size: 12px; color: #94a3b8; margin-top: 2px; }
.card-foot { text-align: center; margin-top: 8px; padding-top: 8px; border-top: 1px solid #f1f5f9; }

@media (max-width: 1100px) {
  .main-grid { grid-template-columns: 1fr; }
  .overview { grid-template-columns: repeat(2, 1fr); }
}
</style>
