<template>
  <el-dialog
    :model-value="visible"
    :title="mode === 'add' ? '新增员工' : '编辑员工'"
    width="700px"
    @update:model-value="$emit('update:visible', $event)"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" v-loading="formLoading">
      <el-tabs v-model="activeTab">
        <!-- Basic Info Tab -->
        <el-tab-pane label="基本信息" name="basic">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="姓名" prop="name">
                <el-input v-model="form.name" placeholder="请输入姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="职级" prop="jobLevel">
                <el-select v-model="form.jobLevel" placeholder="请选择职级" style="width: 100%">
                  <el-option v-for="j in JOB_LEVELS" :key="j.value" :label="j.label" :value="j.value" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="部门" prop="departmentId">
                <el-tree-select
                  v-model="form.departmentId"
                  :data="deptTree"
                  :props="{ label: 'name', value: 'id', children: 'children' }"
                  placeholder="请选择部门"
                  check-strictly
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="入职城市" prop="city">
                <el-select v-model="form.city" placeholder="请选择城市" style="width: 100%">
                  <el-option v-for="c in CITIES" :key="c" :label="c" :value="c" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col v-if="mode === 'edit'" :span="12">
              <el-form-item label="状态">
                <el-select v-model="form.status" style="width: 100%">
                  <el-option :value="1" label="在职" />
                  <el-option :value="2" label="离职" />
                  <el-option :value="3" label="停职" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>

        <!-- Detail Info Tab -->
        <el-tab-pane label="详细信息" name="detail">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="年龄" prop="age">
                <el-input-number v-model="form.age" :min="18" :max="70" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="性别">
                <el-select v-model="form.gender" style="width: 100%">
                  <el-option v-for="g in GENDERS" :key="g" :label="g" :value="g" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="婚姻状况">
                <el-select v-model="form.maritalStatus" style="width: 100%">
                  <el-option v-for="m in MARITAL_STATUS" :key="m" :label="m" :value="m" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="学历">
                <el-select v-model="form.education" style="width: 100%">
                  <el-option v-for="e in EDUCATION" :key="e" :label="e" :value="e" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="毕业院校">
                <el-input v-model="form.school" placeholder="请输入毕业院校" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="专业">
                <el-input v-model="form.major" placeholder="请输入专业" />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="家庭住址">
                <el-input v-model="form.homeAddress" placeholder="请输入家庭住址" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="紧急联系人">
                <el-input v-model="form.emergencyName" placeholder="姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="关系">
                <el-input v-model="form.emergencyRelation" placeholder="关系" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="联系电话">
                <el-input v-model="form.emergencyPhone" placeholder="电话" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="入职日期">
                <el-date-picker v-model="form.entryDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="薪资" prop="salary">
                <el-input-number v-model="form.salary" :min="0" :step="1000" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ mode === 'add' ? '创建' : '保存' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { createEmployee, updateEmployee, getEmployeeDetail } from '@/api/employee'
import { getDepartmentTree } from '@/api/department'
import { CITIES, JOB_LEVELS, GENDERS, MARITAL_STATUS, EDUCATION } from '@/utils/dict'
import type { EmployeeDetailVO, EmployeeCreateForm } from '@/types/employee'
import type { DepartmentTreeVO } from '@/types/department'

const props = defineProps<{
  visible: boolean
  mode: 'add' | 'edit'
  employeeId: number | null
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const activeTab = ref('basic')
const formLoading = ref(false)
const submitting = ref(false)
const deptTree = ref<DepartmentTreeVO[]>([])

const defaultForm = (): EmployeeCreateForm => ({
  name: '', phone: '', email: '', jobLevel: '', departmentId: null,
  city: '', age: null, gender: '男', maritalStatus: '未婚', education: '本科',
  school: '', major: '', graduationDate: '', homeAddress: '',
  emergencyName: '', emergencyRelation: '', emergencyPhone: '',
  entryDate: new Date().toISOString().slice(0, 10), salary: null,
})

const form = reactive<EmployeeCreateForm & { status?: number }>(defaultForm())

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  jobLevel: [{ required: true, message: '请选择职级', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  salary: [{ required: true, message: '请输入薪资', trigger: 'blur' }],
}

// Load data when dialog opens
watch(() => props.visible, async (v) => {
  if (!v) return
  // Fetch department tree
  try {
    const res = await getDepartmentTree()
    deptTree.value = res.data.data || []
  } catch (e) { /* ignore */ }

  // Edit mode: load existing data
  if (props.mode === 'edit' && props.employeeId) {
    formLoading.value = true
    try {
      const res = await getEmployeeDetail(props.employeeId)
      const emp: EmployeeDetailVO = res.data.data
      Object.assign(form, {
        name: emp.name, phone: emp.phone || '', email: emp.email || '',
        jobLevel: emp.jobLevel, departmentId: emp.departmentId, city: emp.city,
        age: emp.age, gender: emp.gender || '男',
        maritalStatus: emp.maritalStatus || '未婚',
        education: emp.education || '本科',
        school: emp.school || '', major: emp.major || '',
        homeAddress: emp.homeAddress || '',
        emergencyName: emp.emergencyContact?.name || '',
        emergencyRelation: emp.emergencyContact?.relation || '',
        emergencyPhone: emp.emergencyContact?.phone || '',
        entryDate: emp.entryDate || '', salary: emp.salary,
        status: emp.status,
      })
    } catch (e) {
      ElMessage.error('加载员工信息失败')
    } finally {
      formLoading.value = false
    }
  } else {
    // Reset form for add mode
    Object.assign(form, defaultForm())
    form.status = undefined
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    if (props.mode === 'add') {
      await createEmployee({ ...form } as EmployeeCreateForm)
      ElMessage.success('员工创建成功')
    } else if (props.employeeId) {
      const updateData: any = { ...form }
      await updateEmployee(props.employeeId, updateData)
      ElMessage.success('员工信息更新成功')
    }
    emit('success')
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function handleClose() {
  emit('update:visible', false)
  activeTab.value = 'basic'
  formRef.value?.resetFields()
}
</script>
