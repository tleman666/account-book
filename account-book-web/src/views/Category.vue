<template>
  <div>
    <header class="page-header">
      <h2>分类管理</h2>
    </header>

    <section>
      <el-card class="filter-card" shadow="never">
        <el-form :inline="true" @submit.prevent>
          <el-form-item label="收支类型">
            <el-radio-group v-model="filterType" @change="loadList">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="income">收入</el-radio-button>
              <el-radio-button label="expense">支出</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="btn-hover" @click="openCreate">新增分类</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="table-card" shadow="never">
        <el-table v-loading="loading" :data="categories" stripe empty-text="暂无分类">
          <el-table-column prop="name" label="分类名称" min-width="160" />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="row.type === 'income' ? 'success' : 'danger'">
                {{ row.type === 'income' ? '收入' : '支出' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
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
      width="420px"
      destroy-on-close
      @closed="editingId = null"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：餐饮、工资" />
        </el-form-item>
        <el-form-item label="收支类型" prop="type">
          <el-radio-group v-model="form.type" :disabled="!!editingId">
            <el-radio value="income">收入</el-radio>
            <el-radio value="expense">支出</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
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
import {
  listCategories,
  createCategory,
  updateCategory,
  deleteCategory
} from '@/api/category'
import { categoryNameRules, categoryTypeRules } from '@/utils/validate'

const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const filterType = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const editingId = ref(null)
const formRef = ref()

const form = reactive({
  name: '',
  type: 'expense',
  sortOrder: 0
})

const rules = {
  name: categoryNameRules,
  type: categoryTypeRules
}

function formatTime(val) {
  if (!val) return '-'
  return String(val).replace('T', ' ').slice(0, 19)
}

async function loadList() {
  loading.value = true
  try {
    const params = filterType.value ? { type: filterType.value } : {}
    categories.value = await listCategories(params)
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.name = ''
  form.type = 'expense'
  form.sortOrder = 0
}

function openCreate() {
  dialogTitle.value = '新增分类'
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  dialogTitle.value = '编辑分类'
  editingId.value = row.id
  form.name = row.name
  form.type = row.type
  form.sortOrder = row.sortOrder ?? 0
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      name: form.name,
      type: form.type,
      sortOrder: form.sortOrder
    }
    if (editingId.value) {
      await updateCategory(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createCategory(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await loadList()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '提示', {
    type: 'warning'
  })
  try {
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    await loadList()
  } catch {
    /* 错误信息由 request 拦截器展示，如「分类下存在账单」 */
  }
}

onMounted(loadList)
</script>
