<template>
  <div class="stats-page" v-loading="loading">
    <header class="page-header">
      <h2>财务分析</h2>
    </header>

    <MonthStats @month-change="onMonthChange" />

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>分类占比</span>
              <el-radio-group v-model="categoryType" size="small" @change="loadCategoryChart">
                <el-radio-button label="expense">支出</el-radio-button>
                <el-radio-button label="income">收入</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div v-if="categoryEmpty" class="chart-empty">
            <el-empty :description="categoryEmptyText" />
          </div>
          <VChart v-else class="chart" :option="categoryOption" autoresize />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>近 6 个月收支趋势</span>
          </template>
          <div v-if="trendEmpty" class="chart-empty">
            <el-empty description="暂无趋势数据" />
          </div>
          <VChart v-else class="chart" :option="trendOption" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>当月收支对比</span>
          </template>
          <div v-if="compareEmpty" class="chart-empty">
            <el-empty description="本月暂无收支记录" />
          </div>
          <VChart v-else class="chart" :option="compareOption" autoresize />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>月内每日支出</span>
          </template>
          <div v-if="dailyEmpty" class="chart-empty">
            <el-empty description="本月暂无支出记录" />
          </div>
          <VChart v-else class="chart" :option="dailyOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, ref, shallowRef } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, LineChart, BarChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import MonthStats from '@/components/MonthStats.vue'
import {
  getMonthlyStats,
  getStatsByCategory,
  getStatsTrend,
  getStatsDaily
} from '@/api/stats'

use([
  CanvasRenderer,
  PieChart,
  LineChart,
  BarChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

const loading = ref(false)
const selectedYear = ref(new Date().getFullYear())
const selectedMonth = ref(new Date().getMonth() + 1)
const categoryType = ref('expense')

const categoryOption = shallowRef({})
const trendOption = shallowRef({})
const compareOption = shallowRef({})
const dailyOption = shallowRef({})

const categoryEmpty = ref(true)
const trendEmpty = ref(true)
const compareEmpty = ref(true)
const dailyEmpty = ref(true)

const categoryEmptyText = computed(() =>
  categoryType.value === 'expense' ? '本月暂无支出记录' : '本月暂无收入记录'
)

const PIE_COLORS = [
  '#5470c6',
  '#91cc75',
  '#fac858',
  '#ee6666',
  '#73c0de',
  '#3ba272',
  '#fc8452',
  '#9a60b4'
]

function formatMoney(val) {
  return Number(val ?? 0).toFixed(2)
}

function moneyTooltip(value) {
  return `¥ ${formatMoney(value)}`
}

function onMonthChange({ year, month }) {
  selectedYear.value = year
  selectedMonth.value = month
  loadAllCharts()
}

async function loadCategoryChart() {
  const list = await getStatsByCategory({
    year: selectedYear.value,
    month: selectedMonth.value,
    type: categoryType.value
  })
  categoryEmpty.value = !list?.length
  if (categoryEmpty.value) return

  categoryOption.value = {
    color: PIE_COLORS,
    tooltip: {
      trigger: 'item',
      formatter: (p) => `${p.name}<br/>${moneyTooltip(p.value)} (${p.percent}%)`
    },
    legend: {
      type: 'scroll',
      bottom: 0
    },
    series: [
      {
        name: categoryType.value === 'expense' ? '支出' : '收入',
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        data: list.map((item) => ({
          name: item.categoryName,
          value: Number(item.amount)
        })),
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          }
        }
      }
    ]
  }
}

async function loadTrendChart() {
  const list = await getStatsTrend({
    year: selectedYear.value,
    month: selectedMonth.value,
    months: 6
  })
  const hasData = list?.some(
    (item) => Number(item.incomeTotal) > 0 || Number(item.expenseTotal) > 0
  )
  trendEmpty.value = !hasData
  if (trendEmpty.value) return

  const labels = list.map((item) => `${item.year}-${String(item.month).padStart(2, '0')}`)
  trendOption.value = {
    tooltip: {
      trigger: 'axis',
      valueFormatter: (v) => moneyTooltip(v)
    },
    legend: {
      data: ['收入', '支出', '结余'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: labels
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '收入',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#67c23a' },
        data: list.map((item) => Number(item.incomeTotal))
      },
      {
        name: '支出',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#f56c6c' },
        data: list.map((item) => Number(item.expenseTotal))
      },
      {
        name: '结余',
        type: 'line',
        smooth: true,
        itemStyle: { color: '#409eff' },
        data: list.map((item) => Number(item.balance))
      }
    ]
  }
}

async function loadCompareChart() {
  const stats = await getMonthlyStats({
    year: selectedYear.value,
    month: selectedMonth.value
  })
  const income = Number(stats.incomeTotal)
  const expense = Number(stats.expenseTotal)
  compareEmpty.value = income === 0 && expense === 0
  if (compareEmpty.value) return

  compareOption.value = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      valueFormatter: (v) => moneyTooltip(v)
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['收入', '支出']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        type: 'bar',
        barWidth: '40%',
        data: [
          { value: income, itemStyle: { color: '#67c23a' } },
          { value: expense, itemStyle: { color: '#f56c6c' } }
        ]
      }
    ]
  }
}

function buildDailySeries(list, year, month) {
  const daysInMonth = new Date(year, month, 0).getDate()
  const amountMap = new Map()
  for (const item of list || []) {
    const dateStr = typeof item.date === 'string' ? item.date : ''
    const parts = dateStr.split('-')
    if (parts.length === 3) {
      amountMap.set(String(Number(parts[2])), Number(item.amount))
    }
  }
  const labels = []
  const values = []
  for (let d = 1; d <= daysInMonth; d++) {
    labels.push(`${d}日`)
    values.push(amountMap.get(String(d)) ?? 0)
  }
  return { labels, values, hasData: values.some((v) => v > 0) }
}

async function loadDailyChart() {
  const list = await getStatsDaily({
    year: selectedYear.value,
    month: selectedMonth.value,
    type: 'expense'
  })
  const { labels, values, hasData } = buildDailySeries(
    list,
    selectedYear.value,
    selectedMonth.value
  )
  dailyEmpty.value = !hasData
  if (dailyEmpty.value) return

  dailyOption.value = {
    tooltip: {
      trigger: 'axis',
      valueFormatter: (v) => moneyTooltip(v)
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: labels
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '支出',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.15 },
        itemStyle: { color: '#f56c6c' },
        data: values
      }
    ]
  }
}

async function loadAllCharts() {
  loading.value = true
  try {
    await Promise.all([
      loadCategoryChart(),
      loadTrendChart(),
      loadCompareChart(),
      loadDailyChart()
    ])
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.stats-page {
  min-height: 100%;
}

.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.chart {
  height: 320px;
  width: 100%;
}

.chart-empty {
  height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
