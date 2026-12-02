<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()

const menus = [
  {
    key: 'home',
    text: '首页',
    icon: 'home',
    to: '/home',
  },
  {
    key: 'class',
    text: '班级学员管理',
    icon: 'class',
    to: '/class',
    children: [
      { text: '班级管理', to: '/classes' },
      { text: '学员管理', to: '/students' },
    ],
  },
  {
    key: 'system',
    text: '系统信息管理',
    icon: 'system',
    to: '/system',
    children: [
      { text: '部门管理', to: '/departments' },
      { text: '员工管理', to: '/employees' },
    ],
  },
  {
    key: 'statistics',
    text: '数据统计管理',
    icon: 'chart',
    to: '/statistics',
    children: [
      { text: '员工信息统计', to: '/statistics/employees' },
      { text: '学员信息统计', to: '/statistics/students' },
    ],
  },
]

function groupForPath(path) {
  if (path === '/classes' || path === '/students' || path === '/class') return 'class'
  if (path === '/departments' || path === '/employees' || path === '/system') return 'system'
  if (path.startsWith('/statistics')) return 'statistics'
  return ''
}

const activeGroup = computed(() => groupForPath(route.path))
const openGroups = ref(new Set())

const displayName = computed(() => {
  const info = auth.user
  if (!info) return ''
  return info.name || info.username || ''
})

const userBadgeTitle = computed(() => {
  const info = auth.user
  if (!info) return ''
  if (info.name && info.username) return `${info.name}（${info.username}）`
  return displayName.value
})

watch(
  activeGroup,
  (key) => {
    if (key) openGroups.value = new Set([...openGroups.value, key])
  },
  { immediate: true },
)

function toggleGroup(key) {
  const next = new Set(openGroups.value)
  if (next.has(key)) next.delete(key)
  else next.add(key)
  openGroups.value = next
}

function isSubmenuOpen(key) {
  return openGroups.value.has(key)
}

async function logout() {
  const accepted = await ui.confirm('确定退出登录吗？')
  if (!accepted) return
  auth.logout()
  router.replace('/login')
}

const icons = {
  home: 'M12 3l9 8h-3v9h-5v-6h-2v6H6v-9H3z',
  class: 'M4 4h16v4H4zM4 10h7v10H4zM13 10h7v7h-7z',
  system: 'M12 2l9 5-9 5-9-5 9-5zm-9 9l9 5 9-5v4l-9 5-9-5v-4z',
  chart: 'M4 20V10h3v10H4zm6 0V4h3v16h-3zm6 0v-7h3v7h-3z',
  user: 'M12 12a4 4 0 100-8 4 4 0 000 8zm0 2c-4.42 0-8 2.24-8 5v1h16v-1c0-2.76-3.58-5-8-5z',
  password: 'M3 17.25V21h3.75L17.8 9.94l-3.75-3.75L3 17.25zM20.7 7.04a1 1 0 000-1.41l-2.34-2.34a1 1 0 00-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z',
  logout: 'M13 3h-2v10h2V3zm4.95 2.05l-1.42 1.42a8 8 0 11-11.06 0L4.05 5.05a10 10 0 1015.9 0z',
}
</script>

<template>
  <div class="layout">
    <header class="header">
      <div class="header-left">
        <span class="system-title">tlias 智能学习辅助系统</span>
      </div>
      <div class="header-right">
        <span v-if="displayName" class="header-user" :title="userBadgeTitle">
          <svg viewBox="0 0 24 24"><path :d="icons.user" /></svg>
          <span class="header-user-name">{{ displayName }}</span>
        </span>
        <span v-if="displayName" class="header-divider" aria-hidden="true"></span>
        <button type="button" class="header-link" @click="router.push('/password')">
          <svg viewBox="0 0 24 24"><path :d="icons.password" /></svg>
          <span>修改密码</span>
        </button>
        <button type="button" class="header-link" @click="logout">
          <svg viewBox="0 0 24 24"><path :d="icons.logout" /></svg>
          <span>退出登录</span>
        </button>
      </div>
    </header>

    <div class="body">
      <aside class="sidebar">
        <nav class="side-menu">
          <template v-for="menu in menus" :key="menu.key">
            <div
              v-if="menu.children"
              class="menu-item group"
              :class="{
                open: isSubmenuOpen(menu.key),
                active: activeGroup === menu.key,
              }"
            >
              <span class="menu-icon">
                <svg viewBox="0 0 24 24"><path :d="icons[menu.icon]" /></svg>
              </span>
              <RouterLink class="group-link" :to="menu.to">{{ menu.text }}</RouterLink>
              <button
                type="button"
                class="menu-toggle"
                :aria-label="`展开${menu.text}`"
                @click="toggleGroup(menu.key)"
              >
                <span class="menu-arrow"></span>
              </button>
            </div>
            <RouterLink v-else class="menu-item" :class="{ active: route.path === menu.to }" :to="menu.to">
              <span class="menu-icon">
                <svg viewBox="0 0 24 24"><path :d="icons[menu.icon]" /></svg>
              </span>
              <span>{{ menu.text }}</span>
            </RouterLink>
            <Transition v-if="menu.children" name="submenu">
              <ul v-show="isSubmenuOpen(menu.key)" class="submenu open">
                <li v-for="child in menu.children" :key="child.to">
                  <RouterLink class="sub-item" :class="{ active: route.path === child.to }" :to="child.to">
                    {{ child.text }}
                  </RouterLink>
                </li>
              </ul>
            </Transition>
          </template>
        </nav>
      </aside>

      <main class="main">
        <RouterView />
      </main>
    </div>
  </div>
</template>
