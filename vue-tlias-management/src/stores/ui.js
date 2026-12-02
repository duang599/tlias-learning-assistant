import { defineStore } from 'pinia'
import { reactive } from 'vue'

export const useUiStore = defineStore('ui', () => {
  const toast = reactive({ visible: false, message: '', type: '' })
  let toastTimer = null

  function notify(message, type = '') {
    toast.message = String(message || '')
    toast.type = type
    toast.visible = true
    clearTimeout(toastTimer)
    toastTimer = setTimeout(() => {
      toast.visible = false
    }, 2200)
  }

  const confirmState = reactive({
    visible: false,
    title: '提示',
    message: '',
    okText: '确定',
    cancelText: '取消',
  })
  let confirmResolver = null

  function confirm(message, options = {}) {
    if (confirmResolver) {
      confirmResolver(false)
      confirmResolver = null
    }
    confirmState.title = options.title || '提示'
    confirmState.message = String(message ?? '')
    confirmState.okText = options.okText || '确定'
    confirmState.cancelText = options.cancelText || '取消'
    confirmState.visible = true
    return new Promise((resolve) => {
      confirmResolver = resolve
    })
  }

  function settleConfirm(result) {
    confirmState.visible = false
    if (confirmResolver) {
      confirmResolver(result)
      confirmResolver = null
    }
  }

  return { toast, notify, confirmState, confirm, settleConfirm }
})
