<script setup>
import { onMounted, reactive } from 'vue'
import { empApi, studentApi } from '@/api'

const counts = reactive({ employees: '--', students: '--' })

onMounted(() => {
  Promise.allSettled([
    empApi.page({ page: 1, pageSize: 1 }).then((result) => {
      counts.employees = result?.total ?? 0
    }),
    studentApi.page({ page: 1, pageSize: 1 }).then((result) => {
      counts.students = result?.total ?? 0
    }),
  ])
})
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>数据统计管理</h1>
  </div>
  <div class="content">
    <section class="welcome-hero">
      <h2>数据统计管理模块</h2>
      <p>本模块对系统中的员工与学员数据进行统计分析，并可视化展示。</p>
      <p>请选择下方功能查看对应的统计报表。</p>
    </section>

    <div class="stats-grid">
      <RouterLink class="overview-card" to="/statistics/employees">
        <h3>员工信息统计</h3>
        <div class="overview-value">{{ counts.employees }}</div>
        <div class="overview-label">员工总数</div>
        <p>各部门人数、职位分布等员工数据统计。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
      <RouterLink class="overview-card" to="/statistics/students">
        <h3>学员信息统计</h3>
        <div class="overview-value">{{ counts.students }}</div>
        <div class="overview-label">学员总数</div>
        <p>各班级人数、学历分布等学员数据统计。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
    </div>
  </div>
</template>
