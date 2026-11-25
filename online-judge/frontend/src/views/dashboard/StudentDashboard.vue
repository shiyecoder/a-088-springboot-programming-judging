<template>
  <div class="portal">
    <!-- 顶部 Hero -->
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-tag">在线编程 · 自动判题平台</div>
        <h1>{{ greeting }}，{{ userStore.user.realName || '同学' }}！<br/>开始今天的编程练习吧</h1>
        <p>支持 Java / Python / C++ 多语言在线评测，提交即时获得判题反馈</p>
        <div class="hero-search">
          <el-input v-model="keyword" placeholder="搜索题目名称、知识点…" size="large" @keyup.enter="goSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" @click="goSearch">开始刷题</el-button>
        </div>
        <div class="hero-stats">
          <div class="hstat"><b>{{ stat.total }}</b><span>我的提交</span></div>
          <div class="hstat"><b>{{ stat.solved }}</b><span>已解决</span></div>
          <div class="hstat"><b>{{ stat.acRate }}%</b><span>通过率</span></div>
          <div class="hstat"><b>{{ stat.problemCount }}</b><span>题库题目</span></div>
        </div>
      </div>
      <div class="hero-illus">
        <div class="code-card">
          <div class="cc-dots"><i></i><i></i><i></i></div>
          <pre>def solve():
    a, b = map(int, input().split())
    print(a + b)   <span class="ok">✓ AC</span></pre>
        </div>
      </div>
    </section>

    <!-- 快捷入口 -->
    <section class="entries">
      <div class="entry-card" v-for="e in entries" :key="e.title" :style="{ background: e.bg }" @click="$router.push(e.path)">
        <el-icon size="28"><component :is="e.icon" /></el-icon>
        <div class="entry-text"><div class="entry-title">{{ e.title }}</div><div class="entry-desc">{{ e.desc }}</div></div>
      </div>
    </section>

    <div class="content-grid">
      <!-- 精选题目 -->
      <section class="panel">
        <div class="panel-head">
          <h3>📚 精选题目</h3>
          <el-button link type="primary" @click="$router.push('/coding')">更多题目 →</el-button>
        </div>
        <div class="problem-grid">
          <div class="problem-card" v-for="p in problems" :key="p.id" @click="$router.push('/coding/' + p.id)">
            <div class="pc-top">
              <span class="pc-title">{{ p.title }}</span>
              <el-tag :type="diffType(p.difficulty)" effect="light" size="small">{{ p.difficulty }}</el-tag>
            </div>
            <div class="pc-tags">
              <el-tag v-for="t in tagList(p.tags)" :key="t" size="small" type="info" effect="plain">{{ t }}</el-tag>
            </div>
            <div class="pc-foot">
              <span class="pc-lang">{{ p.languages }}</span>
              <el-button type="primary" size="small" round>开始答题</el-button>
            </div>
          </div>
          <el-empty v-if="!problems.length" description="暂无题目" :image-size="80" />
        </div>
      </section>

      <!-- 右侧 -->
      <aside class="side">
        <section class="panel">
          <div class="panel-head"><h3>🕒 我的最近提交</h3></div>
          <div class="my-subs">
            <div class="my-sub" v-for="s in mySubs" :key="s.id" @click="$router.push('/submission')">
              <div class="ms-status" :class="s.status === 'AC' ? 'ac' : 'no'"></div>
              <div class="ms-mid">
                <div class="ms-title">{{ s.problemTitle }}</div>
                <div class="ms-meta">{{ s.language }} · {{ $formatDate(s.createTime) }}</div>
              </div>
              <el-tag :type="statusType(s.status)" effect="light" size="small">{{ statusText(s.status) }}</el-tag>
            </div>
            <el-empty v-if="!mySubs.length" description="还没有提交记录" :image-size="70" />
          </div>
        </section>

        <section class="panel">
          <div class="panel-head"><h3>🏷️ 知识点</h3></div>
          <div class="tag-cloud">
            <span class="cloud-tag" v-for="(t, i) in hotTags" :key="t" :style="{ background: cloudColors[i % cloudColors.length] }" @click="searchTag(t)">{{ t }}</span>
          </div>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import { Search, EditPen, Tickets, Trophy, Reading } from '@element-plus/icons-vue'
import { problemPage, submissionMy, dashboardStatistics } from '../../api'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')
const problems = ref([])
const mySubs = ref([])
const stat = ref({ total: 0, solved: 0, acRate: 0, problemCount: 0 })
const hotTags = ref([])

const now = new Date()
const greeting = (() => { const h = now.getHours(); return h < 6 ? '凌晨好' : h < 12 ? '早上好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好' })()

const entries = [
  { title: '在线编程', desc: '挑选题目开始答题', icon: markRaw(EditPen), bg: 'linear-gradient(135deg,#2563eb,#1d4ed8)', path: '/coding' },
  { title: '提交记录', desc: '查看历史判题结果', icon: markRaw(Tickets), bg: 'linear-gradient(135deg,#0ea5e9,#0284c7)', path: '/submission' },
  { title: '我的成绩', desc: '追踪解题进度', icon: markRaw(Trophy), bg: 'linear-gradient(135deg,#14b8a6,#0d9488)', path: '/submission' },
  { title: '个人中心', desc: '完善个人资料', icon: markRaw(Reading), bg: 'linear-gradient(135deg,#6366f1,#4f46e5)', path: '/profile' }
]
const cloudColors = ['#2563eb', '#0ea5e9', '#14b8a6', '#6366f1', '#0284c7', '#0d9488', '#1e40af']

function diffType(d) { return d === '简单' ? 'success' : d === '中等' ? 'warning' : 'danger' }
function tagList(t) { return (t || '').split(/[,，]/).filter(Boolean).slice(0, 3) }
function statusType(s) { return s === 'AC' ? 'success' : s === 'CE' ? 'warning' : 'danger' }
function statusText(s) {
  const map = { AC: '答案正确', WA: '答案错误', CE: '编译错误', TLE: '超时', MLE: '内存超限', RE: '运行错误' }
  return map[s] || s
}
function goSearch() { router.push({ path: '/coding', query: keyword.value ? { kw: keyword.value } : {} }) }
function searchTag(t) { router.push({ path: '/coding', query: { kw: t } }) }

async function load() {
  // 题库
  const pr = await problemPage({ pageNum: 1, pageSize: 6, status: 1 })
  problems.value = pr.data.records || []
  // 知识点标签聚合
  const tagSet = new Set()
  ;(pr.data.records || []).forEach(p => tagList(p.tags).forEach(t => tagSet.add(t)))
  hotTags.value = Array.from(tagSet).slice(0, 12)

  // 我的提交
  try {
    const sr = await submissionMy({ pageNum: 1, pageSize: 50 })
    const records = sr.data.records || []
    mySubs.value = records.slice(0, 6)
    stat.value.total = sr.data.total ?? records.length
    const acSet = new Set(records.filter(r => r.status === 'AC').map(r => r.problemId))
    stat.value.solved = acSet.size
    const acCount = records.filter(r => r.status === 'AC').length
    stat.value.acRate = records.length ? Math.round(acCount * 1000 / records.length) / 10 : 0
  } catch (e) { mySubs.value = [] }

  // 题库总数
  try { const d = await dashboardStatistics(); stat.value.problemCount = d.data.overview.problemCount } catch (e) {}
}

onMounted(load)
</script>

<style scoped>
.portal { display: flex; flex-direction: column; gap: 18px; }

/* Hero */
.hero {
  position: relative; border-radius: 18px; overflow: hidden;
  background: linear-gradient(120deg, #1e3a8a 0%, #2563eb 50%, #0ea5e9 100%);
  color: #fff; padding: 40px 44px; display: flex; justify-content: space-between; align-items: center;
  box-shadow: 0 14px 36px rgba(37, 99, 235, 0.3);
}
.hero::after { content: ''; position: absolute; right: -80px; top: -80px; width: 320px; height: 320px; background: radial-gradient(circle, rgba(255,255,255,0.16), transparent 70%); }
.hero-inner { position: relative; z-index: 2; max-width: 620px; }
.hero-tag { display: inline-block; background: rgba(255,255,255,0.18); padding: 5px 14px; border-radius: 20px; font-size: 12px; margin-bottom: 16px; }
.hero h1 { font-size: 30px; line-height: 1.35; margin: 0 0 12px; font-weight: 700; }
.hero-inner > p { margin: 0 0 22px; font-size: 14px; color: rgba(255,255,255,0.88); }
.hero-search { display: flex; gap: 10px; max-width: 520px; }
.hero-search :deep(.el-input__wrapper) { border-radius: 10px; }
.hero-stats { display: flex; gap: 36px; margin-top: 26px; }
.hstat b { font-size: 26px; font-weight: 700; display: block; }
.hstat span { font-size: 12px; color: rgba(255,255,255,0.82); }
.hero-illus { position: relative; z-index: 2; }
.code-card { background: rgba(15, 23, 42, 0.55); border: 1px solid rgba(255,255,255,0.18); border-radius: 12px; padding: 16px 18px; width: 300px; backdrop-filter: blur(4px); }
.cc-dots { display: flex; gap: 6px; margin-bottom: 10px; }
.cc-dots i { width: 10px; height: 10px; border-radius: 50%; }
.cc-dots i:nth-child(1) { background: #f87171; } .cc-dots i:nth-child(2) { background: #fbbf24; } .cc-dots i:nth-child(3) { background: #34d399; }
.code-card pre { margin: 0; font-family: 'Consolas', monospace; font-size: 13px; line-height: 1.7; color: #cbd5e1; white-space: pre-wrap; }
.code-card .ok { color: #34d399; font-weight: 700; }

/* 快捷入口 */
.entries { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.entry-card { border-radius: 14px; padding: 20px; color: #fff; display: flex; align-items: center; gap: 14px; cursor: pointer; transition: transform .2s, box-shadow .2s; box-shadow: 0 6px 18px rgba(15,23,42,0.12); }
.entry-card:hover { transform: translateY(-4px); box-shadow: 0 12px 26px rgba(15,23,42,0.2); }
.entry-title { font-size: 16px; font-weight: 700; }
.entry-desc { font-size: 12px; color: rgba(255,255,255,0.85); margin-top: 3px; }

/* 内容区 */
.content-grid { display: grid; grid-template-columns: 1.7fr 1fr; gap: 16px; align-items: start; }
.panel { background: #fff; border-radius: 14px; padding: 18px 20px; box-shadow: 0 2px 10px rgba(15,23,42,0.05); }
.panel + .panel { margin-top: 16px; }
.panel-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.panel-head h3 { margin: 0; font-size: 16px; color: #1e293b; }

.problem-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.problem-card { border: 1px solid #eef2f7; border-radius: 12px; padding: 16px; cursor: pointer; transition: all .2s; display: flex; flex-direction: column; gap: 10px; }
.problem-card:hover { border-color: #bfdbfe; box-shadow: 0 8px 20px rgba(37,99,235,0.12); transform: translateY(-3px); }
.pc-top { display: flex; justify-content: space-between; align-items: flex-start; gap: 8px; }
.pc-title { font-size: 15px; font-weight: 600; color: #1e293b; }
.pc-tags { display: flex; gap: 6px; flex-wrap: wrap; min-height: 24px; }
.pc-foot { display: flex; justify-content: space-between; align-items: center; }
.pc-lang { font-size: 12px; color: #94a3b8; }

.side { display: flex; flex-direction: column; }
.my-subs { display: flex; flex-direction: column; }
.my-sub { display: flex; align-items: center; gap: 12px; padding: 11px 4px; border-bottom: 1px solid #f1f5f9; cursor: pointer; }
.my-sub:last-child { border-bottom: none; }
.ms-status { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.ms-status.ac { background: #16a34a; } .ms-status.no { background: #f59e0b; }
.ms-mid { flex: 1; min-width: 0; }
.ms-title { font-size: 13px; color: #1e293b; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.ms-meta { font-size: 12px; color: #94a3b8; margin-top: 2px; }

.tag-cloud { display: flex; flex-wrap: wrap; gap: 8px; }
.cloud-tag { color: #fff; padding: 5px 14px; border-radius: 16px; font-size: 13px; cursor: pointer; transition: opacity .2s; }
.cloud-tag:hover { opacity: 0.82; }

@media (max-width: 1100px) {
  .content-grid { grid-template-columns: 1fr; }
  .entries { grid-template-columns: repeat(2, 1fr); }
  .hero-illus { display: none; }
}
</style>
