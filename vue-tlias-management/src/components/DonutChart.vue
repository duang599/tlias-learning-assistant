<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  data: { type: Array, default: () => [] },
  colors: {
    type: Array,
    default: () => ['#009df2', '#35b6ff', '#7fd0fb', '#b0a9f6', '#ffb04a', '#ff8f7a'],
  },
})

const total = computed(() =>
  props.data.reduce((sum, item) => sum + (Number(item.value) || 0), 0),
)
const radius = 90
const circumference = 2 * Math.PI * radius

// 出场动画：整圈从 12 点方向顺时针「扫」出来的时长（毫秒）
const DURATION = 1200
const progress = ref(0)
let rafId = 0

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function easeInOutCubic(t) {
  return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2
}

function stop() {
  cancelAnimationFrame(rafId)
  rafId = 0
}

function play() {
  stop()
  if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
    progress.value = 1
    return
  }

  progress.value = 0
  const startTime = performance.now()
  const step = (now) => {
    const t = clamp((now - startTime) / DURATION, 0, 1)
    progress.value = easeInOutCubic(t)
    if (t < 1) {
      rafId = requestAnimationFrame(step)
    } else {
      rafId = 0
    }
  }
  rafId = requestAnimationFrame(step)
}

// 扫描指针当前已走过的弧长
const sweep = computed(() => circumference * progress.value)

const segments = computed(() => {
  let offset = 0
  return props.data.map((item, index) => {
    const value = Number(item.value) || 0
    const full = total.value ? (value / total.value) * circumference : 0
    // 只绘制「指针已经扫过」的那一段，指针未到达的段长度为 0
    const visible = clamp(sweep.value - offset, 0, full)
    const segment = {
      ...item,
      color: props.colors[index % props.colors.length],
      dasharray: `${visible.toFixed(2)} ${(circumference - visible).toFixed(2)}`,
      dashoffset: (-offset).toFixed(2),
    }
    offset += full
    return segment
  })
})

const displayTotal = computed(() => Math.round(total.value * progress.value))

watch(
  () => props.data,
  () => play(),
)
onMounted(play)
onBeforeUnmount(stop)
</script>

<template>
  <div class="donut-wrap">
    <svg width="240" height="240" viewBox="0 0 240 240" aria-label="环形统计图">
      <circle
        cx="120"
        cy="120"
        :r="radius"
        fill="none"
        stroke="#eef2f6"
        stroke-width="26"
      />
      <circle
        v-for="segment in segments"
        :key="segment.label"
        cx="120"
        cy="120"
        :r="radius"
        fill="none"
        :stroke="segment.color"
        stroke-width="26"
        :stroke-dasharray="segment.dasharray"
        :stroke-dashoffset="segment.dashoffset"
        transform="rotate(-90 120 120)"
      >
        <title>{{ segment.label }} {{ segment.value }}人</title>
      </circle>
    </svg>
    <div class="donut-center">
      <div class="n">{{ displayTotal }}</div>
      <div class="t">总人数</div>
    </div>
  </div>
  <div class="legend">
    <span
      v-for="(segment, index) in segments"
      :key="segment.label"
      class="item"
      :style="{ animationDelay: `${index * 70}ms` }"
    >
      <span class="dot" :style="{ background: segment.color }"></span>
      {{ segment.label }} {{ segment.value }}人
    </span>
  </div>
</template>
