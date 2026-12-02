<script setup>
import { onMounted, ref } from 'vue'
import { deptApi, reportApi } from '@/api'
import { connectionLabel } from '@/api/http'
import BarChart from '@/components/BarChart.vue'
import DonutChart from '@/components/DonutChart.vue'
import { useUiStore } from '@/stores/ui'

const ui = useUiStore()
const jobPlaceholder = [
  { label: '班主任', value: 5 },
  { label: '讲师', value: 14 },
  { label: '学工主管', value: 3 },
  { label: '教研主管', value: 2 },
  { label: '咨询师', value: 4 },
]
const genderPlaceholder = [
  { label: '男', value: 16 },
  { label: '女', value: 12 },
]
const genderColors = ['#009df2', '#ff8f7a', '#7fd0fb', '#b0a9f6', '#ffb04a']

const jobData = ref(jobPlaceholder)
const genderData = ref(genderPlaceholder)
const employeeTotal = ref(28)
const departmentTotal = ref(6)
const genderHint = ref('')
const loading = ref(false)
const statusText = ref('正在连接后端...')
const statusType = ref('')

function toJobData(result) {
  const labels = result?.jobList || []
  const values = result?.dataList || []
  return labels.map((label, index) => ({
    label: label ?? '其他',
    value: Number(values[index] || 0),
  }))
}

function genderLabel(value) {
  if (value === 1 || value === '1' || value === '男') return '男'
  if (value === 2 || value === '2' || value === '女') return '女'
  return value === null || value === undefined || value === '' ? '未知' : String(value)
}

function toGenderData(result) {
  let list = result
  if (list && !Array.isArray(list)) {
    let labels
    let values
    if (Array.isArray(list.name) && Array.isArray(list.value)) {
      labels = list.name
      values = list.value
    } else if (list.jobList || list.dataList) {
      labels = list.jobList || []
      values = list.dataList || []
    }
    if (labels) list = labels.map((name, index) => ({ name, value: values[index] }))
  }
  if (!Array.isArray(list)) return []
  return list.map((item, index) => {
    if (item && typeof item === 'object') {
      return {
        label: genderLabel(item.name ?? item.label ?? item.gender),
        value: Number(item.value ?? item.count ?? item.num ?? 0),
      }
    }
    return {
      label: index === 0 ? '男' : index === 1 ? '女' : String(index),
      value: Number(item || 0),
    }
  })
}

async function loadDepartmentTotal() {
  try {
    const list = await deptApi.list()
    departmentTotal.value = Array.isArray(list) ? list.length : 0
  } catch {
    departmentTotal.value = 0
  }
}

async function loadJobData(manual = false) {
  try {
    const result = await reportApi.empJobData()
    const data = toJobData(result)
    if (!data.length) throw new Error('后端返回的统计数据为空')
    jobData.value = data
    employeeTotal.value = data.reduce((sum, item) => sum + item.value, 0)
    statusType.value = 'ok'
    statusText.value = `● 已连接后端 ${connectionLabel()}`
    if (manual) ui.notify('刷新成功', 'success')
  } catch (error) {
    jobData.value = jobPlaceholder
    employeeTotal.value = jobPlaceholder.reduce((sum, item) => sum + item.value, 0)
    statusType.value = 'error'
    statusText.value = '● 未连接后端'
    ui.notify(`${manual ? '刷新失败：' : ''}${error.message}`, 'error')
  }
}

async function loadGenderData() {
  try {
    const result = await reportApi.empGenderData()
    const data = toGenderData(result)
    if (!data.length) throw new Error('性别统计数据为空')
    genderData.value = data
    genderHint.value = ''
  } catch {
    genderData.value = genderPlaceholder
    genderHint.value = '暂未取到 /report/empGenderData 的数据，当前为占位数据'
  }
}

async function refresh(manual = false) {
  loading.value = true
  statusType.value = ''
  statusText.value = '正在加载...'
  await Promise.allSettled([loadDepartmentTotal(), loadJobData(manual), loadGenderData()])
  loading.value = false
}

onMounted(() => refresh(false))
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>员工信息统计</h1>
    <div class="page-title-actions">
      <span class="status-dot" :class="statusType" style="margin-left: 0">{{ statusText }}</span>
      <button type="button" class="btn btn-outline btn-sm" :disabled="loading" @click="refresh(true)">
        刷新
      </button>
    </div>
  </div>
  <div class="content">
    <div class="kpi-row">
      <div class="kpi">
        <div class="ic" style="background: #e5f6ff">
          <svg viewBox="0 0 24 24" fill="#009df2">
            <path d="M12 12a4 4 0 100-8 4 4 0 000 8zm0 2c-4 0-8 2-8 5v1h16v-1c0-3-4-5-8-5z" />
          </svg>
        </div>
        <div><div class="val">{{ employeeTotal }}</div><div class="lbl">员工总数</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eef3fb">
          <svg viewBox="0 0 24 24" fill="#6f9be0">
            <path d="M12 2l9 5-9 5-9-5 9-5zm-9 9l9 5 9-5v4l-9 5-9-5v-4z" />
          </svg>
        </div>
        <div><div class="val">{{ departmentTotal }}</div><div class="lbl">部门总数</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #eaf6ff">
          <svg viewBox="0 0 24 24" fill="#3aa5f0">
            <path d="M12 5a7 7 0 100 14 7 7 0 000-14zm0 3a4 4 0 110 8 4 4 0 010-8z" />
          </svg>
        </div>
        <div><div class="val">3</div><div class="lbl">本月新入职</div></div>
      </div>
      <div class="kpi">
        <div class="ic" style="background: #fff4e9">
          <svg viewBox="0 0 24 24" fill="#ff8f1f">
            <path d="M12 2a10 10 0 100 20 10 10 0 000-20zm1 5h-2v-2h2v2zm0 2h-2v8h2V9z" />
          </svg>
        </div>
        <div><div class="val">8.6k</div><div class="lbl">平均薪资</div></div>
      </div>
    </div>

    <div class="stats-grid">
      <section class="stat-card">
        <h3>职位分布</h3>
        <BarChart :data="jobData" />
      </section>
      <section class="stat-card">
        <h3>男女分布</h3>
        <DonutChart :data="genderData" :colors="genderColors" />
        <div class="chart-hint">{{ genderHint }}</div>
      </section>
    </div>
  </div>
</template>
