<script setup>
import { reactive } from 'vue'
import { useUiStore } from '@/stores/ui'

const ui = useUiStore()
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

function reset() {
  form.oldPassword = ''
  form.newPassword = ''
  form.confirmPassword = ''
}

function submit() {
  if (!form.oldPassword) return ui.notify('请输入原密码', 'error')
  if (!form.newPassword) return ui.notify('请输入新密码', 'error')
  if (form.newPassword.length < 6) return ui.notify('密码长度不能少于6位', 'error')
  if (form.newPassword !== form.confirmPassword) {
    return ui.notify('两次输入的新密码不一致', 'error')
  }

  ui.notify('密码修改成功', 'success')
  reset()
}
</script>

<template>
  <div class="page-title">
    <span class="bar"></span>
    <h1>修改密码</h1>
  </div>
  <div class="content password-content">
    <section class="card password-card">
      <form novalidate @submit.prevent="submit">
        <div class="form-item" style="margin-bottom: 20px">
          <label for="oldPassword"><span class="req">*</span>原密码</label>
          <input id="oldPassword" v-model="form.oldPassword" type="password" placeholder="请输入原密码" />
        </div>
        <div class="form-item" style="margin-bottom: 20px">
          <label for="newPassword"><span class="req">*</span>新密码</label>
          <input id="newPassword" v-model="form.newPassword" type="password" placeholder="请输入新密码" />
        </div>
        <div class="form-item" style="margin-bottom: 28px">
          <label for="confirmPassword"><span class="req">*</span>确认新密码</label>
          <input
            id="confirmPassword"
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
          />
        </div>
        <div class="form-actions">
          <button type="submit" class="btn">修改密码</button>
          <button type="button" class="btn btn-outline" @click="reset">重置</button>
        </div>
      </form>
    </section>
  </div>
</template>
