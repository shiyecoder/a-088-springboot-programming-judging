<template>
  <!-- 学生端：门户网站布局（顶部水平导航） -->
  <div v-if="isStudent" class="portal-layout">
    <header class="portal-header">
      <div class="portal-header-inner">
        <div class="portal-logo" @click="router.push('/dashboard')">
          <el-icon size="24"><Monitor /></el-icon>
          <span>在线编程判题平台</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          :ellipsis="false"
          class="portal-nav"
        >
          <template v-for="menu in flatMenus" :key="menu.id">
            <el-menu-item :index="menu.path">
              <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
        <div class="portal-user">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="34" :src="avatarUrl">
                {{ user.realName ? user.realName.charAt(0) : 'U' }}
              </el-avatar>
              <span class="username">{{ user.realName || user.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <main class="portal-main" :class="{ 'portal-main--wide': isWidePage }">
      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>
  </div>

  <!-- 管理员 / 教师：后台侧边栏布局 -->
  <el-container v-else class="layout">
    <!-- 侧边栏 -->
    <el-aside :width="collapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <el-icon size="24"><Monitor /></el-icon>
        <span v-show="!collapse" class="logo-text">在线判题系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapse"
        background-color="#1e293b"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
        router
        unique-opened
      >
        <template v-for="menu in menus" :key="menu.id">
          <!-- 有子菜单 -->
          <el-sub-menu v-if="menu.children && menu.children.length" :index="'p' + menu.id">
            <template #title>
              <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item v-for="c in menu.children" :key="c.id" :index="c.path">
              <el-icon><component :is="c.icon || 'Document'" /></el-icon>
              <span>{{ c.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <!-- 无子菜单 -->
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="menu.icon || 'Document'" /></el-icon>
            <template #title>{{ menu.menuName }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" size="20" @click="collapse = !collapse">
            <Fold v-if="!collapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 右上角头像（要求14：上传后同步） -->
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="34" :src="avatarUrl">
                {{ user.realName ? user.realName.charAt(0) : 'U' }}
              </el-avatar>
              <span class="username">{{ user.realName || user.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容 -->
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { getNavMenus } from '../api'
import { fileBase } from '../utils/const'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapse = ref(false)
const menus = ref([])

const user = computed(() => userStore.user)
const activeMenu = computed(() => route.path)
const avatarUrl = computed(() => userStore.avatar ? fileBase + userStore.avatar : '')
const isStudent = computed(() => userStore.role === 'student')

// 在线编程页（代码编辑器）需要更宽的空间，其余页面限制最大宽度居中
const isWidePage = computed(() => route.path.startsWith('/coding/'))

// 门户顶部导航：将菜单拍平为一级，便于水平展示
const flatMenus = computed(() => {
  const list = []
  menus.value.forEach(m => {
    if (m.children && m.children.length) list.push(...m.children)
    else list.push(m)
  })
  return list
})

// 加载动态菜单（要求8：按角色权限动态获取）
async function loadMenus() {
  const res = await getNavMenus()
  menus.value = res.data || []
  userStore.setMenus(menus.value)
}

function handleCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  }
}

onMounted(loadMenus)
</script>

<style scoped>
.layout { height: 100%; }
.sidebar {
  background: #1e293b;
  transition: width 0.25s;
  overflow-x: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.logo-text { white-space: nowrap; font-size: 16px; }
.sidebar .el-menu { border-right: none; }
.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 20px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn { cursor: pointer; color: #475569; }
.header-right { display: flex; align-items: center; }
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}
.username { font-size: 14px; color: #1f2937; }
.main { background: var(--oj-bg); padding: 0; }

/* ===== 学生门户布局 ===== */
.portal-layout {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--oj-bg);
}
.portal-header {
  background: #fff;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}
.portal-header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 0 24px;
}
.portal-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 700;
  color: #2563eb;
  cursor: pointer;
  white-space: nowrap;
}
.portal-nav {
  flex: 1;
  border-bottom: none !important;
}
.portal-nav.el-menu--horizontal > .el-menu-item {
  height: 64px;
  line-height: 64px;
  font-size: 15px;
  border-bottom-width: 3px;
}
.portal-nav.el-menu--horizontal > .el-menu-item.is-active {
  color: #2563eb;
  border-bottom-color: #2563eb;
  font-weight: 600;
}
.portal-user { flex-shrink: 0; }
.portal-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  box-sizing: border-box;
}
/* 在线编程页占据更宽空间 */
.portal-main--wide {
  max-width: 1600px;
}
</style>
