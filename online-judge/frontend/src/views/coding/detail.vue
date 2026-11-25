<template>
  <div class="coding-detail">
    <div class="coding-body">
      <!-- 左侧题目描述 -->
      <div class="problem-panel">
        <div class="panel-header">
          <el-button link :icon="ArrowLeft" @click="$router.back()">返回</el-button>
        </div>
        <div class="problem-content">
          <h2>{{ problem.title }}
            <el-tag :type="diffType(problem.difficulty)" effect="light" size="small">{{ problem.difficulty }}</el-tag>
          </h2>
          <div class="limits">
            <span>时间限制：{{ problem.timeLimit }} ms</span>
            <span>内存限制：{{ problem.memoryLimit }} MB</span>
          </div>
          <el-divider />
          <h4>题目描述</h4>
          <p class="desc">{{ problem.description }}</p>
          <h4>示例输入</h4>
          <pre class="sample">{{ problem.sampleInput || '无' }}</pre>
          <h4>示例输出</h4>
          <pre class="sample">{{ problem.sampleOutput || '无' }}</pre>
        </div>
      </div>

      <!-- 右侧代码编辑 -->
      <div class="code-panel">
        <div class="code-header">
          <el-select v-model="language" style="width: 140px">
            <el-option v-for="l in langOptions" :key="l.value" :label="l.label" :value="l.value" />
          </el-select>
        <el-button type="primary" :icon="VideoPlay" :loading="submitting" @click="handleSubmit">提交判题</el-button>
        </div>
        <div class="code-editor">
          <Codemirror
            v-model="code"
            :extensions="extensions"
            :style="{ height: '100%' }"
            :indent-with-tab="true"
            :tab-size="4"
            placeholder="在此编写你的代码..."
          />
        </div>
        <!-- 判题结果 -->
        <div v-if="result" class="result-panel">
          <div class="result-head">
            <el-tag :type="statusType(result.status)" size="large" effect="dark">{{ statusText(result.status) }}</el-tag>
            <span>得分：{{ result.score ?? 0 }}</span>
            <span>耗时：{{ result.timeUsed ?? 0 }} ms</span>
          </div>
          <pre v-if="resultLog" class="result-log">{{ resultLog }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, VideoPlay } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { Codemirror } from 'vue-codemirror'
import { python } from '@codemirror/lang-python'
import { java } from '@codemirror/lang-java'
import { cpp } from '@codemirror/lang-cpp'
import { oneDark } from '@codemirror/theme-one-dark'
import { problemGet, submit, submissionDetail } from '../../api'

const route = useRoute()
const problem = ref({})
const language = ref('python')
const code = ref('')
const submitting = ref(false)
const result = ref(null)
const resultLog = ref('')

const langOptions = [
  { label: 'Python', value: 'python' },
  { label: 'Java', value: 'java' },
  { label: 'C++', value: 'cpp' },
  { label: 'C', value: 'c' }
]

const langExtension = {
  python: python(),
  java: java(),
  cpp: cpp(),
  c: cpp()
}
const extensions = computed(() => [langExtension[language.value] || python(), oneDark])

const templates = {
  python: '# 请编写你的代码\n',
  java: 'public class Main {\n    public static void main(String[] args) {\n        \n    }\n}\n',
  cpp: '#include <iostream>\nusing namespace std;\n\nint main() {\n    \n    return 0;\n}\n',
  c: '#include <stdio.h>\n\nint main() {\n    \n    return 0;\n}\n'
}

function diffType(d) { return d === '简单' ? 'success' : d === '中等' ? 'warning' : 'danger' }
function statusType(s) { return s === 'AC' ? 'success' : s === 'CE' ? 'warning' : 'danger' }
function statusText(s) {
  const map = { AC: '答案正确', WA: '答案错误', CE: '编译错误', TLE: '超时', MLE: '内存超限', RE: '运行错误', pending: '等待中', judging: '判题中' }
  return map[s] || s
}

async function loadProblem() {
  const res = await problemGet(route.params.id)
  problem.value = res.data
  code.value = templates[language.value]
}

// 切换语言时，若当前仍是模板代码则同步切换为对应语言模板
watch(language, (val, old) => {
  if (!code.value.trim() || code.value === templates[old]) {
    code.value = templates[val]
  }
})

async function handleSubmit() {
  if (!code.value.trim()) { ElMessage.warning('请先编写代码'); return }
  submitting.value = true
  result.value = null
  resultLog.value = ''
  try {
    const res = await submit({ problemId: Number(route.params.id), language: language.value, code: code.value })
    const sid = res.data
    ElMessage.success('提交成功，正在判题...')
    // 轮询判题结果
    await pollResult(sid)
  } finally {
    submitting.value = false
  }
}

async function pollResult(sid) {
  for (let i = 0; i < 30; i++) {
    await new Promise(r => setTimeout(r, 1000))
    const res = await submissionDetail(sid)
    const sub = res.data.submission
    if (sub.status !== 'pending' && sub.status !== 'judging') {
      result.value = sub
      resultLog.value = res.data.log ? (res.data.log.errorDetail || res.data.log.compileInfo || res.data.log.runInfo || '') : ''
      return
    }
  }
  ElMessage.warning('判题超时，请稍后到提交记录查看')
}

onMounted(loadProblem)
</script>

<style scoped>
.coding-detail { height: calc(100vh - 60px); padding: 16px; }
.coding-body { display: flex; gap: 16px; height: 100%; }
.problem-panel, .code-panel {
  flex: 1; background: #fff; border-radius: 8px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  display: flex; flex-direction: column; overflow: hidden;
}
.panel-header { padding: 10px 16px; border-bottom: 1px solid #eef0f3; }
.problem-content { padding: 0 20px 20px; overflow-y: auto; }
.problem-content h2 { display: flex; align-items: center; gap: 10px; color: #1e293b; }
.limits { display: flex; gap: 20px; color: #64748b; font-size: 13px; }
.desc { line-height: 1.7; color: #334155; white-space: pre-wrap; }
.sample { background: #f1f5f9; padding: 12px; border-radius: 6px; font-size: 13px; white-space: pre-wrap; }
.code-header { padding: 12px 16px; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #eef0f3; }
.code-editor { flex: 1; overflow: hidden; }
.code-editor :deep(.cm-editor) { height: 100%; font-size: 14px; }
.code-editor :deep(.cm-scroller) { font-family: 'Consolas', 'Monaco', monospace; line-height: 1.6; }
.code-editor :deep(.cm-editor.cm-focused) { outline: none; }
.result-panel { border-top: 1px solid #eef0f3; padding: 14px 16px; max-height: 200px; overflow-y: auto; }
.result-head { display: flex; align-items: center; gap: 18px; color: #475569; }
.result-log { background: #fef2f2; color: #b91c1c; padding: 10px; border-radius: 6px; margin-top: 10px; font-size: 13px; white-space: pre-wrap; }
</style>
