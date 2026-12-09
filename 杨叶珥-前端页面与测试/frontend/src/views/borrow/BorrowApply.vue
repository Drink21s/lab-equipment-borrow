<template>
  <div class="page-container">
    <div class="table-card">
      <el-alert title="请勾选需要借用的设备，并填写借用事由与起止日期" type="info" :closable="false" style="margin-bottom: 16px" />
      <el-table ref="tableRef" :data="equipments" v-loading="loading" border stripe @selection-change="handleSelection">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="code" label="设备编号" width="110" />
        <el-table-column prop="name" label="设备名称" min-width="140" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="model" label="型号" width="130" />
        <el-table-column prop="location" label="存放位置" width="120" />
      </el-table>

      <el-form :model="form" label-width="90px" style="margin-top: 24px; max-width: 600px">
        <el-form-item label="借用事由" required>
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请填写借用事由" />
        </el-form-item>
        <el-form-item label="借用日期" required>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="归还日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">提交申请</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listAvailableEquipments, submitApply } from '../../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const equipments = ref([])
const loading = ref(false)
const selected = ref([])
const dateRange = ref([])
const form = reactive({ reason: '' })

const handleSelection = (rows) => {
  selected.value = rows
}

const load = async () => {
  loading.value = true
  try {
    equipments.value = await listAvailableEquipments()
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (selected.value.length === 0) {
    ElMessage.warning('请至少选择一台设备')
    return
  }
  if (!form.reason) {
    ElMessage.warning('请填写借用事由')
    return
  }
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择借用日期')
    return
  }
  const data = {
    equipmentIds: selected.value.map(e => e.id),
    reason: form.reason,
    startDate: dateRange.value[0],
    endDate: dateRange.value[1]
  }
  const result = await submitApply(data)
  ElMessage.success(`申请提交成功，申请单号：${result.applyNo}`)
  router.push('/borrow/my')
}

onMounted(load)
</script>
