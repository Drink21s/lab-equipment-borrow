<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true">
        <el-form-item label="年份">
          <el-input-number v-model="year" :min="2020" :max="2030" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">统计</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div ref="chartRef" style="width: 100%; height: 420px"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { usageStats, listCategories } from '../api'

const chartRef = ref()
const categories = ref([])
const year = ref(2026)
const categoryId = ref(null)
let chart = null

const load = async () => {
  const data = await usageStats({ categoryId: categoryId.value || undefined, year: year.value })
  renderChart(data)
}

const renderChart = (data) => {
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  const names = data.map(d => d.categoryName)
  const counts = data.map(d => d.count)
  chart.setOption({
    title: { text: '设备使用率统计（按分类借用次数）', left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value', name: '借用次数' },
    series: [
      {
        name: '借用次数',
        type: 'bar',
        data: counts,
        itemStyle: { color: '#409eff' },
        barWidth: '45%'
      }
    ]
  })
}

const handleResize = () => chart && chart.resize()

onMounted(async () => {
  categories.value = await listCategories()
  await load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart && chart.dispose()
})
</script>
