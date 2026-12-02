<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { deptApi, empApi } from '@/api'
import { connectionLabel } from '@/api/http'
import BaseModal from '@/components/BaseModal.vue'
import { useUiStore } from '@/stores/ui'
import { formatDate, formatDateTime, pageItems } from '@/utils/format'

const ui = useUiStore()
const fallbackAvatar = '/images/avatar.svg'
const rows = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const statusText = ref('正在连接后端...')
const statusType = ref('')
const selectedIds = ref([])
const jumpValue = ref(1)

const query = reactive({ name: '', gender: '', start: '', end: '' })
const appliedQuery = reactive({ ...query })

const modalVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const uploading = ref(false)
const departments = ref([])
const avatarUrl = ref('')
const localPreviewUrl = ref('')
const fileInput = ref(null)
const form = reactive({})
const workItems = ref([])

const jobs = { 1: '班主任', 2: '讲师', 3: '学工主管', 4: '教研主管', 5: '咨询师' }
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))
const pageList = computed(() => pageItems(page.value, pageCount.value))
const allSelected = computed(
  () => rows.value.length > 0 && rows.value.every((employee) => selectedIds.value.includes(employee.id)),
)
const someSelected = computed(
  () => selectedIds.value.length > 0 && selectedIds.value.length < rows.value.length,
)
const avatarDisplay = computed(() => localPreviewUrl.value || avatarUrl.value || fallbackAvatar)

function emptyForm() {
  return {
    username: '',
    name: '',
    gender: '',
    phone: '',
    job: '',
    salary: '',
    deptId: '',
    entryDate: '',
  }
}

function emptyWork() {
  return { begin: '', end: '', company: '', job: '' }
}

function resetForm() {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, emptyForm())
  workItems.value = [emptyWork()]
  avatarUrl.value = ''
  clearLocalPreview()
  if (fileInput.value) fileInput.value.value = ''
}

function clearLocalPreview() {
  if (localPreviewUrl.value) URL.revokeObjectURL(localPreviewUrl.value)
  localPreviewUrl.value = ''
}

async function loadDepartments() {
  try {
    const list = await deptApi.list()
    departments.value = Array.isArray(list) ? list : []
  } catch {
    departments.value = []
  }
}

async function loadData() {
  if (loading.value) return
  loading.value = true
  statusType.value = ''
  statusText.value = '正在查询...'
  selectedIds.value = []
  try {
    const result = await empApi.page({
      page: page.value,
      pageSize: pageSize.value,
      name: appliedQuery.name,
      gender: appliedQuery.gender,
      begin: appliedQuery.start,
      end: appliedQuery.end,
    })
    total.value = Number(result?.total || 0)
    rows.value = result?.rows || []
    const pages = Math.max(1, Math.ceil(total.value / pageSize.value))
    if (page.value > pages) {
      page.value = pages
      loading.value = false
      return loadData()
    }
    jumpValue.value = page.value
    statusType.value = 'ok'
    statusText.value = `● 已连接后端 ${connectionLabel()} ，共 ${total.value} 条数据`
  } catch (error) {
    total.value = 0
    rows.value = []
    statusType.value = 'error'
    statusText.value = `● 查询失败：${error.message}`
  } finally {
    loading.value = false
  }
}

function search() {
  Object.assign(appliedQuery, {
    name: query.name.trim(),
    gender: query.gender,
    start: query.start,
    end: query.end,
  })
  page.value = 1
  loadData()
}

function resetSearch() {
  Object.assign(query, { name: '', gender: '', start: '', end: '' })
  search()
}

function changePage(nextPage) {
  const target = Math.min(Math.max(Number(nextPage) || 1, 1), pageCount.value)
  if (target === page.value) {
    jumpValue.value = page.value
    return
  }
  page.value = target
  loadData()
}

function jumpToPage() {
  changePage(jumpValue.value)
}

function changePageSize() {
  page.value = 1
  loadData()
}

function toggleAll(event) {
  selectedIds.value = event.target.checked ? rows.value.map((employee) => employee.id) : []
}

function toggleEmployee(id, checked) {
  if (checked) {
    if (!selectedIds.value.includes(id)) selectedIds.value = [...selectedIds.value, id]
  } else {
    selectedIds.value = selectedIds.value.filter((item) => item !== id)
  }
}

function departmentName(employee) {
  return employee.deptName || employee.dept || (employee.deptId ? `部门${employee.deptId}` : '')
}

function jobName(job) {
  if (job === null || job === undefined || job === '') return ''
  return jobs[job] || job
}

async function openAdd() {
  editingId.value = null
  resetForm()
  await loadDepartments()
  modalVisible.value = true
}

function fillForm(employee) {
  Object.assign(form, {
    username: employee.username || '',
    name: employee.name || '',
    gender: employee.gender ?? '',
    phone: employee.phone || '',
    job: employee.job ?? '',
    salary: employee.salary ?? '',
    deptId: employee.deptId ?? '',
    entryDate: employee.entryDate ? String(employee.entryDate).slice(0, 10) : '',
  })
  avatarUrl.value = employee.image || employee.avatar || ''
  clearLocalPreview()
  workItems.value = Array.isArray(employee.exprList) && employee.exprList.length
    ? employee.exprList.map((item) => ({
        begin: item.begin ? String(item.begin).slice(0, 10) : '',
        end: item.end ? String(item.end).slice(0, 10) : '',
        company: item.company || '',
        job: item.job || '',
      }))
    : [emptyWork()]
}

async function openEdit(employee) {
  editingId.value = employee.id
  resetForm()
  fillForm(employee)
  modalVisible.value = true
  loadDepartments()
  try {
    const detail = await empApi.get(employee.id)
    if (editingId.value === employee.id && detail) fillForm(detail)
  } catch (error) {
    const message =
      error.status === 404
        ? `后端还没有回显接口（GET /emps/${employee.id}），工作经历无法回显`
        : `员工详情加载失败：${error.message}`
    ui.notify(message, 'error')
  }
}

async function uploadAvatar(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    event.target.value = ''
    return ui.notify('只能上传图片文件', 'error')
  }
  if (file.size > 2 * 1024 * 1024) {
    event.target.value = ''
    return ui.notify('图片大小不能超过 2M', 'error')
  }

  clearLocalPreview()
  localPreviewUrl.value = URL.createObjectURL(file)
  uploading.value = true
  ui.notify('图片上传中...')
  try {
    const url = await empApi.upload(file)
    avatarUrl.value = url
    ui.notify('图片上传成功', 'success')
  } catch (error) {
    clearLocalPreview()
    avatarUrl.value = ''
    event.target.value = ''
    ui.notify(`图片上传失败：${error.message}`, 'error')
  } finally {
    uploading.value = false
  }
}

function buildPayload() {
  const username = form.username.trim()
  const name = form.name.trim()
  const phone = form.phone.trim()
  if (username.length < 2 || username.length > 20) throw new Error('用户名需要 2-20 个字')
  if (name.length < 2 || name.length > 10) throw new Error('姓名需要 2-10 个字')
  if (!form.gender) throw new Error('请选择性别')
  if (!/^1\d{10}$/.test(phone)) throw new Error('请输入正确的 11 位手机号')

  const exprList = workItems.value
    .map((item) => ({
      begin: item.begin || null,
      end: item.end || null,
      company: item.company.trim() || null,
      job: item.job.trim() || null,
    }))
    .filter((item) => item.begin || item.end || item.company || item.job)

  const payload = {
    username,
    name,
    gender: Number(form.gender),
    phone,
    job: form.job === '' ? null : Number(form.job),
    salary: form.salary === '' ? null : Number(form.salary),
    entryDate: form.entryDate || null,
    deptId: form.deptId === '' ? null : Number(form.deptId),
    image: avatarUrl.value || null,
    exprList,
  }
  if (editingId.value) payload.id = editingId.value
  return payload
}

async function saveEmployee() {
  if (saving.value) return
  if (uploading.value) return ui.notify('头像正在上传，请稍候', 'error')

  let payload
  try {
    payload = buildPayload()
  } catch (error) {
    ui.notify(error.message, 'error')
    return
  }

  const isEdit = Boolean(editingId.value)
  saving.value = true
  try {
    if (isEdit) await empApi.update(payload)
    else await empApi.add(payload)
    modalVisible.value = false
    ui.notify(isEdit ? '修改成功' : '新增员工成功', 'success')
    page.value = 1
    await loadData()
  } catch (error) {
    let message = error.message
    if (error.status === 500) message = `${isEdit ? '修改' : '新增'}失败：用户名或手机号已存在，请换一个`
    if (error.status === 400) message = `${isEdit ? '修改' : '新增'}失败：提交的数据格式不正确`
    ui.notify(message, 'error')
  } finally {
    saving.value = false
  }
}

async function deleteEmployees(ids, title = '删除员工') {
  if (!ids.length) return
  const accepted = await ui.confirm(
    ids.length > 1 ? `您确定要删除选中的 ${ids.length} 名员工吗？` : '您确定要删除该员工吗？',
    { title },
  )
  if (!accepted) return
  try {
    await empApi.remove(ids)
    ui.notify(ids.length > 1 ? `已删除 ${ids.length} 名员工` : '删除成功', 'success')
    await loadData()
  } catch (error) {
    ui.notify(error.message || '删除失败', 'error')
  }
}

function batchDelete() {
  if (!selectedIds.value.length) return ui.notify('请先勾选要删除的员工', 'error')
  deleteEmployees([...selectedIds.value])
}

function addWorkRow() {
  workItems.value.push(emptyWork())
}

function removeWorkRow(index) {
  workItems.value.splice(index, 1)
}

onMounted(loadData)
onBeforeUnmount(clearLocalPreview)
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>员工管理</h1>
  </div>
  <div class="content">
    <section class="search-box">
      <div class="search-item">
        <label for="employee-name">姓名</label>
        <input
          id="employee-name"
          v-model="query.name"
          type="text"
          placeholder="请输入员工姓名"
          @keydown.enter="search"
        />
      </div>
      <div class="search-item">
        <label for="employee-gender">性别</label>
        <select id="employee-gender" v-model="query.gender">
          <option value="">请选择</option>
          <option value="1">男</option>
          <option value="2">女</option>
        </select>
      </div>
      <div class="search-item">
        <label>入职时间</label>
        <div class="range">
          <input v-model="query.start" type="date" aria-label="入职时间开始" @keydown.enter="search" />
          <span>到</span>
          <input v-model="query.end" type="date" aria-label="入职时间结束" @keydown.enter="search" />
        </div>
      </div>
      <div class="search-btns">
        <button type="button" class="btn" @click="search">查询</button>
        <button type="button" class="btn" @click="resetSearch">清空</button>
      </div>
    </section>

    <section class="table-wrap">
      <div class="table-toolbar">
        <button type="button" class="btn" @click="openAdd">＋ 新增员工</button>
        <button type="button" class="btn btn-danger" @click="batchDelete">批量删除</button>
        <span class="status-dot" :class="statusType">{{ statusText }}</span>
      </div>
      <div class="table-scroll">
        <table class="table">
          <thead>
            <tr>
              <th style="width: 44px">
                <input
                  type="checkbox"
                  :checked="allSelected"
                  :indeterminate="someSelected"
                  aria-label="全选当前页"
                  @change="toggleAll"
                />
              </th>
              <th>姓名</th>
              <th>性别</th>
              <th>头像</th>
              <th>所属部门</th>
              <th>职位</th>
              <th>入职日期</th>
              <th>最后操作时间</th>
              <th style="width: 120px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="employee in rows" :key="employee.id">
              <td>
                <input
                  type="checkbox"
                  :checked="selectedIds.includes(employee.id)"
                  :aria-label="`选择${employee.name}`"
                  @change="toggleEmployee(employee.id, $event.target.checked)"
                />
              </td>
              <td>{{ employee.name }}</td>
              <td>{{ employee.gender === 1 || employee.gender === '1' ? '男' : employee.gender === 2 || employee.gender === '2' ? '女' : '' }}</td>
              <td>
                <img
                  class="avatar"
                  :src="employee.image || employee.avatar || fallbackAvatar"
                  :alt="`${employee.name}的头像`"
                  @error="($event.currentTarget.onerror = null), ($event.currentTarget.src = fallbackAvatar)"
                />
              </td>
              <td>{{ departmentName(employee) }}</td>
              <td>{{ jobName(employee.job ?? employee.position) }}</td>
              <td>{{ formatDate(employee.entryDate || employee.hire) }}</td>
              <td>{{ formatDateTime(employee.updateTime || employee.last) }}</td>
              <td class="oper">
                <button type="button" @click="openEdit(employee)">编辑</button>
                <button type="button" class="link-del" @click="deleteEmployees([employee.id])">删除</button>
              </td>
            </tr>
            <tr v-if="!rows.length">
              <td colspan="9" class="empty">{{ loading ? '加载中...' : '暂无数据' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination pager">
        <div class="pg-size">
          <span>每页展示记录数</span>
          <select v-model.number="pageSize" @change="changePageSize">
            <option :value="5">5</option>
            <option :value="10">10</option>
            <option :value="20">20</option>
            <option :value="50">50</option>
          </select>
        </div>
        <span class="pg-total">共 <b>{{ total }}</b> 条数据</span>
        <div class="pg-list">
          <button
            type="button"
            class="pg-btn"
            :class="{ disabled: page <= 1 }"
            :disabled="page <= 1"
            @click="changePage(page - 1)"
          >
            ‹
          </button>
          <template v-for="(item, index) in pageList" :key="`${item}-${index}`">
            <span v-if="item === '...'" class="pg-ellipsis">…</span>
            <button
              v-else
              type="button"
              class="pg-num"
              :class="{ active: item === page }"
              @click="changePage(item)"
            >
              {{ item }}
            </button>
          </template>
          <button
            type="button"
            class="pg-btn"
            :class="{ disabled: page >= pageCount }"
            :disabled="page >= pageCount"
            @click="changePage(page + 1)"
          >
            ›
          </button>
        </div>
        <div class="pg-jump">
          跳至
          <input
            v-model.number="jumpValue"
            type="number"
            min="1"
            :max="pageCount"
            @keydown.enter="jumpToPage"
            @blur="jumpToPage"
          />
          页
        </div>
      </div>
    </section>
  </div>

  <BaseModal
    :visible="modalVisible"
    :title="editingId ? '修改员工' : '新增员工'"
    @close="modalVisible = false"
  >
    <form class="form-grid" novalidate @submit.prevent="saveEmployee">
      <div class="form-item">
        <label for="employee-form-username"><span class="req">*</span>用户名</label>
        <input
          id="employee-form-username"
          v-model="form.username"
          type="text"
          maxlength="20"
          placeholder="请输入员工用户名, 2-20个字"
        />
      </div>
      <div class="form-item">
        <label for="employee-form-name"><span class="req">*</span>姓名</label>
        <input
          id="employee-form-name"
          v-model="form.name"
          type="text"
          maxlength="10"
          placeholder="请输入员工姓名, 2-10个字"
        />
      </div>
      <div class="form-item">
        <label for="employee-form-gender"><span class="req">*</span>性别</label>
        <select id="employee-form-gender" v-model="form.gender">
          <option value="">请选择</option>
          <option :value="1">男</option>
          <option :value="2">女</option>
        </select>
      </div>
      <div class="form-item">
        <label for="employee-form-phone"><span class="req">*</span>手机号</label>
        <input id="employee-form-phone" v-model="form.phone" type="text" maxlength="11" placeholder="请输入员工手机号" />
      </div>
      <div class="form-item">
        <label for="employee-form-job">职位</label>
        <select id="employee-form-job" v-model="form.job">
          <option value="">请选择</option>
          <option v-for="(label, value) in jobs" :key="value" :value="Number(value)">{{ label }}</option>
        </select>
      </div>
      <div class="form-item">
        <label for="employee-form-salary">薪资</label>
        <input id="employee-form-salary" v-model="form.salary" type="number" min="0" placeholder="请输入员工薪资" />
      </div>
      <div class="form-item">
        <label for="employee-form-dept">所属部门</label>
        <select id="employee-form-dept" v-model="form.deptId">
          <option value="">请选择</option>
          <option v-for="dept in departments" :key="dept.id" :value="dept.id">{{ dept.name }}</option>
        </select>
      </div>
      <div class="form-item">
        <label for="employee-form-entry">入职日期</label>
        <input id="employee-form-entry" v-model="form.entryDate" type="date" />
      </div>

      <div class="form-item full">
        <label>头像</label>
        <div class="avatar-upload">
          <div class="preview">
            <img :src="avatarDisplay" alt="头像预览" />
          </div>
          <div class="tips">
            图片大小不超过 2M<br />
            仅能上传 PNG、JPEG、JPG 等图片<br />
            建议上传 200*200 或 300*300 尺寸的照片
            <input
              ref="fileInput"
              type="file"
              accept="image/*"
              style="display: none"
              @change="uploadAvatar"
            />
            <br />
            <span class="up" @click="fileInput?.click()">
              {{ uploading ? '上传中...' : '上传图片' }}
            </span>
          </div>
        </div>
      </div>

      <div class="form-item full">
        <label>工作经历</label>
        <div>
          <div v-for="(work, index) in workItems" :key="index" class="work-row">
            <input v-model="work.begin" class="w-begin" type="date" aria-label="工作经历开始时间" />
            <span class="dash">—</span>
            <input v-model="work.end" class="w-end" type="date" aria-label="工作经历结束时间" />
            <input v-model="work.company" class="w-company" type="text" maxlength="50" placeholder="公司名称" />
            <input v-model="work.job" class="w-job" type="text" maxlength="50" placeholder="职位" />
            <button type="button" class="btn btn-danger btn-sm" @click="removeWorkRow(index)">删除</button>
          </div>
        </div>
        <div style="margin-top: 12px; text-align: right">
          <button type="button" class="btn btn-success" @click="addWorkRow">＋ 添加工作经历</button>
        </div>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline" @click="modalVisible = false">取消</button>
      <button type="button" class="btn" :disabled="saving || uploading" @click="saveEmployee">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </template>
  </BaseModal>
</template>
