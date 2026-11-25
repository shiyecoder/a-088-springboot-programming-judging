<template>
  <div class="auth-wrap">
    <!-- 左侧品牌展示区 -->
    <div class="auth-brand" :style="brandStyle">
      <div class="brand-top">
        <el-icon size="26"><Monitor /></el-icon>
        <span>在线编程与自动判题系统</span>
      </div>
      <div class="brand-center">
        <h1>加入我们<br/>开启编程之旅</h1>
        <p>创建账号，随时随地练习与提交你的代码</p>
        <ul class="brand-feats">
          <li><el-icon><Cpu /></el-icon> 支持 Java / Python / C++ 在线评测</li>
          <li><el-icon><DataLine /></el-icon> 毫秒级判题，自动比对测试用例</li>
          <li><el-icon><TrendCharts /></el-icon> 提交统计与成绩可视化分析</li>
        </ul>
      </div>
      <div class="brand-foot">© 2025 Online Judge System</div>
    </div>

    <!-- 右侧表单区 -->
    <div class="auth-form-side">
      <div class="form-box">
        <div class="form-head">
          <h2>创建账号</h2>
          <p>填写以下信息完成注册</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @submit.prevent>
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="realName">
            <el-input v-model="form.realName" placeholder="真实姓名" :prefix-icon="Avatar" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码（至少6位）" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="confirm">
            <el-input v-model="form.confirm" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password @keyup.enter="handleRegister" />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
        </el-form>

        <div class="form-foot">
          <span>已有账号？</span>
          <router-link to="/login">返回登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Avatar, Monitor, Cpu, DataLine, TrendCharts } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '../../api'
import bg from '../../assets/login-bg.svg'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = ref({ username: '', realName: '', password: '', confirm: '' })
const brandStyle = { backgroundImage: `url(${bg})` }
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirm: [{
    required: true,
    validator: (r, v, cb) => v === form.value.password ? cb() : cb(new Error('两次密码不一致')),
    trigger: 'blur'
  }]
}

async function handleRegister() {
  await formRef.value.validate()
  loading.value = true
  try {
    await register({ username: form.value.username, realName: form.value.realName, password: form.value.password })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-wrap {
  min-height: 100vh;
  width: 100%;
  display: flex;
  background: #f4f7fb;
}
.auth-brand {
  flex: 1.1;
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 48px 56px;
  color: #fff;
  background-size: cover;
  background-position: center;
  overflow: hidden;
}
.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 19px;
  font-weight: 600;
  letter-spacing: 0.5px;
}
.brand-center { max-width: 460px; }
.brand-center h1 {
  font-size: 40px;
  line-height: 1.25;
  margin: 0 0 18px;
  font-weight: 700;
  text-shadow: 0 4px 18px rgba(0, 0, 0, 0.25);
}
.brand-center > p {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 32px;
  letter-spacing: 1px;
}
.brand-feats { list-style: none; padding: 0; margin: 0; }
.brand-feats li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  margin-bottom: 16px;
  color: rgba(255, 255, 255, 0.92);
}
.brand-feats .el-icon {
  background: rgba(255, 255, 255, 0.18);
  padding: 8px;
  border-radius: 10px;
  font-size: 18px;
}
.brand-foot { font-size: 13px; color: rgba(255, 255, 255, 0.6); }
.auth-form-side {
  flex: 0.9;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}
.form-box {
  width: 100%;
  max-width: 380px;
}
.form-head { margin-bottom: 30px; }
.form-head h2 {
  margin: 0 0 10px;
  font-size: 28px;
  color: #0f172a;
  font-weight: 700;
}
.form-head p { margin: 0; color: #94a3b8; font-size: 14px; }
.submit-btn {
  width: 100%;
  margin-top: 8px;
  height: 46px;
  font-size: 16px;
  letter-spacing: 6px;
  background: linear-gradient(90deg, #2563eb, #1d4ed8);
  border: none;
  border-radius: 10px;
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.3);
}
.form-foot {
  text-align: center;
  margin-top: 22px;
  font-size: 14px;
  color: #64748b;
}
.form-foot a {
  color: #2563eb;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 600;
}
:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}
@media (max-width: 860px) {
  .auth-brand { display: none; }
  .auth-form-side { flex: 1; }
}
</style>
