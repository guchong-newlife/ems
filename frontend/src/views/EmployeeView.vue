<template>
  <div class="employee-page">
    <PageHeader title="员工管理" />

    <!-- Filter Bar -->
    <div class="filter-bar">
      <el-form :inline="true" :model="filters" size="default">
        <el-form-item label="姓名">
          <el-input v-model="filters.name" placeholder="输入姓名搜索" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="filters.departmentId"
            :data="deptTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="选择部门"
            clearable
            check-strictly
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="filters.city" placeholder="选择城市" clearable style="width: 140px">
            <el-option v-for="c in CITIES" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="职级">
          <el-select v-model="filters.jobLevel" placeholder="选择职级" clearable style="width: 160px">
            <el-option v-for="j in JOB_LEVELS" :key="j.value" :label="j.label" :value="j.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态" clearable style="width: 120px">
            <el-option v-for="s in EMPLOYEE_STATUS" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- Action Bar -->
    <div class="action-bar">
      <el-button type="primary" :icon="Plus" @click="openAddDialog">新增员工</el-button>
      <span class="total-info">共 {{ total }} 条记录</span>
    </div>

    <!-- Table -->
    <div class="table-card">
      <el-table :data="employees" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="employeeNo" label="工号" width="130" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="departmentName" label="部门" min-width="160" show-overflow-tooltip />
        <el-table-column prop="city" label="城市" width="90" />
        <el-table-column prop="jobLevel" label="职级" width="80" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row.id)">查看</el-button>
            <el-button link type="primary" size="small" @click="openEditDialog(row.id)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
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

    <!-- Add/Edit Dialog -->
    <EmployeeForm
      v-model:visible="dialogVisible"
      :mode="dialogMode"
      :employee-id="editingId"
      @success="handleFormSuccess"
    />

    <!-- Detail Drawer -->
    <EmployeeDetail
      v-model:visible="drawerVisible"
      :employee-id="detailId"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/common/PageHeader.vue'
import EmployeeForm from '@/components/employee/EmployeeForm.vue'
import EmployeeDetail from '@/components/employee/EmployeeDetail.vue'
import { getEmployeeList, deleteEmployee } from '@/api/employee'
import { getDepartmentTree } from '@/api/department'
import { useConfirm } from '@/composables/useConfirm'
import { CITIES, JOB_LEVELS, EMPLOYEE_STATUS, getStatusType } from '@/utils/dict'
import type { EmployeeVO, EmployeeQuery } from '@/types/employee'
import type { DepartmentTreeVO } from '@/types/department'

const { confirmDelete } = useConfirm()

// Filters
const filters = reactive<EmployeeQuery>({
  page: 1,
  size: 20,
  name: '',
  departmentId: undefined,
  city: '',
  jobLevel: '',
  status: undefined,
})

// Data
const employees = ref<EmployeeVO[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const deptTree = ref<DepartmentTreeVO[]>([])

// Dialog/Drawer state
const dialogVisible = ref(false)
const dialogMode = ref<'add' | 'edit'>('add')
const editingId = ref<number | null>(null)
const drawerVisible = ref(false)
const detailId = ref<number | null>(null)

async function fetchEmployees() {
  loading.value = true
  try {
    const res = await getEmployeeList({ ...filters, page: page.value, size: size.value })
    const data = res.data.data
    employees.value = data.records
    total.value = data.total
  } catch (e) {
    console.error('Failed to fetch employees:', e)
  } finally {
    loading.value = false
  }
}

async function fetchDeptTree() {
  try {
    const res = await getDepartmentTree()
    deptTree.value = res.data.data || []
  } catch (e) {
    console.error('Failed to fetch departments:', e)
  }
}

function handleSearch() {
  page.value = 1
  fetchEmployees()
}

function handleReset() {
  filters.name = ''
  filters.departmentId = undefined
  filters.city = ''
  filters.jobLevel = ''
  filters.status = undefined
  page.value = 1
  fetchEmployees()
}

function handlePageChange(p: number) {
  page.value = p
  fetchEmployees()
}

function handleSizeChange(s: number) {
  size.value = s
  page.value = 1
  fetchEmployees()
}

// CRUD actions
function openAddDialog() {
  dialogMode.value = 'add'
  editingId.value = null
  dialogVisible.value = true
}

function openEditDialog(id: number) {
  dialogMode.value = 'edit'
  editingId.value = id
  dialogVisible.value = true
}

function openDetail(id: number) {
  detailId.value = id
  drawerVisible.value = true
}

async function handleDelete(row: EmployeeVO) {
  try {
    await confirmDelete(row.name)
    await deleteEmployee(row.id)
    ElMessage.success('删除成功')
    fetchEmployees()
  } catch (e) {
    // User cancelled or error
    if (e !== 'cancel') {
      console.error('Delete failed:', e)
    }
  }
}

function handleFormSuccess() {
  dialogVisible.value = false
  fetchEmployees()
}

onMounted(() => {
  fetchDeptTree()
  fetchEmployees()
})
</script>

<style scoped lang="scss">
.total-info {
  font-size: 13px;
  color: #909399;
}
</style>
