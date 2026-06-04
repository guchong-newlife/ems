<template>
  <el-drawer
    :model-value="visible"
    title="员工详情"
    direction="rtl"
    size="600px"
    @update:model-value="$emit('update:visible', $event)"
  >
    <div v-loading="loading">
      <template v-if="detail">
        <!-- Basic Info -->
        <el-descriptions title="基本信息" :column="2" border size="small">
          <el-descriptions-item label="工号">{{ detail.employeeNo }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detail.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="职级">
            <el-tag size="small">{{ detail.jobLevel }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="部门">{{ detail.departmentName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="城市">{{ detail.city }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detail.status)" size="small">{{ detail.statusLabel }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <!-- Detail Info -->
        <el-descriptions title="详细信息" :column="2" border size="small">
          <el-descriptions-item label="年龄">{{ detail.age || '-' }}岁</el-descriptions-item>
          <el-descriptions-item label="性别">{{ detail.gender || '-' }}</el-descriptions-item>
          <el-descriptions-item label="婚姻状况">{{ detail.maritalStatus || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ detail.education || '-' }}</el-descriptions-item>
          <el-descriptions-item label="毕业院校">{{ detail.school || '-' }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ detail.major || '-' }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ detail.homeAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系人">{{ detail.emergencyContact?.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人关系">{{ detail.emergencyContact?.relation || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人电话">{{ detail.emergencyContact?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="入职日期">{{ detail.entryDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="当前薪资">{{ formatSalary(detail.salary) }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <!-- Job Level History -->
        <h4 style="margin-bottom: 16px;">职级晋升历史</h4>
        <el-timeline v-if="detail.jobLevelHistory?.length">
          <el-timeline-item
            v-for="(item, idx) in detail.jobLevelHistory"
            :key="idx"
            :timestamp="item.effectiveDate"
            placement="top"
          >
            <el-tag type="primary" size="small">{{ item.level }}</el-tag>
            <span style="margin-left: 8px; font-size: 13px;">{{ item.reason }}</span>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无晋升记录" :image-size="60" />

        <el-divider />

        <!-- Recent Performance -->
        <h4 style="margin-bottom: 16px;">最近绩效考核</h4>
        <div v-if="detail.recentPerformance" style="font-size: 13px;">
          <el-tag :type="getGradeType(detail.recentPerformance.grade)">
            {{ detail.recentPerformance.grade }}
          </el-tag>
          <span style="margin-left: 8px;">{{ detail.recentPerformance.period }}</span>
          <span style="margin-left: 8px;">得分: {{ detail.recentPerformance.score }}</span>
          <div style="margin-top: 4px; color: #909399;">{{ detail.recentPerformance.comment }}</div>
        </div>
        <el-empty v-else description="暂无绩效记录" :image-size="60" />

        <div style="margin-top: 16px;">
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="创建时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDateTime(detail.updateTime) }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </template>

      <el-empty v-else description="员工信息不存在" />
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { getEmployeeDetail } from '@/api/employee'
import { formatSalary, formatDateTime } from '@/utils/format'
import { getStatusType } from '@/utils/dict'
import type { EmployeeDetailVO } from '@/types/employee'

const props = defineProps<{
  visible: boolean
  employeeId: number | null
}>()

defineEmits<{ 'update:visible': [value: boolean] }>()

const detail = ref<EmployeeDetailVO | null>(null)
const loading = ref(false)

watch(
  () => [props.visible, props.employeeId],
  async ([v, id]) => {
    if (!v || !id) { detail.value = null; return }
    loading.value = true
    try {
      const res = await getEmployeeDetail(id as number)
      detail.value = res.data.data
    } catch (e) {
      detail.value = null
    } finally {
      loading.value = false
    }
  }
)

function getGradeType(grade: string): string {
  const map: Record<string, string> = { S: 'danger', A: 'warning', B: 'success', C: 'info', D: '' }
  return map[grade] || 'info'
}
</script>
