<template>
  <div>
    <header class="page-header">
      <h2>系统概览</h2>
    </header>
    <el-row v-loading="loading" :gutter="16">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover">
          <el-statistic title="用户总数" :value="overview.totalUsers ?? 0" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover">
          <el-statistic title="今日新增用户" :value="overview.todayNewUsers ?? 0" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover">
          <el-statistic title="本月新增用户" :value="overview.monthNewUsers ?? 0" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover">
          <el-statistic title="全平台账单数" :value="overview.totalBills ?? 0" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getAdminOverview } from '@/api/admin'

const loading = ref(false)
const overview = reactive({
  totalUsers: 0,
  todayNewUsers: 0,
  monthNewUsers: 0,
  totalBills: 0
})

async function loadOverview() {
  loading.value = true
  try {
    const data = await getAdminOverview()
    Object.assign(overview, data)
  } finally {
    loading.value = false
  }
}

onMounted(loadOverview)
</script>

<style scoped>
.el-col {
  margin-bottom: 16px;
}
</style>
