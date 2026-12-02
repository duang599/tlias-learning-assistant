<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUiStore } from '@/stores/ui'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const ui = useUiStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const errorMessage = ref('')

function reset() {
  form.username = ''
  form.password = ''
  errorMessage.value = ''
}

async function submit() {
  const username = form.username.trim()
  const password = form.password.trim()
  errorMessage.value = ''

  if (!username) {
    errorMessage.value = '请输入用户名'
    return
  }
  if (!password) {
    errorMessage.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    await auth.login({ username, password })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/home'
    await router.replace(redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/home')
  } catch (error) {
    errorMessage.value = error.message || '登录失败'
    ui.notify(errorMessage.value, 'error')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <div class="login-top">tlias 智能学习辅助系统</div>
    <div class="login-body">
      <div class="login-illustration" aria-hidden="true">
        <div class="ilr">
          <span class="tag" style="left: 30px; top: 60px">务实</span>
          <span class="tag" style="left: 330px; top: 130px">育人</span>
          <span class="tag" style="left: 180px; top: 10px">创新</span>
          <span class="tag" style="left: 10px; top: 200px">责任</span>

          <div
            class="screen"
            style="left: 60px; top: 120px; width: 120px; height: 160px; transform: rotate(-6deg)"
          ></div>
          <div
            class="screen"
            style="left: 200px; top: 70px; width: 150px; height: 200px; transform: rotate(3deg)"
          ></div>
          <div
            class="screen"
            style="left: 330px; top: 150px; width: 110px; height: 150px; transform: rotate(-4deg)"
          ></div>

          <div class="stage">
            <div class="person" style="left: 20px; bottom: 20px">
              <div class="head"></div>
              <div class="body"></div>
              <div class="stand"></div>
            </div>
            <div class="person" style="left: 120px; bottom: 70px">
              <div class="head" style="background: #66a4e0"></div>
              <div class="body" style="background: #7fb3ec; height: 70px"></div>
              <div class="stand"></div>
            </div>
            <div class="person small" style="left: 230px; bottom: 20px">
              <div class="head"></div>
              <div class="body"></div>
              <div class="stand"></div>
            </div>
            <div class="person small" style="left: 290px; bottom: 90px">
              <div class="head" style="background: #5a9bd8"></div>
              <div class="body" style="background: #8fbcf0; height: 60px"></div>
              <div class="stand"></div>
            </div>
            <div class="path"></div>
          </div>
        </div>
      </div>

      <section class="login-panel">
        <div class="l-title">tlias 智能学习辅助系统</div>
        <form novalidate @submit.prevent="submit">
          <div class="l-field">
            <label for="username">用户名<span class="req">*</span></label>
            <input
              id="username"
              v-model="form.username"
              type="text"
              placeholder="请输入员工用户名"
              autocomplete="username"
            />
          </div>
          <div class="l-field">
            <label for="password">密&nbsp;&nbsp;&nbsp;码<span class="req">*</span></label>
            <input
              id="password"
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              autocomplete="current-password"
            />
          </div>
          <div v-if="errorMessage" class="login-error">{{ errorMessage }}</div>
          <div class="l-btns">
            <button type="submit" class="btn" :disabled="loading">
              {{ loading ? '登录中...' : '登 录' }}
            </button>
            <button type="button" class="btn btn-gray" @click="reset">取 消</button>
          </div>
        </form>
      </section>
    </div>
  </main>
</template>
