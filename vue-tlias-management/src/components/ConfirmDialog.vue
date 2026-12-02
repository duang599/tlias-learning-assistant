<script setup>
import { storeToRefs } from 'pinia'
import BaseModal from '@/components/BaseModal.vue'
import { useUiStore } from '@/stores/ui'

const ui = useUiStore()
const { confirmState } = storeToRefs(ui)
</script>

<template>
  <BaseModal
    :visible="confirmState.visible"
    :title="confirmState.title"
    :width="560"
    @close="ui.settleConfirm(false)"
  >
    <div class="confirm-body">
      <p>{{ confirmState.message }}</p>
    </div>
    <template #footer>
      <div class="confirm-footer">
        <button type="button" class="btn" @click="ui.settleConfirm(true)">
          {{ confirmState.okText }}
        </button>
        <button type="button" class="btn btn-cancel" @click="ui.settleConfirm(false)">
          {{ confirmState.cancelText }}
        </button>
      </div>
    </template>
  </BaseModal>
</template>
