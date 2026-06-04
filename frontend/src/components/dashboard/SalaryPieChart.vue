<template>
  <div class="chart-card" v-loading="loading">
    <div class="chart-title">薪资范围分布</div>
    <div class="chart-container" ref="chartRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useChart } from '@/composables/useChart'
import type { SalaryDistribution } from '@/types/dashboard'

const props = defineProps<{
  data: SalaryDistribution[]
  loading?: boolean
}>()

const chartRef = ref<HTMLElement | null>(null)
const { setOptions } = useChart(chartRef)

const COLORS = ['#91CC75', '#73C0DE', '#5470C6', '#FAC858', '#EE6666', '#FC8452']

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
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          padAngle: 2,
          itemStyle: { borderRadius: 4 },
          data: data.map((d, i) => ({
            value: d.count,
            name: d.range,
            itemStyle: { color: COLORS[i % COLORS.length] },
          })),
        },
      ],
    })
  },
  { immediate: true, flush: 'post' }
)
</script>
