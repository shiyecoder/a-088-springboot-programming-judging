<template>
  <div class="admin-dash">
    <!-- 欢迎横幅 -->
    <div class="welcome-bar">
      <div class="welcome-text">
        <h2>{{ greeting }}，{{ userStore.user.realName || '管理员' }} 👋</h2>
        <p>欢迎使用在线编程与自动判题系统 · 平台运行数据总览</p>
      </div>
      <div class="welcome-date">
        <div class="date-day">{{ today }}</div>
        <div class="date-week">{{ week }}</div>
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
        <div class="stat-trend" :class="s.trendClass">{{ s.trend }}</div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-grid">
      <div class="chart-card span-2">
        <div class="chart-head"><span class="dot"></span>近 7 天提交趋势</div>
        <div ref="trendRef" class="chart h300"></div>
      </div>
      <div class="chart-card">
        <div class="chart-head"><span class="dot"></span>判题结果分布</div>
        <div ref="statusRef" class="chart h300"></div>
      </div>
    </div>

    <div class="chart-grid four">
      <div class="chart-card">
        <div class="chart-head"><span class="dot"></span>题目难度分布</div>
        <div ref="difficultyRef" class="chart h260"></div>
      </div>
      <div class="chart-card">
        <div class="chart-head"><span class="dot"></span>编程语言占比</div>
        <div ref="languageRef" class="chart h260"></div>
      </div>
      <div class="chart-card">
        <div class="chart-head"><span class="dot"></span>用户角色分布</div>
        <div ref="roleRef" class="chart h260"></div>
      </div>
      <div class="chart-card">
        <div class="chart-head"><span class="dot"></span>活跃用户排行</div>
        <div ref="activeRef" class="chart h260"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, markRaw } from 'vue'
import { User, Document, Promotion, CircleCheck } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { dashboardStatistics } from '../../api'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const trendRef = ref(); const statusRef = ref(); const difficultyRef = ref()
const languageRef = ref(); const roleRef = ref(); const activeRef = ref()
const charts = []

const stats = ref([
  { label: '用户总数', value: 0, icon: markRaw(User), bg: 'linear-gradient(135deg,#2563eb,#1d4ed8)', trend: '总注册', trendClass: 'gray' },
  { label: '题目总数', value: 0, icon: markRaw(Document), bg: 'linear-gradient(135deg,#0ea5e9,#0284c7)', trend: '题库', trendClass: 'gray' },
  { label: '提交总数', value: 0, icon: markRaw(Promotion), bg: 'linear-gradient(135deg,#14b8a6,#0d9488)', trend: '累计', trendClass: 'gray' },
  { label: '平均通过率', value: '0%', icon: markRaw(CircleCheck), bg: 'linear-gradient(135deg,#6366f1,#4f46e5)', trend: 'AC率', trendClass: 'green' }
])

const now = new Date()
const greeting = (() => { const h = now.getHours(); return h < 6 ? '凌晨好' : h < 12 ? '早上好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好' })()
const today = now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
const week = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][now.getDay()]

const BLUE = ['#2563eb', '#0ea5e9', '#14b8a6', '#6366f1', '#60a5fa', '#1e40af', '#0284c7', '#22d3ee']

function initChart(el, option) { const c = echarts.init(el); c.setOption(option); charts.push(c) }

function pieOption(data, donut = true) {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, left: 'center', icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11, color: '#64748b' } },
    color: BLUE,
    series: [{
      type: 'pie', radius: donut ? ['45%', '70%'] : '70%', center: ['50%', '44%'],
      avoidLabelOverlap: true, label: { show: false }, labelLine: { show: false },
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      data
    }]
  }
}

function barOption(data, horizontal = false) {
  const names = data.map(d => d.name)
  const values = data.map(d => d.value)
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: horizontal ? 76 : 36, right: 24, top: 20, bottom: 24, containLabel: !horizontal },
    xAxis: horizontal
      ? { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#94a3b8' } }
      : { type: 'category', data: names, axisLabel: { fontSize: 11, color: '#64748b' }, axisLine: { lineStyle: { color: '#e2e8f0' } } },
    yAxis: horizontal
      ? { type: 'category', data: names, axisLabel: { fontSize: 11, color: '#64748b' }, axisLine: { show: false }, axisTick: { show: false } }
      : { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#94a3b8' } },
    series: [{
      type: 'bar', data: values, barWidth: horizontal ? '55%' : '46%',
      itemStyle: {
        borderRadius: horizontal ? [0, 6, 6, 0] : [6, 6, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, horizontal ? 1 : 0, horizontal ? 0 : 1, [
          { offset: 0, color: '#60a5fa' }, { offset: 1, color: '#2563eb' }
        ])
      }
    }]
  }
}

async function load() {
  const res = await dashboardStatistics()
  const d = res.data
  stats.value[0].value = d.overview.userCount
  stats.value[1].value = d.overview.problemCount
  stats.value[2].value = d.overview.submissionCount
  stats.value[3].value = d.overview.acRate + '%'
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
  initChart(statusRef.value, pieOption(d.statusDist || []))
  initChart(difficultyRef.value, barOption(d.difficultyDist || []))
  initChart(languageRef.value, pieOption(d.languageDist || []))
  initChart(roleRef.value, pieOption(d.roleDist || []))
  initChart(activeRef.value, barOption(d.activeUsers || [], true))

  nextTick(() => setTimeout(resize, 80))
}

function resize() { charts.forEach(c => c.resize()) }

onMounted(() => { load(); window.addEventListener('resize', resize) })
onBeforeUnmount(() => { window.removeEventListener('resize', resize); charts.forEach(c => c.dispose()) })
</script>

<style scoped>
.admin-dash { display: flex; flex-direction: column; gap: 16px; }

/* 欢迎横幅 */
.welcome-bar {
  background: linear-gradient(120deg, #1e3a8a, #2563eb 55%, #0ea5e9);
  border-radius: 14px; padding: 22px 28px; color: #fff;
  display: flex; justify-content: space-between; align-items: center;
  box-shadow: 0 10px 26px rgba(37, 99, 235, 0.28);
}
.welcome-text h2 { margin: 0 0 6px; font-size: 22px; font-weight: 700; }
.welcome-text p { margin: 0; font-size: 13px; color: rgba(255, 255, 255, 0.82); }
.welcome-date { text-align: right; }
.date-day { font-size: 18px; font-weight: 600; }
.date-week { font-size: 13px; color: rgba(255, 255, 255, 0.8); margin-top: 2px; }

/* 概览卡片 */
.overview { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.stat-card {
  background: #fff; border-radius: 12px; padding: 20px; display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.05); position: relative; transition: transform .2s, box-shadow .2s;
}
.stat-card:hover { transform: translateY(-3px); box-shadow: 0 8px 22px rgba(15, 23, 42, 0.1); }
.stat-icon { width: 54px; height: 54px; border-radius: 14px; display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.stat-num { font-size: 28px; font-weight: 700; color: #0f172a; line-height: 1.1; }
.stat-label { font-size: 13px; color: #64748b; margin-top: 5px; }
.stat-trend { position: absolute; top: 16px; right: 16px; font-size: 11px; padding: 2px 8px; border-radius: 10px; background: #f1f5f9; color: #64748b; }
.stat-trend.green { background: #dcfce7; color: #16a34a; }

/* 图表网格 */
.chart-grid { display: grid; grid-template-columns: 2fr 1fr; gap: 16px; }
.chart-grid.four { grid-template-columns: repeat(4, 1fr); }
.span-2 { grid-column: auto; }
.chart-card { background: #fff; border-radius: 12px; padding: 16px 18px; box-shadow: 0 2px 10px rgba(15, 23, 42, 0.05); }
.chart-head { font-size: 14px; font-weight: 600; color: #1e293b; margin-bottom: 6px; display: flex; align-items: center; gap: 8px; }
.dot { width: 8px; height: 8px; border-radius: 3px; background: #2563eb; }
.chart { width: 100%; }
.h300 { height: 300px; }
.h260 { height: 260px; }

@media (max-width: 1200px) {
  .chart-grid, .chart-grid.four { grid-template-columns: repeat(2, 1fr); }
  .overview { grid-template-columns: repeat(2, 1fr); }
}
</style>
