<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  data: { type: Array, default: () => [] },
  height: { type: Number, default: 200 },
})

const max = computed(() => Math.max(...props.data.map((item) => Number(item.value) || 0), 1))

// 出场动画：单根柱子生长时长 + 相邻柱子错峰间隔（毫秒）
const DURATION = 620
const STAGGER = 70

const elapsed = ref(0)
let rafId = 0

const totalDuration = computed(() => DURATION + Math.max(props.data.length - 1, 0) * STAGGER)

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function easeOutCubic(t) {
  return 1 - Math.pow(1 - t, 3)
}

function stop() {
  cancelAnimationFrame(rafId)
  rafId = 0
}

function play() {
  stop()
  // 尊重系统「减少动态效果」设置，直接显示最终状态
  if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
    elapsed.value = totalDuration.value
    return
  }

  elapsed.value = 0
  const startTime = performance.now()
  const step = (now) => {
    elapsed.value = clamp(now - startTime, 0, totalDuration.value)
    if (elapsed.value < totalDuration.value) {
      rafId = requestAnimationFrame(step)
    } else {
      rafId = 0
    }
  }
  rafId = requestAnimationFrame(step)
}

// 第 index 根柱子的出场进度（0~1），错峰由 index * STAGGER 实现
function progressOf(index) {
  return easeOutCubic(clamp((elapsed.value - index * STAGGER) / DURATION, 0, 1))
}

function barHeight(value, index) {
  const full = Math.max(Math.round(((Number(value) || 0) / max.value) * props.height), 4)
  const progress = progressOf(index)
  return progress >= 1 ? full : Math.max(full * progress, 1)
}

function shownValue(value, index) {
  return Math.round((Number(value) || 0) * progressOf(index))
}

watch(
  () => props.data,
  () => play(),
)
onMounted(play)
onBeforeUnmount(stop)
</script>

<template>
  <div class="bar-chart">
    <div v-for="(item, index) in data" :key="item.label" class="bar-col">
      <div class="bar-val">{{ shownValue(item.value, index) }}</div>
      <div
        class="bar"
        :style="{ height: `${barHeight(item.value, index)}px` }"
        :title="`${item.label} ${item.value}`"
      ></div>
      <div class="bar-label" :title="item.label">{{ item.label }}</div>
    </div>
    <div v-if="!data.length" class="chart-empty">暂无统计数据</div>
  </div>
</template>
