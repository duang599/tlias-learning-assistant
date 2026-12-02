<script setup>
import { onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { clazzApi, deptApi, empApi, studentApi } from '@/api'

const router = useRouter()
const counts = reactive({
  employees: '--',
  classes: '--',
  students: '--',
  departments: '--',
})

const quickLinks = [
  { label: '员工管理', to: '/employees', ghost: false },
  { label: '学员管理', to: '/students', ghost: true },
  { label: '班级管理', to: '/classes', ghost: true },
  { label: '部门管理', to: '/departments', ghost: true },
  { label: '员工信息统计', to: '/statistics/employees', ghost: true },
  { label: '学员信息统计', to: '/statistics/students', ghost: true },
]

async function loadCounts() {
  const requests = [
    deptApi.list().then((list) => {
      counts.departments = Array.isArray(list) ? list.length : 0
    }),
    empApi.page({ page: 1, pageSize: 1 }).then((result) => {
      counts.employees = result?.total ?? 0
    }),
    clazzApi.list().then((list) => {
      counts.classes = Array.isArray(list) ? list.length : 0
    }),
    studentApi.page({ page: 1, pageSize: 1 }).then((result) => {
      counts.students = result?.total ?? 0
    }),
  ]
  await Promise.allSettled(requests)
}

onMounted(loadCounts)
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>首页</h1>
  </div>
  <div class="content">
    <section class="welcome-hero">
      <h2>欢迎使用 tlias 智能学习辅助系统</h2>
      <p>本系统面向员工与学员提供统一的信息化管理，支持班级、学员、部门、员工及数据统计等模块。</p>
      <p>您可以从左侧菜单进入对应的功能页面，完成数据的查看与维护。</p>
    </section>

    <div class="kpi-row">
      <div class="kpi">
        <div class="ic" style="background: #e5f6ff">
          <svg viewBox="0 0 24 24" fill="#009df2">
            <path d="M12 12a4 4 0 100-8 4 4 0 000 8zm0 2c-4 0-8 2-8 5v1h16v-1c0-3-4-5-8-5z" />
          </svg>
        </div>
        <div>
          <div class="val">{{ counts.employees }}</div>
          <div class="lbl">员工总数</div>
          <div class="tr">数据实时同步</div>
        </div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eaf6ff">
          <svg viewBox="0 0 24 24" fill="#3aa5f0">
            <path d="M4 4h16v4H4zM4 10h7v10H4zM13 10h7v7h-7z" />
          </svg>
        </div>
        <div>
          <div class="val">{{ counts.classes }}</div>
          <div class="lbl">班级总数</div>
          <div class="tr">数据实时同步</div>
        </div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eef8ff">
          <svg viewBox="0 0 24 24" fill="#39b8e0">
            <path d="M12 3l9 8h-3v9h-5v-6h-2v6H6v-9H3z" />
          </svg>
        </div>
        <div>
          <div class="val">{{ counts.students }}</div>
          <div class="lbl">学员总数</div>
          <div class="tr">数据实时同步</div>
        </div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eef3fb">
          <svg viewBox="0 0 24 24" fill="#6f9be0">
            <path d="M12 2l9 5-9 5-9-5 9-5zm-9 9l9 5 9-5v4l-9 5-9-5v-4z" />
          </svg>
        </div>
        <div>
          <div class="val">{{ counts.departments }}</div>
          <div class="lbl">部门总数</div>
          <div class="tr">数据实时同步</div>
        </div>
      </div>
    </div>

    <section class="card">
      <div class="table-toolbar" style="border-bottom: 1px solid #eef1f5; font-size: 15px; font-weight: 600">
        <span class="bar" style="display: inline-block; width: 4px; height: 18px; margin-right: 4px; border-radius: 2px; background: #009df2"></span>
        快捷入口
      </div>
      <div class="quick-links">
        <button
          v-for="link in quickLinks"
          :key="link.to"
          type="button"
          class="btn"
          :class="{ 'btn-ghost': link.ghost }"
          @click="router.push(link.to)"
        >
          {{ link.label }}
        </button>
      </div>
    </section>
  </div>
</template>
