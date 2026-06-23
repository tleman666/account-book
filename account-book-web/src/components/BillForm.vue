<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
    <el-form-item label="收支类型" prop="type">
      <el-radio-group v-model="form.type" @change="onTypeChange">
        <el-radio value="income">收入</el-radio>
        <el-radio value="expense">支出</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item label="分类" prop="categoryId">
      <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
        <el-option
          v-for="item in filteredCategories"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
    </el-form-item>
    <el-form-item label="金额" prop="amount">
      <el-input-number
        v-model="form.amount"
        :min="0.01"
        :precision="2"
        :step="1"
        style="width: 100%"
      />
    </el-form-item>
    <el-form-item label="账单日期" prop="billDate">
      <el-date-picker
        v-model="form.billDate"
        type="date"
        placeholder="选择日期"
        value-format="YYYY-MM-DD"
        style="width: 100%"
      />
    </el-form-item>
    <el-form-item label="备注" prop="remark">
      <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
    </el-form-item>
  </el-form>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { listCategories } from '@/api/category'
import {
  billAmountRules,
  billTypeRules,
  billDateRules,
  billCategoryRules
} from '@/utils/validate'

const props = defineProps({
  bill: {
    type: Object,
    default: null
  }
})

const formRef = ref()
const categories = ref([])

const form = reactive({
  type: 'expense',
  categoryId: null,
  amount: null,
  billDate: '',
  remark: ''
})

const rules = {
  type: billTypeRules,
  categoryId: billCategoryRules,
  amount: billAmountRules,
  billDate: billDateRules
}

const filteredCategories = computed(() =>
  categories.value.filter((c) => c.type === form.type)
)

async function loadCategories() {
  categories.value = await listCategories()
}

function onTypeChange() {
  const stillValid = filteredCategories.value.some((c) => c.id === form.categoryId)
  if (!stillValid) {
    form.categoryId = null
  }
}

function resetForm(data) {
  if (data) {
    form.type = data.type
    form.categoryId = data.categoryId
    form.amount = Number(data.amount)
    form.billDate = data.billDate
    form.remark = data.remark || ''
  } else {
    form.type = 'expense'
    form.categoryId = null
    form.amount = null
    form.billDate = new Date().toISOString().slice(0, 10)
    form.remark = ''
  }
}

watch(
  () => props.bill,
  (val) => resetForm(val),
  { immediate: true }
)

loadCategories()

async function validate() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return null
  const category = categories.value.find((c) => c.id === form.categoryId)
  if (!category) {
    ElMessage.error('请选择有效分类')
    return null
  }
  if (category.type !== form.type) {
    ElMessage.error('账单类型与分类类型不一致')
    return null
  }
  return {
    type: form.type,
    categoryId: form.categoryId,
    amount: form.amount,
    billDate: form.billDate,
    remark: form.remark || undefined
  }
}

defineExpose({ validate, loadCategories })
</script>
