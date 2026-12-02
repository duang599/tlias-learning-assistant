<script setup>
import { onMounted, reactive, ref } from 'vue'
import { clazzApi, reportApi } from '@/api'
import BarChart from '@/components/BarChart.vue'
import DonutChart from '@/components/DonutChart.vue'
import { useUiStore } from '@/stores/ui'
import { todayString } from '@/utils/format'

const ui = useUiStore()
const classData = ref([])
const degreeData = ref([])
const counts = reactive({
  students: '--',
  classes: '--',
  activeClasses: '--',
  average: '--',
})

const degreeColors = ['#009df2', '#35b6ff', '#7fd0fb', '#b0a9f6', '#ffb04a', '#ff8f7a']

async function loadClassCount() {
  try {
    const result = await reportApi.studentCountData()
    const labels = result?.clazzList || []
    const values = result?.dataList || []
    const data = labels.map((label, index) => ({
      label,
      value: Number(values[index] || 0),
    }))
    if (!data.length) return
    classData.value = data
    const students = data.reduce((sum, item) => sum + item.value, 0)
    counts.classes = data.length
    counts.average = Math.round(students / data.length)
  } catch {
    ui.notify('班级人数统计加载失败', 'error')
  }
}

async function loadDegreeData() {
  try {
    const result = await reportApi.studentDegreeData()
    const labels = result?.name || []
    const values = result?.value || []
    const data = labels.map((label, index) => ({
      label,
      value: Number(values[index] || 0),
    }))
    if (!data.length) return
    degreeData.value = data
    counts.students = data.reduce((sum, item) => sum + item.value, 0)
  } catch {
    ui.notify('学员学历统计加载失败', 'error')
  }
}

async function loadActiveClasses() {
  try {
    const list = await clazzApi.list()
    const today = todayString()
    counts.activeClasses = (Array.isArray(list) ? list : []).filter((clazz) => {
      const begin = clazz.beginDate ? String(clazz.beginDate).slice(0, 10) : ''
      const end = clazz.endDate ? String(clazz.endDate).slice(0, 10) : ''
      return (!begin || today >= begin) && (!end || today <= end)
    }).length
  } catch {
    counts.activeClasses = '--'
  }
}

onMounted(() => {
  Promise.allSettled([loadClassCount(), loadDegreeData(), loadActiveClasses()])
})
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>学员信息统计</h1>
  </div>
  <div class="content">
    <div class="kpi-row">
      <div class="kpi">
        <div class="ic" style="background: #eef8ff">
          <svg viewBox="0 0 24 24" fill="#39b8e0">
            <path d="M12 3l9 8h-3v9h-5v-6h-2v6H6v-9H3z" />
          </svg>
        </div>
        <div><div class="val">{{ counts.students }}</div><div class="lbl">学员总数</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eaf6ff">
          <svg viewBox="0 0 24 24" fill="#3aa5f0">
            <path d="M4 4h16v4H4zM4 10h7v10H4zM13 10h7v7h-7z" />
          </svg>
        </div>
        <div><div class="val">{{ counts.classes }}</div><div class="lbl">班级总数</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #e4f7ec">
          <svg viewBox="0 0 24 24" fill="#26bb61">
            <path d="M12 2a10 10 0 100 20 10 10 0 000-20zm-1 5h2v5h4v2h-6V7zm1 11a2 2 0 110 4 2 2 0 010-4z" />
          </svg>
        </div>
        <div><div class="val">{{ counts.activeClasses }}</div><div class="lbl">在读班级</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #fff4e9">
          <svg viewBox="0 0 24 24" fill="#ff8f1f">
            <path d="M12 2l4 4-4 4-4-4 4-4zM12 12l4 4-4 4-4-4 4-4zM4 12l4 4-4 4-4-4 4-4z" />
          </svg>
        </div>
        <div><div class="val">{{ counts.average }}</div><div class="lbl">平均班级人数</div></div>
      </div>
    </div>

    <div class="stats-grid">
      <section class="stat-card">
        <h3>各班级学员人数</h3>
        <BarChart :data="classData" />
      </section>
      <section class="stat-card">
        <h3>学历分布</h3>
        <DonutChart :data="degreeData" :colors="degreeColors" />
      </section>
    </div>
  </div>
</template>
