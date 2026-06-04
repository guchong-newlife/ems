<template>
  <div class="chart-card">
    <div class="chart-title">绩效考核趋势</div>
    <div class="chart-container" ref="chartRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import type { PerformanceTrend } from '@/types/dashboard'

const props = defineProps<{
  data: PerformanceTrend[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chartInst: echarts.ECharts | null = null

const GRADE_COLORS: Record<string, string> = {
  S: '#F56C6C', A: '#E6A23C', B: '#409EFF', C: '#909399', D: '#67C23A',
}

function renderChart() {
  if (!chartRef.value) return
  const data = props.data
  if (!data || data.length === 0) return

  if (!chartInst) {
    chartInst = echarts.init(chartRef.value)
    window.addEventListener('resize', () => chartInst?.resize())
  }

  const grades = ['S', 'A', 'B', 'C', 'D']
  const periods = data.map(d => d.period)
  const getCount = (d: any, grade: string) => d[grade.toLowerCase() + 'count'] || 0

  chartInst.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#DCDFE6',
      textStyle: { color: '#303133', fontSize: 13 },
      formatter: (params: any) => {
        const items = Array.isArray(params) ? params : [params]
        let html = `<b>${items[0].axisValue}</b><br/>`
        for (const item of items) {
          if (item.seriesName === '平均分') {
            html += `${item.marker} ${item.seriesName}：<b>${item.value}</b> 分<br/>`
          } else {
            html += `${item.marker} ${item.seriesName}：${item.value} 人<br/>`
          }
        }
        return html
      },
    },
    legend: {
      bottom: 0,
      data: ['平均分', ...grades],
      textStyle: { fontSize: 12 },
    },
    grid: { top: 20, right: 70, bottom: 40, left: 60 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: periods,
      axisLabel: { fontSize: 11 },
    },
    yAxis: [
      {
        type: 'value', name: '平均分', min: 50, max: 100,
        axisLabel: { formatter: '{value}分' },
        splitLine: { lineStyle: { type: 'dashed', color: '#E4E7ED' } },
      },
      {
        type: 'value', name: '人数',
        splitLine: { show: false },
      },
    ],
    series: [
      {
        name: '平均分', type: 'line', smooth: true, yAxisIndex: 0,
        data: data.map(d => d.avgScore),
        lineStyle: { width: 3, color: '#5470C6' },
        itemStyle: { color: '#5470C6' },
        symbol: 'circle', symbolSize: 8,
        markLine: {
          silent: true, symbol: 'none',
          lineStyle: { type: 'dashed', color: '#aaa' },
          data: [{ type: 'average', name: '均值' }],
          label: { formatter: '{c}分' },
        },
      },
      ...grades.map(grade => ({
        name: grade, type: 'line', smooth: true, yAxisIndex: 1,
        data: data.map(d => getCount(d, grade)),
        lineStyle: { color: GRADE_COLORS[grade], width: 1.5 },
        itemStyle: { color: GRADE_COLORS[grade] },
        symbol: 'emptyCircle', symbolSize: 5,
      })),
    ],
  }, { notMerge: true })
}

onMounted(() => {
  if (props.data.length > 0) renderChart()
})

watch(() => props.data, (data) => {
  if (data.length > 0) renderChart()
})

onUnmounted(() => {
  chartInst?.dispose()
  chartInst = null
})
</script>
