import { nextTick, onUnmounted, ref, type Ref } from 'vue'
import * as echarts from 'echarts'

/**
 * ECharts composable with lazy initialization + nextTick retry.
 * Robust against timing issues where chartRef isn't populated yet.
 */
export function useChart(chartRef: Ref<HTMLElement | null>) {
  const chartInstance = ref<echarts.ECharts | null>(null)
  let resizeHandler: (() => void) | null = null

  const ensureInit = (): boolean => {
    if (chartInstance.value) return true
    if (!chartRef.value) return false

    chartInstance.value = echarts.init(chartRef.value)
    resizeHandler = () => chartInstance.value?.resize()
    window.addEventListener('resize', resizeHandler)
    return true
  }

  const setOptions = (opts: echarts.EChartsOption) => {
    if (ensureInit()) {
      chartInstance.value!.setOption(opts, { notMerge: true })
      return
    }
    // chartRef not ready yet — retry after DOM updates
    nextTick(() => {
      if (ensureInit()) {
        chartInstance.value!.setOption(opts, { notMerge: true })
      }
    })
  }

  onUnmounted(() => {
    if (resizeHandler) {
      window.removeEventListener('resize', resizeHandler)
    }
    chartInstance.value?.dispose()
    chartInstance.value = null
  })

  return { setOptions, chartInstance }
}
