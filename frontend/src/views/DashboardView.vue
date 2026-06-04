<template>
  <div class="dashboard">
    <PageHeader title="数据看板" />

    <!-- Loading state -->
    <div v-if="loading" v-loading="loading" style="min-height: 400px" />

    <!-- Dashboard content -->
    <template v-else>
      <!-- Stat Cards -->
      <div class="stat-cards">
        <div class="stat-card">
          <div class="stat-icon primary"><el-icon :size="24"><User /></el-icon></div>
          <div class="stat-content">
            <div class="stat-label">在职员工</div>
            <div class="stat-value">{{ summary?.activeEmployeeCount || 0 }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon success"><el-icon :size="24"><OfficeBuilding /></el-icon></div>
          <div class="stat-content">
            <div class="stat-label">部门总数</div>
            <div class="stat-value">{{ summary?.departmentCount || 0 }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon warning"><el-icon :size="24"><Money /></el-icon></div>
          <div class="stat-content">
            <div class="stat-label">平均月薪</div>
            <div class="stat-value">{{ formatSalary(summary?.avgSalary) }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon danger"><el-icon :size="24"><TrendCharts /></el-icon></div>
          <div class="stat-content">
            <div class="stat-label">平均绩效</div>
            <div class="stat-value">{{ summary?.avgPerformanceScore || 0 }}分</div>
          </div>
        </div>
      </div>

      <!-- Charts Grid -->
      <div class="dashboard-grid">
        <DeptEmpChart :tree="deptTree" />
        <AgePieChart :data="ageDistribution" :loading="chartLoading.age" />
        <CityPieChart :data="cityDistribution" :loading="chartLoading.city" />
        <PerformancePieChart :data="perfDistribution" :loading="chartLoading.perf" />
        <SalaryPieChart :data="salaryDistribution" :loading="chartLoading.salary" />
        <PerformanceBarChart :data="perfTrend" />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { User, OfficeBuilding, Money, TrendCharts } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import DeptEmpChart from '@/components/dashboard/DeptEmpChart.vue'
import AgePieChart from '@/components/dashboard/AgePieChart.vue'
import CityPieChart from '@/components/dashboard/CityPieChart.vue'
import PerformancePieChart from '@/components/dashboard/PerformancePieChart.vue'
import SalaryPieChart from '@/components/dashboard/SalaryPieChart.vue'
import PerformanceBarChart from '@/components/dashboard/PerformanceBarChart.vue'
import { getDepartmentTree } from '@/api/department'
import {
  getDashboardSummary,
  getAgeDistribution,
  getCityDistribution,
  getPerformanceDistribution,
  getSalaryDistribution,
  getPerformanceTrend,
} from '@/api/dashboard'
import { formatSalary } from '@/utils/format'
import type {
  DashboardSummary,
  DistributionItem,
  SalaryDistribution,
  PerformanceTrend,
} from '@/types/dashboard'
import type { DepartmentTreeVO } from '@/types/department'

const loading = ref(true)
const summary = ref<DashboardSummary | null>(null)
const deptTree = ref<DepartmentTreeVO[]>([])
const ageDistribution = ref<DistributionItem[]>([])
const cityDistribution = ref<DistributionItem[]>([])
const perfDistribution = ref<DistributionItem[]>([])
const salaryDistribution = ref<SalaryDistribution[]>([])
const perfTrend = ref<PerformanceTrend[]>([])

const chartLoading = reactive({
  dept: false, age: false, city: false, perf: false, salary: false, trend: false,
})

async function fetchAll() {
  loading.value = true
  try {
    const [summaryRes, deptTreeRes, ageRes, cityRes, perfRes, salaryRes, trendRes] =
      await Promise.all([
        getDashboardSummary(),
        getDepartmentTree(),
        getAgeDistribution(),
        getCityDistribution(),
        getPerformanceDistribution(),
        getSalaryDistribution(),
        getPerformanceTrend(),
      ])
    summary.value = summaryRes.data.data
    deptTree.value = deptTreeRes.data.data || []
    ageDistribution.value = ageRes.data.data || []
    cityDistribution.value = cityRes.data.data || []
    perfDistribution.value = perfRes.data.data || []
    salaryDistribution.value = salaryRes.data.data || []
    perfTrend.value = trendRes.data.data || []
  } catch (e) {
    console.error('Dashboard data fetch failed:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAll()
})
</script>
