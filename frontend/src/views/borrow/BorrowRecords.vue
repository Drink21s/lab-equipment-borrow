<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="申请单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
            <el-option label="借用中" :value="3" />
            <el-option label="已归还" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="逾期">
          <el-select v-model="query.overdue" placeholder="全部" clearable style="width: 120px">
            <el-option label="已逾期" :value="true" />
            <el-option label="未逾期" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="applyNo" label="申请单号" width="180" />
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column prop="reason" label="借用事由" min-width="150" />
        <el-table-column label="借用日期" width="200">
          <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="逾期" width="80">
          <template #default="{ row }">
            <span v-if="row.overdue" class="overdue-text">逾期 {{ row.overdueDays }} 天</span>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-if="isAdmin && row.status === 1" size="small" type="primary" @click="handleLend(row)">领用登记</el-button>
            <el-button v-if="isAdmin && row.status === 3" size="small" type="success" @click="handleReturn(row)">归还登记</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { borrowRecords, lendApply, returnApply } from '../../api'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: null, overdue: null })

const isAdmin = ['ADMIN', 'SUPER_ADMIN'].includes(userStore.role)

const statusTagType = (s) => {
  switch (s) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'danger'
    case 3: return 'primary'
    case 4: return 'info'
    default: return 'info'
  }
}

const load = async () => {
  loading.value = true
  try {
    const data = await borrowRecords(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleLend = async (row) => {
  await ElMessageBox.confirm(`确认登记领用 ${row.applyNo}？`, '提示', { type: 'info' })
  await lendApply(row.id)
  ElMessage.success('已登记领用')
  load()
}

const handleReturn = async (row) => {
  await ElMessageBox.confirm(`确认登记归还 ${row.applyNo}？`, '提示', { type: 'info' })
  const equipmentIds = row.equipments.map(e => e.id)
  await returnApply(row.id, equipmentIds)
  ElMessage.success('已登记归还')
  load()
}

const handleSearch = () => { query.page = 1; load() }
const handleReset = () => { query.keyword = ''; query.status = null; query.overdue = null; query.page = 1; load() }

onMounted(load)
</script>
