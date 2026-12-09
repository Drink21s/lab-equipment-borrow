<template>
  <div class="page-container">
    <div class="search-bar" v-if="isAdmin">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="success" @click="openDialog">发布公告</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300">
          <template #default="{ row }">
            <div style="white-space: pre-line">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="发布人" width="120" />
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column v-if="isAdmin" label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" title="发布公告" width="480px">
      <el-form :model="form" label-width="60px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageNotices, createNotice, deleteNotice } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const isAdmin = ['ADMIN', 'SUPER_ADMIN'].includes(userStore.role)
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const form = reactive({ title: '', content: '' })

const load = async () => {
  loading.value = true
  try {
    const data = await pageNotices(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  await createNotice(form)
  ElMessage.success('发布成功')
  dialogVisible.value = false
  load()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除公告「${row.title}」？`, '提示', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
