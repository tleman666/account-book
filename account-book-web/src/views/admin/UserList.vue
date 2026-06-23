<template>
  <div>
    <header class="page-header">
      <h2>用户管理</h2>
    </header>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" @submit.prevent="handleSearch">
        <el-form-item label="搜索">
          <el-input
            v-model="filters.keyword"
            placeholder="用户名 / 昵称"
            clearable
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select
            v-model="filters.role"
            placeholder="全部"
            clearable
            style="width: 120px"
            @change="handleSearch"
          >
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="filters.status"
            placeholder="全部"
            clearable
            style="width: 120px"
            @change="handleSearch"
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" class="btn-hover">查询</el-button>
          <el-button native-type="button" class="btn-hover" @click="resetFilters">重置</el-button>
          <el-button native-type="button" class="btn-hover" @click="openCreate">新建用户</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="users" stripe empty-text="暂无用户">
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openResetPassword(row)">重置密码</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="toggleStatus(row, 0)"
            >
              禁用
            </el-button>
            <el-button v-else type="success" link @click="toggleStatus(row, 1)">启用</el-button>
            <el-button
              v-if="row.role !== 'ADMIN'"
              type="danger"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="新建用户" width="420px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="createForm.nickname" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editVisible" title="编辑用户" width="420px" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :model-value="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="detail.billCount != null" label="数据摘要">
          <span class="detail-hint">
            账单 {{ detail.billCount }} 条，分类 {{ detail.categoryCount }} 个
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdVisible" title="重置密码" width="400px" destroy-on-close>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="用户">
          <span>{{ pwdForm.username }}</span>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="pwdForm.password" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleResetPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminUsers,
  getAdminUser,
  createAdminUser,
  updateAdminUser,
  resetAdminUserPassword,
  deleteAdminUser
} from '@/api/admin'
import { usernameRules, passwordRules } from '@/utils/validate'

const loading = ref(false)
const submitting = ref(false)
const users = ref([])

const filters = reactive({
  keyword: '',
  role: undefined,
  status: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const createVisible = ref(false)
const editVisible = ref(false)
const pwdVisible = ref(false)
const createFormRef = ref()
const editFormRef = ref()
const pwdFormRef = ref()

const createForm = reactive({
  username: '',
  password: '',
  nickname: ''
})

const createRules = {
  username: usernameRules,
  password: passwordRules
}

const editForm = reactive({
  id: null,
  username: '',
  nickname: '',
  role: 'USER',
  status: 1
})

const detail = reactive({
  billCount: null,
  categoryCount: null
})

const pwdForm = reactive({
  id: null,
  username: '',
  password: ''
})

const pwdRules = {
  password: passwordRules
}

function formatTime(val) {
  if (!val) return '-'
  return String(val).replace('T', ' ').slice(0, 19)
}

function handleSearch() {
  pagination.pageNum = 1
  loadList()
}

function resetFilters() {
  filters.keyword = ''
  filters.role = undefined
  filters.status = undefined
  handleSearch()
}

async function loadList() {
  loading.value = true
  try {
    const page = await getAdminUsers({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      keyword: filters.keyword,
      role: filters.role,
      status: filters.status
    })
    users.value = page?.records ?? []
    pagination.total = page?.total ?? 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  createForm.username = ''
  createForm.password = ''
  createForm.nickname = ''
  createVisible.value = true
}

async function handleCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createAdminUser({ ...createForm })
    ElMessage.success('用户已创建')
    createVisible.value = false
    loadList()
  } finally {
    submitting.value = false
  }
}

async function openEdit(row) {
  editForm.id = row.id
  editForm.username = row.username
  editForm.nickname = row.nickname
  editForm.role = row.role
  editForm.status = row.status
  detail.billCount = null
  detail.categoryCount = null
  editVisible.value = true
  try {
    const data = await getAdminUser(row.id)
    editForm.nickname = data.nickname
    editForm.role = data.role
    editForm.status = data.status
    detail.billCount = data.billCount
    detail.categoryCount = data.categoryCount
  } catch {
    /* 列表数据已填充 */
  }
}

async function handleEdit() {
  submitting.value = true
  try {
    await updateAdminUser(editForm.id, {
      nickname: editForm.nickname,
      role: editForm.role,
      status: editForm.status
    })
    ElMessage.success('已保存')
    editVisible.value = false
    loadList()
  } finally {
    submitting.value = false
  }
}

function openResetPassword(row) {
  pwdForm.id = row.id
  pwdForm.username = row.username
  pwdForm.password = ''
  pwdVisible.value = true
}

async function handleResetPassword() {
  const valid = await pwdFormRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await resetAdminUserPassword(pwdForm.id, { password: pwdForm.password })
    ElMessage.success('密码已重置')
    pwdVisible.value = false
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row, status) {
  const action = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${action}用户「${row.username}」吗？`, '提示', {
    type: 'warning'
  })
  await updateAdminUser(row.id, { status })
  ElMessage.success(`已${action}`)
  loadList()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `删除用户「${row.username}」将同时删除其全部账单与分类，且不可恢复。确定继续？`,
    '危险操作',
    { type: 'warning' }
  )
  await deleteAdminUser(row.id)
  ElMessage.success('用户已删除')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.detail-hint {
  color: #909399;
  font-size: 13px;
}
</style>
