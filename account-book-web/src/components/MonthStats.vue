<template>
  <section class="month-stats">
    <el-row :gutter="16" align="middle">
      <el-col :span="6">
        <el-date-picker
          v-model="monthValue"
          type="month"
          placeholder="选择月份"
          value-format="YYYY-MM"
          @change="loadStats"
        />
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="收入合计" :value="formatAmount(stats.incomeTotal)" prefix="¥" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="支出合计" :value="formatAmount(stats.expenseTotal)" prefix="¥" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="balance-card">
            <div class="balance-label">结余</div>
            <div :class="balanceClass">¥ {{ formatAmount(stats.balance) }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { getMonthlyStats } from '@/api/stats'

const props = defineProps({
  refreshKey: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['month-change'])

const now = new Date()
const monthValue = ref(
  `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
)

const stats = ref({
  incomeTotal: 0,
  expenseTotal: 0,
  balance: 0
})

const balanceClass = computed(() => {
  const balance = Number(stats.value.balance)
  if (balance >= 0) return 'stat-positive balance-value'
  return 'stat-negative balance-value'
})

function formatAmount(val) {
  const num = Number(val ?? 0)
  return num.toFixed(2)
}

function parseYearMonth() {
  const [year, month] = (monthValue.value || '').split('-')
  return { year: Number(year), month: Number(month) }
}

async function loadStats() {
  const { year, month } = parseYearMonth()
  if (!year || !month) return
  stats.value = await getMonthlyStats({ year, month })
  emit('month-change', { year, month, monthValue: monthValue.value })
}

watch(
  () => props.refreshKey,
  () => loadStats()
)

onMounted(loadStats)

defineExpose({ loadStats })
</script>

<style scoped>
.month-stats {
  margin-bottom: 16px;
}

.balance-card {
  padding: 8px 0;
}

.balance-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.balance-value {
  font-size: 24px;
}
</style>
