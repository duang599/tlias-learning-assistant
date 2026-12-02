<script setup>
import { onMounted, onUnmounted } from 'vue'
import { RouterView, useRouter } from 'vue-router'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import ToastHost from '@/components/ToastHost.vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

function handleUnauthorized() {
  auth.logout()
  const current = router.currentRoute.value
  if (current.name !== 'login') {
    router.replace({ name: 'login', query: { redirect: current.fullPath } })
  }
}

onMounted(() => window.addEventListener('tlias:unauthorized', handleUnauthorized))
onUnmounted(() => window.removeEventListener('tlias:unauthorized', handleUnauthorized))
</script>

<template>
  <RouterView />
  <ToastHost />
  <ConfirmDialog />
</template>
