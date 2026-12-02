<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { clazzApi, empApi } from '@/api'
import BaseModal from '@/components/BaseModal.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { useUiStore } from '@/stores/ui'
import { formatDate, formatDateTime, todayString } from '@/utils/format'

const ui = useUiStore()
const classes = ref([])
const masters = ref([])
const loading = ref(false)
const loadError = ref('')
const page = ref(1)
const pageSize = 8

const filters = reactive({ name: '', teacher: '', status: '' })
const appliedFilters = reactive({ name: '', teacher: '', status: '' })

const modalVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({
  name: '',
  room: '',
  masterId: '',
  beginDate: '',
  endDate: '',
  subject: 1,
})

const subjectOptions = [
  { value: 1, label: 'Java' },
  { value: 2, label: '前端' },
  { value: 3, label: '大数据' },
  { value: 4, label: 'Python' },
  { value: 5, label: 'Go' },
  { value: 6, label: '嵌入式' },
]

function statusOf(clazz) {
  const today = todayString()
  const begin = clazz.beginDate ? String(clazz.beginDate).slice(0, 10) : ''
  const end = clazz.endDate ? String(clazz.endDate).slice(0, 10) : ''
  if (begin && today < begin) return '未开班'
  if (end && today > end) return '已结课'
  return '已开班'
}

function statusClass(clazz) {
  const status = statusOf(clazz)
  if (status === '未开班') return 'badge-pending'
  if (status === '已结课') return 'badge-finished'
  return 'badge-active'
}

function masterNameOf(clazz) {
  if (clazz.masterName) return clazz.masterName
  return masters.value.find((item) => item.id === clazz.masterId)?.name || ''
}

const filteredClasses = computed(() =>
  classes.value.filter((clazz) => {
    if (appliedFilters.name && !String(clazz.name || '').includes(appliedFilters.name)) return false
    if (
      appliedFilters.teacher &&
      !String(masterNameOf(clazz) || '').includes(appliedFilters.teacher)
    ) {
      return false
    }
    if (appliedFilters.status && statusOf(clazz) !== appliedFilters.status) return false
    return true
  }),
)

const pageRows = computed(() => {
  const start = (page.value - 1) * pageSize
  return filteredClasses.value.slice(start, start + pageSize)
})

function search() {
  appliedFilters.name = filters.name.trim()
  appliedFilters.teacher = filters.teacher.trim()
  appliedFilters.status = filters.status
  page.value = 1
}

function resetSearch() {
  filters.name = ''
  filters.teacher = ''
  filters.status = ''
  search()
}

async function loadMasters() {
  try {
    const result = await empApi.page({ page: 1, pageSize: 100 })
    masters.value = result?.rows || []
  } catch {
    masters.value = []
  }
}

async function loadClasses(manual = false) {
  loading.value = true
  loadError.value = ''
  try {
    const data = await clazzApi.list()
    classes.value = Array.isArray(data) ? data : []
    page.value = 1
    if (manual) ui.notify('刷新成功', 'success')
  } catch (error) {
    classes.value = []
    loadError.value = error.message
    ui.notify(error.message, 'error')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    room: '',
    masterId: '',
    beginDate: '',
    endDate: '',
    subject: 1,
  })
}

function openAdd() {
  editingId.value = null
  resetForm()
  modalVisible.value = true
}

function fillForm(clazz) {
  Object.assign(form, {
    name: clazz.name || '',
    room: clazz.room || '',
    masterId: clazz.masterId ?? '',
    beginDate: clazz.beginDate ? String(clazz.beginDate).slice(0, 10) : '',
    endDate: clazz.endDate ? String(clazz.endDate).slice(0, 10) : '',
    subject: clazz.subject ?? 1,
  })
}

async function openEdit(clazz) {
  editingId.value = clazz.id
  resetForm()
  modalVisible.value = true
  try {
    const fresh = await clazzApi.get(clazz.id)
    if (editingId.value === clazz.id && fresh) fillForm(fresh)
  } catch (error) {
    ui.notify(`回显失败：${error.message}`, 'error')
  }
}

async function save() {
  const name = form.name.trim()
  const room = form.room.trim()
  if (!name) return ui.notify('请输入班级名称', 'error')
  if (name.length > 30) return ui.notify('班级名称不能超过30个字', 'error')
  if (!form.beginDate) return ui.notify('请选择开课时间', 'error')
  if (!form.endDate) return ui.notify('请选择结课时间', 'error')
  if (form.endDate < form.beginDate) return ui.notify('结课时间不能早于开课时间', 'error')
  if (!form.subject) return ui.notify('请选择学科', 'error')

  const payload = {
    name,
    room: room || null,
    masterId: form.masterId === '' ? null : Number(form.masterId),
    beginDate: form.beginDate,
    endDate: form.endDate,
    subject: Number(form.subject),
  }
  if (editingId.value) payload.id = editingId.value

  saving.value = true
  try {
    const isEdit = Boolean(editingId.value)
    if (isEdit) await clazzApi.update(payload)
    else await clazzApi.add(payload)
    modalVisible.value = false
    ui.notify(isEdit ? '修改成功' : '新增成功', 'success')
    await loadClasses()
  } catch (error) {
    ui.notify(error.message, 'error')
  } finally {
    saving.value = false
  }
}

async function remove(clazz) {
  const accepted = await ui.confirm(`确定删除班级【${clazz.name || ''}】吗？`)
  if (!accepted) return
  try {
    await clazzApi.remove(clazz.id)
    ui.notify('删除成功', 'success')
    await loadClasses()
  } catch (error) {
    ui.notify(error.message, 'error')
  }
}

onMounted(() => {
  Promise.allSettled([loadMasters(), loadClasses()])
})
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>班级管理</h1>
  </div>
  <div class="content">
    <section class="search-box">
      <div class="search-item">
        <label for="class-name">班级名称</label>
        <input id="class-name" v-model="filters.name" type="text" placeholder="请输入班级名称" />
      </div>
      <div class="search-item">
        <label for="class-teacher">班主任</label>
        <input id="class-teacher" v-model="filters.teacher" type="text" placeholder="请输入班主任" />
      </div>
      <div class="search-item">
        <label for="class-status">状态</label>
        <select id="class-status" v-model="filters.status">
          <option value="">请选择</option>
          <option value="未开班">未开班</option>
          <option value="已开班">已开班</option>
          <option value="已结课">已结课</option>
        </select>
      </div>
      <div class="search-btns">
        <button type="button" class="btn" @click="search">查询</button>
        <button type="button" class="btn" @click="resetSearch">清空</button>
      </div>
    </section>

    <section class="table-wrap">
      <div class="table-toolbar">
        <button type="button" class="btn" @click="openAdd">＋ 新增班级</button>
        <button type="button" class="btn btn-outline" @click="loadClasses(true)">刷新</button>
      </div>
      <div class="table-scroll">
        <table class="table">
          <thead>
            <tr>
              <th style="width: 70px">序号</th>
              <th>班级名称</th>
              <th>班级教室</th>
              <th>班主任</th>
              <th>开课时间</th>
              <th>结课时间</th>
              <th style="width: 100px">状态</th>
              <th>最后修改时间</th>
              <th style="width: 110px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(clazz, index) in pageRows" :key="clazz.id">
              <td>{{ (page - 1) * pageSize + index + 1 }}</td>
              <td>{{ clazz.name }}</td>
              <td>{{ clazz.room || '—' }}</td>
              <td>{{ masterNameOf(clazz) || '—' }}</td>
              <td>{{ formatDate(clazz.beginDate) }}</td>
              <td>{{ formatDate(clazz.endDate) }}</td>
              <td>
                <span class="badge" :class="statusClass(clazz)">{{ statusOf(clazz) }}</span>
              </td>
              <td>{{ formatDateTime(clazz.updateTime) }}</td>
              <td class="oper">
                <button type="button" @click="openEdit(clazz)">编辑</button>
                <button type="button" class="link-del" @click="remove(clazz)">删除</button>
              </td>
            </tr>
            <tr v-if="!pageRows.length">
              <td colspan="9" class="empty">
                {{ loading ? '加载中...' : loadError ? `加载失败：${loadError}` : '暂无数据' }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total="filteredClasses.length"
        :page-size="pageSize"
        @change="page = $event"
      />
    </section>
  </div>

  <BaseModal
    :visible="modalVisible"
    :title="editingId ? '修改班级' : '新增班级'"
    @close="modalVisible = false"
  >
    <form class="form-grid" novalidate @submit.prevent="save">
      <div class="form-item">
        <label for="class-form-name"><span class="req">*</span>班级名称</label>
        <input
          id="class-form-name"
          v-model="form.name"
          type="text"
          maxlength="30"
          placeholder="如：JavaEE就业167期"
        />
      </div>
      <div class="form-item">
        <label for="class-form-room">班级教室</label>
        <input id="class-form-room" v-model="form.room" type="text" maxlength="20" placeholder="如：325" />
      </div>
      <div class="form-item">
        <label for="class-form-master">班主任</label>
        <select id="class-form-master" v-model="form.masterId">
          <option value="">请选择</option>
          <option v-for="master in masters" :key="master.id" :value="master.id">
            {{ master.name }}
          </option>
        </select>
      </div>
      <div class="form-item">
        <label for="class-form-begin"><span class="req">*</span>开课时间</label>
        <input id="class-form-begin" v-model="form.beginDate" type="date" />
      </div>
      <div class="form-item">
        <label for="class-form-end"><span class="req">*</span>结课时间</label>
        <input id="class-form-end" v-model="form.endDate" type="date" />
      </div>
      <div class="form-item">
        <label for="class-form-subject"><span class="req">*</span>学科</label>
        <select id="class-form-subject" v-model="form.subject">
          <option v-for="subject in subjectOptions" :key="subject.value" :value="subject.value">
            {{ subject.label }}
          </option>
        </select>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline" @click="modalVisible = false">取消</button>
      <button type="button" class="btn" :disabled="saving" @click="save">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </template>
  </BaseModal>
</template>
