<script setup>
import { onMounted, reactive } from 'vue'
import { deptApi, empApi } from '@/api'

const counts = reactive({ departments: '--', employees: '--' })

onMounted(() => {
  Promise.allSettled([
    deptApi.list().then((list) => {
      counts.departments = Array.isArray(list) ? list.length : 0
    }),
    empApi.page({ page: 1, pageSize: 1 }).then((result) => {
      counts.employees = result?.total ?? 0
    }),
  ])
})
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>系统信息管理</h1>
  </div>
  <div class="content">
    <section class="welcome-hero">
      <h2>系统信息管理模块</h2>
      <p>本模块负责维护系统中的人员与组织数据，包括部门管理与员工管理两个子功能。</p>
      <p>请选择下方功能进入对应页面完成数据维护。</p>
    </section>

    <div class="stats-grid">
      <RouterLink class="overview-card" to="/departments">
        <h3>部门管理</h3>
        <div class="overview-value">{{ counts.departments }}</div>
        <div class="overview-label">部门总数</div>
        <p>维护公司部门信息，支持新增、修改与删除。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
      <RouterLink class="overview-card" to="/employees">
        <h3>员工管理</h3>
        <div class="overview-value">{{ counts.employees }}</div>
        <div class="overview-label">员工总数</div>
        <p>查询、新增、修改与删除员工信息，支持批量操作。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
    </div>
  </div>
</template>
