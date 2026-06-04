<template>
  <div class="chart-card" v-loading="loading">
    <div class="chart-title">绩效等级分布</div>
    <div class="chart-container" ref="chartRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useChart } from '@/composables/useChart'
import type { DistributionItem } from '@/types/dashboard'

const props = defineProps<{
  data: DistributionItem[]
  loading?: boolean
}>()

const chartRef = ref<HTMLElement | null>(null)
const { setOptions } = useChart(chartRef)

const GRADE_COLORS: Record<string, string> = {
  S: '#F56C6C', A: '#E6A23C', B: '#409EFF', C: '#909399', D: '#C0C4CC',
}

watch(
  () => props.data,
  (data) => {
    if (!data || data.length === 0) return
    setOptions({
      tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
      legend: { bottom: 0 },
      series: [
        {
          type: 'pie',
          radius: '65%',
          center: ['50%', '45%'],
          label: { formatter: '{b}\n{d}%' },
          data: data.map(d => ({
            value: d.count,
            name: d.name,
            itemStyle: { color: GRADE_COLORS[d.name] || '#909399' },
          })),
        },
      ],
    })
  },
  { immediate: true, flush: 'post' }
)
</script>
