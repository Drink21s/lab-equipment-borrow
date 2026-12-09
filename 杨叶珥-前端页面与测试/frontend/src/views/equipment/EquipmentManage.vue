<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="设备名称或编号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="openDialog()">新增设备</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="code" label="设备编号" width="110" />
        <el-table-column prop="name" label="设备名称" min-width="140" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="model" label="型号" width="130" />
        <el-table-column prop="location" label="存放位置" width="120" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.status !== 3" size="small" type="warning" @click="handleScrap(row)">报废</el-button>
            <el-button v-if="row.status === 0" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑设备' : '新增设备'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="设备编号" prop="code">
          <el-input v-model="form.code" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="form.model" />
        </el-form-item>
        <el-form-item label="存放位置">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="在库" :value="0" />
            <el-option label="借出" :value="1" />
            <el-option label="维修" :value="2" />
            <el-option label="报废" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageEquipments, listCategories, createEquipment,
  updateEquipment, scrapEquipment, deleteEquipment
} from '../../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const categories = ref([])
const query = reactive({ page: 1, size: 10, keyword: '', categoryId: null })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, code: '', name: '', categoryId: null, model: '', location: '', status: 0, remark: '' })
const rules = {
  code: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const statusTagType = (s) => {
  switch (s) {
    case 0: return 'success'
    case 1: return 'warning'
    case 2: return 'danger'
    case 3: return 'info'
    default: return 'info'
  }
}

const load = async () => {
  loading.value = true
  try {
    const data = await pageEquipments(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  categories.value = await listCategories()
}

const openDialog = (row) => {
  Object.assign(form, {
    id: row?.id ?? null,
    code: row?.code ?? '',
    name: row?.name ?? '',
    categoryId: row?.categoryId ?? null,
    model: row?.model ?? '',
    location: row?.location ?? '',
    status: row?.status ?? 0,
    remark: row?.remark ?? ''
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value.validate()
  if (form.id) {
    await updateEquipment(form.id, form)
    ElMessage.success('修改成功')
  } else {
    await createEquipment(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

const handleScrap = async (row) => {
  await ElMessageBox.confirm(`确认将设备 ${row.code} 报废？`, '提示', { type: 'warning' })
  await scrapEquipment(row.id, '')
  ElMessage.success('已报废')
  load()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除设备 ${row.code}？`, '提示', { type: 'warning' })
  await deleteEquipment(row.id)
  ElMessage.success('已删除')
  load()
}

const handleSearch = () => {
  query.page = 1
  load()
}

const handleReset = () => {
  query.keyword = ''
  query.categoryId = null
  query.page = 1
  load()
}

onMounted(() => {
  loadCategories()
  load()
})
</script>
