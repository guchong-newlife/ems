<template>
  <div class="chart-card" v-loading="loading">
    <div class="chart-title">年龄段分布</div>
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

const COLORS = ['#5470C6', '#91CC75', '#FAC858', '#EE6666', '#73C0DE']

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
          radius: ['45%', '70%'],
          center: ['50%', '45%'],
          avoidLabelOverlap: false,
          padAngle: 2,
          itemStyle: { borderRadius: 4 },
          label: { show: false },
          emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
          data: data.map((d, i) => ({
            value: d.count,
            name: d.name,
            itemStyle: { color: COLORS[i % COLORS.length] },
          })),
        },
      ],
    })
  },
  { immediate: true, flush: 'post' }
)
</script>
