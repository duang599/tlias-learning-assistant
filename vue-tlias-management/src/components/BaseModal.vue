<script setup>
import { onBeforeUnmount, watch } from 'vue'

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: '' },
  width: { type: [String, Number], default: 760 },
  closeOnMask: { type: Boolean, default: true },
})

const emit = defineEmits(['close'])

function close() {
  emit('close')
}

function onMaskClick(event) {
  if (props.closeOnMask && event.target === event.currentTarget) close()
}

function onKeydown(event) {
  if (event.key === 'Escape' && props.visible) close()
}

watch(
  () => props.visible,
  (visible) => {
    document.body.style.overflow = visible ? 'hidden' : ''
  },
  { immediate: true },
)

window.addEventListener('keydown', onKeydown)
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  document.body.style.overflow = ''
})
</script>

<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="visible" class="modal-mask show" @click="onMaskClick">
        <section
          class="modal"
          :style="{ width: typeof width === 'number' ? `${width}px` : width }"
          role="dialog"
          aria-modal="true"
          :aria-label="title"
        >
          <header class="modal-header">
            <span class="bar"></span>
            <h3>{{ title }}</h3>
            <button type="button" class="modal-close" aria-label="关闭" @click="close">×</button>
          </header>
          <div class="modal-body">
            <slot />
          </div>
          <footer v-if="$slots.footer" class="modal-footer">
            <slot name="footer" />
          </footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>
