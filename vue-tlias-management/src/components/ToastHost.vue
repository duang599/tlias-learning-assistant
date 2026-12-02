<script setup>
import { storeToRefs } from 'pinia'
import { useUiStore } from '@/stores/ui'

const ui = useUiStore()
const { toast } = storeToRefs(ui)
</script>

<template>
  <Transition name="toast">
    <div
      v-if="toast.visible"
      class="toast show"
      :class="toast.type"
      role="status"
      aria-live="polite"
    >
      {{ toast.message }}
    </div>
  </Transition>
</template>
