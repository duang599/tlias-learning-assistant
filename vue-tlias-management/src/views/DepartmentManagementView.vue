<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { deptApi } from '@/api'
import { connectionLabel } from '@/api/http'
import BaseModal from '@/components/BaseModal.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { useUiStore } from '@/stores/ui'
import { formatDateTime } from '@/utils/format'

const ui = useUiStore()
const departments = ref([])
const filterName = ref('')
const currentPage = ref(1)
const pageSize = 10
const loading = ref(false)
const loadError = ref('')
const statusText = ref('正在连接后端...')
const statusType = ref('')

const modalVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ name: '' })

const filtered = computed(() => {
  const keyword = filterName.value.trim()
  if (!keyword) return departments.value
  return departments.value.filter((item) => String(item.name || '').includes(keyword))
})

const pageRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filtered.value.slice(start, start + pageSize)
})

async function loadDepartments(manual = false) {
  loading.value = true
  loadError.value = ''
  statusType.value = ''
  statusText.value = '正在加载...'
  try {
    const data = await deptApi.list()
    departments.value = Array.isArray(data) ? data : []
    currentPage.value = 1
    statusType.value = 'ok'
    statusText.value = `● 已连接后端 ${connectionLabel()}`
    if (manual) ui.notify('刷新成功', 'success')
  } catch (error) {
    departments.value = []
    currentPage.value = 1
    loadError.value = error.message
    statusType.value = 'error'
    statusText.value = '● 未连接后端'
    ui.notify(error.message, 'error')
  } finally {
    loading.value = false
  }
}

function search() {
  currentPage.value = 1
}

function resetSearch() {
  filterName.value = ''
  currentPage.value = 1
}

function openAdd() {
  editingId.value = null
  form.name = ''
  modalVisible.value = true
}

function openEdit(dept) {
  editingId.value = dept.id
  form.name = dept.name || ''
  modalVisible.value = true
}

async function save() {
  const name = form.name.trim()
  if (!name) return ui.notify('请输入部门名称', 'error')
  if (name.length > 20) return ui.notify('部门名称不能超过20个字', 'error')

  saving.value = true
  try {
    const isEdit = Boolean(editingId.value)
    if (isEdit) await deptApi.update(editingId.value, name)
    else await deptApi.add(name)
    modalVisible.value = false
    ui.notify(isEdit ? '修改成功' : '新增成功', 'success')
    await loadDepartments()
  } catch (error) {
    ui.notify(error.message, 'error')
  } finally {
    saving.value = false
  }
}

async function remove(dept) {
  const accepted = await ui.confirm(`确定删除部门【${dept.name}】吗？`)
  if (!accepted) return

  try {
    await deptApi.remove(dept.id)
    ui.notify('删除成功', 'success')
    await loadDepartments()
  } catch (error) {
    ui.notify(error.message, 'error')
  }
}

onMounted(() => loadDepartments())
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>部门管理</h1>
  </div>
  <div class="content">
    <section class="search-box">
      <div class="search-item">
        <label for="dept-name">部门名称</label>
        <input
          id="dept-name"
          v-model="filterName"
          type="text"
          placeholder="请输入部门名称"
          @keydown.enter="search"
        />
      </div>
      <div class="search-btns">
        <button type="button" class="btn" @click="search">查询</button>
        <button type="button" class="btn" @click="resetSearch">清空</button>
      </div>
    </section>

    <section class="table-wrap">
      <div class="table-toolbar">
        <button type="button" class="btn" @click="openAdd">＋ 新增部门</button>
        <button type="button" class="btn btn-outline" @click="loadDepartments(true)">刷新</button>
        <span class="status-dot" :class="statusType">{{ statusText }}</span>
      </div>
      <div class="table-scroll">
        <table class="table">
          <thead>
            <tr>
              <th style="width: 100px">序号</th>
              <th>部门名称</th>
              <th>最后操作时间</th>
              <th style="width: 150px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(dept, index) in pageRows" :key="dept.id">
              <td>{{ (currentPage - 1) * pageSize + index + 1 }}</td>
              <td>{{ dept.name }}</td>
              <td>{{ formatDateTime(dept.updateTime || dept.update_time) }}</td>
              <td class="oper">
                <button type="button" @click="openEdit(dept)">编辑</button>
                <button type="button" class="link-del" @click="remove(dept)">删除</button>
              </td>
            </tr>
            <tr v-if="!pageRows.length">
              <td colspan="4" class="empty">
                {{ loading ? '加载中...' : loadError ? `加载失败：${loadError}` : '暂无数据' }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="currentPage"
        :total="filtered.length"
        :page-size="pageSize"
        @change="currentPage = $event"
      />
    </section>
  </div>

  <BaseModal
    :visible="modalVisible"
    :title="editingId ? '修改部门' : '新增部门'"
    :width="440"
    @close="modalVisible = false"
  >
    <form novalidate @submit.prevent="save">
      <div class="form-item">
        <label for="dept-form-name"><span class="req">*</span>部门名称</label>
        <input
          id="dept-form-name"
          v-model="form.name"
          type="text"
          maxlength="20"
          placeholder="请输入部门名称，如：教研部"
        />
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
