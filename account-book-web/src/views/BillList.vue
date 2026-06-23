<template>
  <div>
    <header class="page-header">
      <h2>账单管理</h2>
    </header>

    <MonthStats ref="statsRef" :refresh-key="statsRefreshKey" />

    <section>
      <el-card class="filter-card" shadow="never">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item label="收支类型">
            <el-select v-model="filters.type" placeholder="全部" clearable style="width: 120px">
              <el-option label="收入" value="income" />
              <el-option label="支出" value="expense" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-select
              v-model="filters.categoryId"
              placeholder="全部"
              clearable
              style="width: 140px"
            >
              <el-option
                v-for="c in categoryOptions"
                :key="c.id"
                :label="c.name"
                :value="c.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="btn-hover" @click="loadBills">查询</el-button>
            <el-button class="btn-hover" @click="resetFilters">重置</el-button>
            <el-button type="success" class="btn-hover" @click="openCreate">新增账单</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="table-card" shadow="never">
        <el-table v-loading="loading" :data="bills" stripe empty-text="暂无账单">
          <el-table-column prop="billDate" label="日期" width="120" />
          <el-table-column label="收支类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.type === 'income' ? 'success' : 'danger'">
                {{ row.type === 'income' ? '收入' : '支出' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="categoryName" label="分类" width="120" />
          <el-table-column label="金额" width="120">
            <template #default="{ row }">
              <span :class="row.type === 'income' ? 'stat-positive' : 'stat-negative'">
                {{ row.type === 'income' ? '+' : '-' }}¥{{ formatMoney(row.amount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="480px"
      destroy-on-close
      @closed="editingBill = null"
    >
      <BillForm ref="billFormRef" :bill="editingBill" />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="btn-hover" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MonthStats from '@/components/MonthStats.vue'
import BillForm from '@/components/BillForm.vue'
import { listBills, getBill, createBill, updateBill, deleteBill } from '@/api/bill'
import { listCategories } from '@/api/category'

const loading = ref(false)
const submitting = ref(false)
const bills = ref([])
const categoryOptions = ref([])
const dateRange = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('新增账单')
const editingBill = ref(null)
const editingId = ref(null)
const billFormRef = ref()
const statsRef = ref()
const statsRefreshKey = ref(0)

const filters = reactive({
  type: '',
  categoryId: null
})

function formatMoney(val) {
  return Number(val ?? 0).toFixed(2)
}

function buildQueryParams() {
  const params = {}
  if (dateRange.value?.[0]) params.startDate = dateRange.value[0]
  if (dateRange.value?.[1]) params.endDate = dateRange.value[1]
  if (filters.type) params.type = filters.type
  if (filters.categoryId) params.categoryId = filters.categoryId
  return params
}

async function loadCategories() {
  categoryOptions.value = await listCategories()
}

async function loadBills() {
  loading.value = true
  try {
    const page = await listBills(buildQueryParams())
    bills.value = page?.records ?? page ?? []
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  dateRange.value = null
  filters.type = ''
  filters.categoryId = null
  loadBills()
}

function refreshStats() {
  statsRefreshKey.value += 1
  statsRef.value?.loadStats?.()
}

function openCreate() {
  dialogTitle.value = '新增账单'
  editingId.value = null
  editingBill.value = null
  dialogVisible.value = true
}

async function openEdit(row) {
  dialogTitle.value = '编辑账单'
  editingId.value = row.id
  const detail = await getBill(row.id)
  editingBill.value = detail
  dialogVisible.value = true
}

async function handleSubmit() {
  const payload = await billFormRef.value?.validate()
  if (!payload) return
  submitting.value = true
  try {
    if (editingId.value) {
      await updateBill(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createBill(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await loadBills()
    refreshStats()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除 ${row.billDate} 的账单吗？`, '提示', {
    type: 'warning'
  })
  await deleteBill(row.id)
  ElMessage.success('删除成功')
  await loadBills()
  refreshStats()
}

onMounted(async () => {
  await loadCategories()
  await loadBills()
})
</script>
