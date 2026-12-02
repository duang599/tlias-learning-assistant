<script setup>
import { computed } from 'vue'
import { pageItems } from '@/utils/format'

const props = defineProps({
  page: { type: Number, required: true },
  total: { type: Number, required: true },
  pageSize: { type: Number, required: true },
})

const emit = defineEmits(['change'])
const pages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))
const items = computed(() => pageItems(props.page, pages.value))

function go(page) {
  if (page === '...' || page < 1 || page > pages.value || page === props.page) return
  emit('change', page)
}
</script>

<template>
  <div class="pagination">
    <span class="total">共 {{ total }} 条记录，每页 {{ pageSize }} 条</span>
    <button
      type="button"
      class="pg-btn"
      :class="{ disabled: page === 1 }"
      @click="go(page - 1)"
    >
      上一页
    </button>
    <template v-for="(item, index) in items" :key="`${item}-${index}`">
      <span v-if="item === '...'" class="pg-ellipsis">…</span>
      <button
        v-else
        type="button"
        class="pg-num"
        :class="{ active: item === page }"
        @click="go(item)"
      >
        {{ item }}
      </button>
    </template>
    <button
      type="button"
      class="pg-btn"
      :class="{ disabled: page === pages }"
      @click="go(page + 1)"
    >
      下一页
    </button>
  </div>
</template>
