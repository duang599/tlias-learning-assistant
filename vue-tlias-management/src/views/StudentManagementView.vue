<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { clazzApi, studentApi } from '@/api'
import { connectionLabel } from '@/api/http'
import BaseModal from '@/components/BaseModal.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import { useUiStore } from '@/stores/ui'
import { formatDateTime } from '@/utils/format'

const ui = useUiStore()
const rows = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 8
const loading = ref(false)
const statusText = ref('正在连接后端...')
const statusType = ref('')
const classes = ref([])
const selectedIds = ref([])

const query = reactive({
  name: '',
  gender: '',
  clazzId: '',
  begin: '',
  end: '',
})
const appliedQuery = reactive({ ...query })

const studentModalVisible = ref(false)
const violationModalVisible = ref(false)
const editingId = ref(null)
const violationId = ref(null)
const saving = ref(false)
const form = reactive({})
const violationForm = reactive({ name: '', violationCount: 0, violationScore: 0 })

const genders = { 1: '男', 2: '女' }
const degrees = { 1: '初中', 2: '高中', 3: '大专', 4: '本科', 5: '硕士', 6: '博士' }

const allSelected = computed(
  () => rows.value.length > 0 && rows.value.every((student) => selectedIds.value.includes(student.id)),
)
const someSelected = computed(
  () => selectedIds.value.length > 0 && selectedIds.value.length < rows.value.length,
)

function emptyForm() {
  return {
    name: '',
    no: '',
    gender: '',
    phone: '',
    idCard: '',
    isCollege: 1,
    address: '',
    degree: '',
    graduationDate: '',
    clazzId: '',
  }
}

function resetForm() {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, emptyForm())
}

async function loadClasses() {
  try {
    const list = await clazzApi.list()
    classes.value = Array.isArray(list) ? list : []
  } catch (error) {
    ui.notify(`班级列表加载失败：${error.message}`, 'error')
  }
}

async function loadData() {
  if (loading.value) return
  loading.value = true
  statusType.value = ''
  statusText.value = '正在查询...'
  selectedIds.value = []
  try {
    const result = await studentApi.page({
      page: page.value,
      pageSize,
      ...appliedQuery,
    })
    total.value = Number(result?.total || 0)
    rows.value = result?.rows || []
    const pages = Math.max(1, Math.ceil(total.value / pageSize))
    if (page.value > pages) {
      page.value = pages
      loading.value = false
      return loadData()
    }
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
    clazzId: query.clazzId,
    begin: query.begin,
    end: query.end,
  })
  page.value = 1
  loadData()
}

function resetSearch() {
  Object.assign(query, { name: '', gender: '', clazzId: '', begin: '', end: '' })
  search()
}

function changePage(nextPage) {
  page.value = nextPage
  loadData()
}

function toggleAll(event) {
  selectedIds.value = event.target.checked ? rows.value.map((student) => student.id) : []
}

function toggleStudent(id, checked) {
  if (checked) {
    if (!selectedIds.value.includes(id)) selectedIds.value = [...selectedIds.value, id]
  } else {
    selectedIds.value = selectedIds.value.filter((item) => item !== id)
  }
}

function openAdd() {
  editingId.value = null
  resetForm()
  loadClasses()
  studentModalVisible.value = true
}

function fillForm(student) {
  Object.assign(form, {
    name: student.name || '',
    no: student.no || '',
    gender: student.gender ?? '',
    phone: student.phone || '',
    idCard: student.idCard || '',
    isCollege: student.isCollege ?? 1,
    address: student.address || '',
    degree: student.degree ?? '',
    graduationDate: student.graduationDate ? String(student.graduationDate).slice(0, 10) : '',
    clazzId: student.clazzId ?? '',
  })
}

async function openEdit(student) {
  try {
    const detail = await studentApi.get(student.id)
    if (!detail) {
      ui.notify('回显失败：后端没有返回学员数据', 'error')
      return
    }
    editingId.value = student.id
    resetForm()
    fillForm(detail)
    await loadClasses()
    studentModalVisible.value = true
  } catch (error) {
    const message =
      error.status === 404 || error.status === 405
        ? `后端还没有学员回显接口（GET /students/${student.id} 返回 ${error.status}）`
        : error.message
    ui.notify(message, 'error')
  }
}

async function saveStudent() {
  if (saving.value) return
  const name = form.name.trim()
  const phone = form.phone.trim()
  if (name.length < 2 || name.length > 10) return ui.notify('请输入2-10个字的姓名', 'error')
  if (!form.no.trim()) return ui.notify('请输入学号', 'error')
  if (!form.gender) return ui.notify('请选择性别', 'error')
  if (!/^1\d{10}$/.test(phone)) return ui.notify('请输入正确的11位手机号', 'error')
  if (!form.idCard.trim()) return ui.notify('请输入身份证号', 'error')
  if (!form.clazzId) return ui.notify('请选择所属班级', 'error')

  const payload = {
    name,
    no: form.no.trim(),
    gender: Number(form.gender),
    phone,
    idCard: form.idCard.trim(),
    isCollege: Number(form.isCollege),
    address: form.address.trim() || null,
    degree: form.degree === '' ? null : Number(form.degree),
    graduationDate: form.graduationDate || null,
    clazzId: Number(form.clazzId),
  }
  if (editingId.value) payload.id = editingId.value

  const isEdit = Boolean(editingId.value)
  saving.value = true
  try {
    if (isEdit) await studentApi.update(payload)
    else await studentApi.add(payload)
    studentModalVisible.value = false
    ui.notify(isEdit ? '修改成功' : '新增学员成功', 'success')
    page.value = 1
    await loadData()
  } catch (error) {
    let message = error.message
    if (error.status === 500) message = `${isEdit ? '修改' : '新增'}失败：学号、手机号或身份证号已存在，请换一个`
    if (error.status === 400) message = `${isEdit ? '修改' : '新增'}失败：提交的数据格式不正确`
    ui.notify(message, 'error')
  } finally {
    saving.value = false
  }
}

function openViolation(student) {
  violationId.value = student.id
  violationForm.name = student.name || ''
  violationForm.violationCount = student.violationCount ?? 0
  violationForm.violationScore = student.violationScore ?? 0
  violationModalVisible.value = true
}

async function saveViolation() {
  if (saving.value || violationId.value === null) return
  if (violationForm.violationCount === '' || Number(violationForm.violationCount) < 0) {
    return ui.notify('请输入违纪次数', 'error')
  }
  if (violationForm.violationScore === '' || Number(violationForm.violationScore) < 0) {
    return ui.notify('请输入违纪扣分', 'error')
  }

  saving.value = true
  try {
    await studentApi.violation({
      id: violationId.value,
      violationCount: Number(violationForm.violationCount),
      violationScore: Number(violationForm.violationScore),
    })
    violationModalVisible.value = false
    ui.notify('违纪信息已更新', 'success')
    await loadData()
  } catch (error) {
    const message =
      error.status === 404 || error.status === 405
        ? `后端还没有违纪处理接口（PUT /students/violation 返回 ${error.status}）`
        : error.message
    ui.notify(message, 'error')
  } finally {
    saving.value = false
  }
}

async function deleteStudents(ids, title = '删除学员') {
  if (!ids.length) return
  const accepted = await ui.confirm(
    ids.length > 1 ? `确定删除选中的 ${ids.length} 名学员吗？` : '确定删除该学员吗？',
    { title },
  )
  if (!accepted) return
  try {
    await studentApi.remove(ids)
    ui.notify(ids.length > 1 ? `已删除 ${ids.length} 名学员` : '删除成功', 'success')
    await loadData()
  } catch (error) {
    ui.notify(error.message || '删除失败', 'error')
  }
}

function batchDelete() {
  if (!selectedIds.value.length) return ui.notify('请先勾选要删除的学员', 'error')
  deleteStudents([...selectedIds.value], '批量删除')
}

onMounted(() => {
  Promise.allSettled([loadClasses(), loadData()])
})
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>学员管理</h1>
  </div>
  <div class="content">
    <section class="search-box">
      <div class="search-item">
        <label for="student-name">姓名</label>
        <input id="student-name" v-model="query.name" type="text" placeholder="请输入学员姓名" />
      </div>
      <div class="search-item">
        <label for="student-gender">性别</label>
        <select id="student-gender" v-model="query.gender">
          <option value="">请选择</option>
          <option value="1">男</option>
          <option value="2">女</option>
        </select>
      </div>
      <div class="search-item">
        <label for="student-class-filter">所属班级</label>
        <select id="student-class-filter" v-model="query.clazzId">
          <option value="">请选择</option>
          <option v-for="clazz in classes" :key="clazz.id" :value="clazz.id">{{ clazz.name }}</option>
        </select>
      </div>
      <div class="search-item">
        <label>毕业时间</label>
        <div class="range">
          <input v-model="query.begin" type="date" aria-label="毕业时间开始" />
          <span>到</span>
          <input v-model="query.end" type="date" aria-label="毕业时间结束" />
        </div>
      </div>
      <div class="search-btns">
        <button type="button" class="btn" @click="search">查询</button>
        <button type="button" class="btn" @click="resetSearch">清空</button>
      </div>
    </section>

    <section class="table-wrap">
      <div class="table-toolbar">
        <button type="button" class="btn" @click="openAdd">＋ 新增学员</button>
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
              <th>学号</th>
              <th>班级</th>
              <th style="width: 70px">性别</th>
              <th>手机号</th>
              <th>最高学历</th>
              <th style="width: 90px">违纪次数</th>
              <th style="width: 90px">违纪扣分</th>
              <th>最后修改时间</th>
              <th style="width: 160px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in rows" :key="student.id">
              <td>
                <input
                  type="checkbox"
                  :checked="selectedIds.includes(student.id)"
                  :aria-label="`选择${student.name}`"
                  @change="toggleStudent(student.id, $event.target.checked)"
                />
              </td>
              <td>{{ student.name }}</td>
              <td>{{ student.no || '—' }}</td>
              <td>{{ student.clazzName || '—' }}</td>
              <td>{{ genders[student.gender] || '—' }}</td>
              <td>{{ student.phone || '—' }}</td>
              <td>{{ degrees[student.degree] || '—' }}</td>
              <td>{{ student.violationCount ?? 0 }}</td>
              <td>{{ student.violationScore ?? 0 }}</td>
              <td>{{ formatDateTime(student.updateTime) }}</td>
              <td class="oper">
                <button type="button" @click="openEdit(student)">编辑</button>
                <button type="button" class="link-violation" @click="openViolation(student)">违纪</button>
                <button type="button" class="link-del" @click="deleteStudents([student.id])">删除</button>
              </td>
            </tr>
            <tr v-if="!rows.length">
              <td colspan="11" class="empty">{{ loading ? '加载中...' : '暂无数据' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar :page="page" :total="total" :page-size="pageSize" @change="changePage" />
    </section>
  </div>

  <BaseModal
    :visible="studentModalVisible"
    :title="editingId ? '修改学员' : '新增学员'"
    @close="studentModalVisible = false"
  >
    <form class="form-grid" novalidate @submit.prevent="saveStudent">
      <div class="form-item">
        <label for="student-form-name"><span class="req">*</span>姓名</label>
        <input id="student-form-name" v-model="form.name" type="text" maxlength="10" placeholder="请输入姓名，2-10个字" />
      </div>
      <div class="form-item">
        <label for="student-form-no"><span class="req">*</span>学号</label>
        <input id="student-form-no" v-model="form.no" type="text" maxlength="10" placeholder="请输入学号" />
      </div>
      <div class="form-item">
        <label for="student-form-gender"><span class="req">*</span>性别</label>
        <select id="student-form-gender" v-model="form.gender">
          <option value="">请选择</option>
          <option :value="1">男</option>
          <option :value="2">女</option>
        </select>
      </div>
      <div class="form-item">
        <label for="student-form-phone"><span class="req">*</span>手机号</label>
        <input id="student-form-phone" v-model="form.phone" type="text" maxlength="11" placeholder="请输入手机号" />
      </div>
      <div class="form-item">
        <label for="student-form-idcard"><span class="req">*</span>身份证号</label>
        <input id="student-form-idcard" v-model="form.idCard" type="text" maxlength="18" placeholder="请输入身份证号" />
      </div>
      <div class="form-item">
        <label for="student-form-college"><span class="req">*</span>是否来自院校</label>
        <select id="student-form-college" v-model="form.isCollege">
          <option :value="1">是</option>
          <option :value="0">否</option>
        </select>
      </div>
      <div class="form-item">
        <label for="student-form-address">联系地址</label>
        <input id="student-form-address" v-model="form.address" type="text" maxlength="100" placeholder="请输入联系地址" />
      </div>
      <div class="form-item">
        <label for="student-form-degree">最高学历</label>
        <select id="student-form-degree" v-model="form.degree">
          <option value="">请选择</option>
          <option v-for="(label, value) in degrees" :key="value" :value="Number(value)">{{ label }}</option>
        </select>
      </div>
      <div class="form-item">
        <label for="student-form-graduation">毕业时间</label>
        <input id="student-form-graduation" v-model="form.graduationDate" type="date" />
      </div>
      <div class="form-item">
        <label for="student-form-class"><span class="req">*</span>所属班级</label>
        <select id="student-form-class" v-model="form.clazzId">
          <option value="">请选择</option>
          <option v-for="clazz in classes" :key="clazz.id" :value="clazz.id">{{ clazz.name }}</option>
        </select>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline" @click="studentModalVisible = false">取消</button>
      <button type="button" class="btn" :disabled="saving" @click="saveStudent">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </template>
  </BaseModal>

  <BaseModal
    :visible="violationModalVisible"
    title="登记违纪"
    :width="460"
    @close="violationModalVisible = false"
  >
    <form novalidate @submit.prevent="saveViolation">
      <div class="form-item" style="margin-bottom: 20px">
        <label for="violation-name">学员</label>
        <input id="violation-name" v-model="violationForm.name" type="text" readonly />
      </div>
      <div class="form-grid" style="padding: 0">
        <div class="form-item">
          <label for="violation-count"><span class="req">*</span>违纪次数</label>
          <input id="violation-count" v-model.number="violationForm.violationCount" type="number" min="0" step="1" />
        </div>
        <div class="form-item">
          <label for="violation-score"><span class="req">*</span>违纪扣分</label>
          <input id="violation-score" v-model.number="violationForm.violationScore" type="number" min="0" step="1" />
        </div>
      </div>
    </form>
    <template #footer>
      <button type="button" class="btn btn-outline" @click="violationModalVisible = false">取消</button>
      <button type="button" class="btn" :disabled="saving" @click="saveViolation">
        {{ saving ? '保存中...' : '保存' }}
      </button>
    </template>
  </BaseModal>
</template>
