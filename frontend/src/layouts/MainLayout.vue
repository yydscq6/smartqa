<template>
  <el-container class="main-layout">
    <!-- Sidebar -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo" @click="router.push('/')">
        <el-icon :size="24"><ChatDotRound /></el-icon>
        <span v-show="!isCollapse" class="logo-text">{{ $t('common.appName') }}</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <el-icon><ChatLineRound /></el-icon>
          <template #title>{{ $t('nav.chat') }}</template>
        </el-menu-item>

        <el-menu-item index="/knowledge">
          <el-icon><Collection /></el-icon>
          <template #title>{{ $t('nav.knowledge') }}</template>
        </el-menu-item>

        <el-menu-item index="/templates">
          <el-icon><Document /></el-icon>
          <template #title>{{ $t('nav.templates') }}</template>
        </el-menu-item>

        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <template #title>{{ $t('nav.settings') }}</template>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <el-button
          :icon="isCollapse ? 'Expand' : 'Fold'"
          text
          @click="isCollapse = !isCollapse"
        />
      </div>
    </el-aside>

    <!-- Main Content -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h2>{{ currentTitle }}</h2>
        </div>
        <div class="header-right">
          <!-- Language Switch -->
          <el-dropdown @command="switchLanguage">
            <el-button text circle>
              <el-icon :size="18"><Translate /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="zh-CN" :class="{ active: locale === 'zh-CN' }">中文</el-dropdown-item>
                <el-dropdown-item command="en-US" :class="{ active: locale === 'en-US' }">English</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <!-- Theme Toggle -->
          <el-tooltip :content="themeStore.theme === 'light' ? $t('settings.darkMode') : $t('settings.darkMode')" placement="bottom">
            <el-button
              :icon="themeStore.theme === 'light' ? 'Moon' : 'Sunny'"
              text
              circle
              @click="themeStore.toggleTheme()"
            />
          </el-tooltip>

          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.nickname || $t('nav.profile') }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">{{ $t('nav.profile') }}</el-dropdown-item>
                <el-dropdown-item command="settings">{{ $t('nav.settings') }}</el-dropdown-item>
                <el-dropdown-item divided command="logout">{{ $t('nav.logout') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const themeStore = useThemeStore()
const { locale } = useI18n()
const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const titles = {
    '/': 'AI 聊天',
    '/knowledge': '知识库管理',
    '/templates': '提示词模板',
    '/settings': '系统设置'
  }
  return titles[route.path] || 'SmartQA'
})

function switchLanguage(lang) {
  locale.value = lang
  localStorage.setItem('language', lang)
}

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/settings')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  height: 100vh;
}

.sidebar {
  background: #304156;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  cursor: pointer;
  border-bottom: 1px solid #3d4f65;
  
  .logo-text {
    font-size: 18px;
    font-weight: bold;
  }
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  
  :deep(.el-menu-item) {
    color: #bfcbd9;
    
    &:hover, &.is-active {
      background: #263445;
      color: #409eff;
    }
  }
}

.sidebar-footer {
  padding: 10px;
  text-align: center;
  border-top: 1px solid #3d4f65;
  
  .el-button {
    color: #bfcbd9;
    
    &:hover {
      color: #409eff;
    }
  }
}

.header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  h2 {
    margin: 0;
    font-size: 18px;
    color: #333;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  
  .username {
    color: #333;
  }
}

.main-content {
  background: #f5f7fa;
  padding: 20px;
}
</style>