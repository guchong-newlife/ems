<template>
  <div class="chart-card">
    <div class="chart-title">
      {{ chartTitle }}
      <el-button v-if="currentLevel > 1" link type="primary" size="small" @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回上级
      </el-button>
    </div>
    <div class="chart-container" ref="chartRef" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed, onMounted, onUnmounted } from 'vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { DepartmentTreeVO } from '@/types/department'

const props = defineProps<{
  tree: DepartmentTreeVO[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chartInst: echarts.ECharts | null = null
const currentLevel = ref(1)
const drillStack = ref<DepartmentTreeVO[][]>([[]])

const chartTitle = computed(() => {
  if (currentLevel.value === 2) return '二级部门人数分布'
  if (currentLevel.value === 3) return '三级部门人数分布'
  return '部门人数分布（点击下钻）'
})

function goBack() {
  if (drillStack.value.length > 1) {
    drillStack.value.pop()
    currentLevel.value--
    renderChart()
  }
}

function renderChart() {
  if (!chartRef.value) return

  if (!chartInst) {
    chartInst = echarts.init(chartRef.value)
    window.addEventListener('resize', () => chartInst?.resize())
  }

  const nodes = drillStack.value[drillStack.value.length - 1] || []
  if (nodes.length === 0) return

  const names = nodes.map(d => d.name)
  const values = nodes.map(d => d.employeeCount)
  const hasChildren = nodes.map(d => (d.children?.length || 0) > 0)

  const colors = currentLevel.value === 1
    ? ['#5470C6', '#79bbff']
    : currentLevel.value === 2
      ? ['#91CC75', '#b3e19d']
      : ['#FAC858', '#fde28b']

  chartInst.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#DCDFE6',
      textStyle: { color: '#303133', fontSize: 13 },
      formatter: (params: any) => {
        const p = Array.isArray(params) ? params[0] : params
        let tip = `<b>${p.name}</b><br/>员工数：<b style="color:#409EFF;font-size:16px">${p.value}</b> 人`
        if (hasChildren[p.dataIndex]) {
          tip += '<br/><span style="color:#909399;font-size:12px">🖱 点击查看下级部门</span>'
        }
        return tip
      },
    },
    grid: { top: 20, right: 30, bottom: 70, left: 60 },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { rotate: 30, fontSize: 11 },
    },
    yAxis: { type: 'value', name: '员工数' },
    series: [{
      type: 'bar',
      data: values.map(v => ({
        value: v,
        itemStyle: {
          color: {
            type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: colors[0] },
              { offset: 1, color: colors[1] },
            ],
          },
          borderRadius: [4, 4, 0, 0],
        },
      })),
      barWidth: '50%',
    }],
  }, { notMerge: true })

  // Click handler for drill-down
  chartInst.off('click')
  chartInst.on('click', (params: any) => {
    const node = nodes[params.dataIndex]
    if (node?.children?.length) {
      drillStack.value.push(node.children)
      currentLevel.value++
      renderChart()
    }
  })
}

onMounted(() => {
  if (props.tree.length > 0) {
    drillStack.value = [props.tree]
    renderChart()
  }
})

watch(() => props.tree, (tree) => {
  if (tree.length > 0) {
    drillStack.value = [tree]
    currentLevel.value = 1
    renderChart()
  }
})

onUnmounted(() => {
  chartInst?.dispose()
  chartInst = null
})
</script>
