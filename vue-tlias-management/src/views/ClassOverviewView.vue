<script setup>
import { onMounted, reactive } from 'vue'
import { clazzApi, studentApi } from '@/api'

const counts = reactive({ classes: '--', students: '--' })

onMounted(() => {
  Promise.allSettled([
    clazzApi.list().then((list) => {
      counts.classes = Array.isArray(list) ? list.length : 0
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
    <h1>班级学员管理</h1>
  </div>
  <div class="content">
    <section class="welcome-hero">
      <h2>班级学员管理模块</h2>
      <p>本模块负责管理教学班级与在读学员，包含班级管理与学员管理两个子功能。</p>
      <p>请选择下方功能进入对应页面完成数据维护。</p>
    </section>

    <div class="stats-grid">
      <RouterLink class="overview-card" to="/classes">
        <h3>班级管理</h3>
        <div class="overview-value">{{ counts.classes }}</div>
        <div class="overview-label">班级总数</div>
        <p>维护班级基本信息、班主任、教室与开课时间等。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
      <RouterLink class="overview-card" to="/students">
        <h3>学员管理</h3>
        <div class="overview-value">{{ counts.students }}</div>
        <div class="overview-label">学员总数</div>
        <p>查询、新增、修改与删除学员信息，支持批量操作。</p>
        <span class="btn btn-sm">进入模块 ›</span>
      </RouterLink>
    </div>
  </div>
</template>
