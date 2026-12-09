<template>
  <div class="page-container">
    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="applyNo" label="申请单号" width="180" />
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column prop="reason" label="借用事由" min-width="160" />
        <el-table-column label="借用日期" width="200">
          <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
        </el-table-column>
        <el-table-column label="设备" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="eq in row.equipments" :key="eq.id" size="small" style="margin-right: 4px">{{ eq.code }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleAudit(row, 1)">通过</el-button>
            <el-button size="small" type="danger" @click="handleAudit(row, 2)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="rejectVisible" title="驳回申请" width="420px">
      <el-form label-width="80px">
        <el-form-item label="驳回理由">
          <el-input v-model="rejectRemark" type="textarea" :rows="3" placeholder="请填写驳回理由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pendingApplies, auditApply } from '../../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10 })

const rejectVisible = ref(false)
const rejectRemark = ref('')
const currentRow = ref(null)

const load = async () => {
  loading.value = true
  try {
    const data = await pendingApplies(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, result) => {
  if (result === 1) {
    await ElMessageBox.confirm(`确认通过申请 ${row.applyNo}？`, '提示', { type: 'success' })
    await auditApply(row.id, { result: 1, remark: '同意' })
    ElMessage.success('已通过')
    load()
  } else {
    currentRow.value = row
    rejectRemark.value = ''
    rejectVisible.value = true
  }
}

const confirmReject = async () => {
  if (!rejectRemark.value) {
    ElMessage.warning('请填写驳回理由')
    return
  }
  await auditApply(currentRow.value.id, { result: 2, remark: rejectRemark.value })
  ElMessage.success('已驳回')
  rejectVisible.value = false
  load()
}

onMounted(load)
</script>
