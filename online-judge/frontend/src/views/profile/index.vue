<template>
  <div class="page-container profile">
    <el-row :gutter="16">
      <!-- 左侧：头像与基础信息 -->
      <el-col :span="8">
        <div class="box-card avatar-card">
          <el-avatar :size="110" :src="avatarUrl">{{ info.realName?.charAt(0) }}</el-avatar>
          <h3>{{ info.realName }}</h3>
          <el-tag effect="light">{{ roleText(info.role) }}</el-tag>
          <div class="avatar-upload">
            <!-- 头像上传（要求14：上传后同步右上角） -->
            <image-upload v-model="avatarValue" @update:modelValue="onAvatarChange" />
          </div>
        </div>
      </el-col>

      <!-- 右侧：信息编辑 -->
      <el-col :span="16">
        <div class="box-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoRef" :model="info" :rules="infoRules" label-width="90px" style="max-width: 520px">
                <el-form-item label="用户名"><el-input v-model="info.username" disabled /></el-form-item>
                <el-form-item label="真实姓名" prop="realName"><el-input v-model="info.realName" /></el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="info.gender"><el-radio value="男">男</el-radio><el-radio value="女">女</el-radio></el-radio-group>
                </el-form-item>
                <el-form-item label="电话"><el-input v-model="info.phone" /></el-form-item>
                <el-form-item label="邮箱"><el-input v-model="info.email" /></el-form-item>
                <el-form-item><el-button type="primary" @click="saveInfo">保存修改</el-button></el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-width="90px" style="max-width: 520px">
                <el-form-item label="原密码" prop="oldPassword"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
                <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
                <el-form-item label="确认密码" prop="confirm"><el-input v-model="pwd.confirm" type="password" show-password /></el-form-item>
                <el-form-item><el-button type="primary" @click="savePassword">修改密码</el-button></el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, changePassword, updateAvatar } from '../../api'
import { useUserStore } from '../../store/user'
import { fileBase } from '../../utils/const'
import ImageUpload from '../../components/ImageUpload.vue'

const userStore = useUserStore()
const activeTab = ref('info')
const info = reactive({ username: '', realName: '', role: '', gender: '男', phone: '', email: '', avatar: '' })
const avatarValue = ref('')

const avatarUrl = computed(() => avatarValue.value ? fileBase + avatarValue.value : '')

const infoRef = ref()
const infoRules = { realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }] }

const pwdRef = ref()
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码至少6位', trigger: 'blur' }],
  confirm: [{ required: true, validator: (r, v, cb) => v === pwd.newPassword ? cb() : cb(new Error('两次密码不一致')), trigger: 'blur' }]
}

function roleText(r) { return { admin: '管理员', teacher: '教师', student: '学生' }[r] || r }

async function loadProfile() {
  const res = await getProfile()
  Object.assign(info, res.data)
  avatarValue.value = res.data.avatar || ''
}

async function saveInfo() {
  await infoRef.value.validate()
  await updateProfile({ realName: info.realName, gender: info.gender, phone: info.phone, email: info.email })
  ElMessage.success('保存成功')
  // 同步到全局（右上角姓名等）
  userStore.updateUser({ realName: info.realName })
}

// 头像上传成功后立即保存并同步右上角（要求14）
async function onAvatarChange(url) {
  avatarValue.value = url
  await updateAvatar(url)
  userStore.updateUser({ avatar: url })
  ElMessage.success('头像已更新')
}

async function savePassword() {
  await pwdRef.value.validate()
  await changePassword({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
  ElMessage.success('密码修改成功')
  pwd.oldPassword = ''; pwd.newPassword = ''; pwd.confirm = ''
}

onMounted(loadProfile)
</script>

<style scoped>
.avatar-card { padding: 30px 20px; text-align: center; }
.avatar-card h3 { margin: 16px 0 8px; color: #1e293b; }
.avatar-upload { margin-top: 24px; display: flex; justify-content: center; }
.box-card { padding: 20px; }
</style>
