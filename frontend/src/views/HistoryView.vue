<template>
  <div class="history-page">
    <PageHeader title="操作历史" />

    <!-- Filter Bar -->
    <div class="filter-bar">
      <el-form :inline="true" :model="filters" size="default">
        <el-form-item label="操作类型">
          <el-select v-model="filters.operationType" placeholder="全部操作" clearable style="width: 140px">
            <el-option v-for="o in OPERATION_TYPES" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标类型">
          <el-select v-model="filters.targetType" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="员工" value="EMPLOYEE" />
            <el-option label="部门" value="DEPARTMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标名称">
          <el-input v-model="filters.targetName" placeholder="员工/部门名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table :data="logs" v-loading="loading" stripe border style="width: 100%">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-content">
              <div v-if="row.oldData">
                <h4>变更前数据</h4>
                <pre>{{ formatJson(row.oldData) }}</pre>
              </div>
              <div v-if="row.newData">
                <h4>变更后数据</h4>
                <pre>{{ formatJson(row.newData) }}</pre>
              </div>
              <div v-if="!row.oldData && !row.newData" style="color: #909399;">无变更数据快照</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column prop="operationTypeLabel" label="操作类型" width="90">
          <template #default="{ row }">
            <el-tag :type="getOpType(row.operationType)" size="small">{{ row.operationTypeLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetType" label="目标类型" width="90">
          <template #default="{ row }">
            <el-tag :type="row.targetType === 'EMPLOYEE' ? 'primary' : 'success'" size="small">
              {{ row.targetType === 'EMPLOYEE' ? '员工' : '部门' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetName" label="目标名称" min-width="120" />
        <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="ipAddress" label="操作IP" width="140" />
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { getOperationLogs } from '@/api/history'
import { formatDateTime } from '@/utils/format'
import { OPERATION_TYPES } from '@/utils/dict'
import type { OperationLogVO } from '@/types/history'

// Filters
const filters = reactive({
  operationType: '',
  targetType: '',
  targetName: '',
})
const dateRange = ref<string[]>([])

// Data
const logs = ref<OperationLogVO[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

function getOpType(type: string): string {
  const map: Record<string, string> = { CREATE: 'success', UPDATE: 'warning', DELETE: 'danger' }
  return map[type] || 'info'
}

function formatJson(jsonStr: string): string {
  try {
    return JSON.stringify(JSON.parse(jsonStr), null, 2)
  } catch {
    return jsonStr || '-'
  }
}

async function fetchLogs() {
  loading.value = true
  try {
    const params: any = {
      ...filters,
      page: page.value,
      size: size.value,
    }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getOperationLogs(params)
    const data = res.data.data
    logs.value = data.records
    total.value = data.total
  } catch (e) {
    console.error('Failed to fetch logs:', e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchLogs()
}

function handleReset() {
  filters.operationType = ''
  filters.targetType = ''
  filters.targetName = ''
  dateRange.value = []
  page.value = 1
  fetchLogs()
}

function handlePageChange(p: number) {
  page.value = p
  fetchLogs()
}

function handleSizeChange(s: number) {
  size.value = s
  page.value = 1
  fetchLogs()
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped lang="scss">
.expand-content {
  padding: 8px 16px;
  background: #fafafa;

  h4 {
    margin: 8px 0 4px;
    font-size: 13px;
    color: #606266;
  }

  pre {
    margin: 0;
    padding: 8px;
    background: #f0f0f0;
    border-radius: 4px;
    font-size: 12px;
    max-height: 200px;
    overflow-y: auto;
    white-space: pre-wrap;
    word-break: break-all;
  }
}
</style>
