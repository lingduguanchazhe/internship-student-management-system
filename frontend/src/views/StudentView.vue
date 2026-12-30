<template>
  <div class="layout">
    <header class="topbar">
      <div>
        <strong>学生管理系统</strong>
        <span class="sub">本地实习项目</span>
      </div>
      <div class="user-area">
        <span>{{ currentUser.username }}（{{ roleText }}）</span>
        <el-button link type="primary" @click="logout">退出登录</el-button>
      </div>
    </header>

    <main class="content">
      <section class="page-card stats" v-if="stats.length">
        <div class="stats-title">按班级统计</div>
        <el-tag v-for="item in stats" :key="item.className" class="stat-tag" type="info">
          {{ item.className }}：{{ item.count }} 人
        </el-tag>
      </section>

      <section class="page-card">
        <el-form :inline="true" :model="query" class="search-form">
          <el-form-item label="学号">
            <el-input v-model="query.studentNo" placeholder="支持模糊查询" clearable />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="query.name" placeholder="支持模糊查询" clearable />
          </el-form-item>
          <el-form-item label="班级">
            <el-input v-model="query.className" placeholder="支持模糊查询" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="onSearch">查询</el-button>
            <el-button @click="onReset">重置</el-button>
            <el-button type="success" @click="openCreate">新增学生</el-button>
          </el-form-item>
        </el-form>

        <div class="table-wrap">
        <el-table :data="records" stripe v-loading="loading">
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="name" label="姓名" width="120" />
          <el-table-column prop="gender" label="性别" width="80" />
          <el-table-column prop="className" label="班级" width="140" />
          <el-table-column prop="phone" label="电话" width="140" />
          <el-table-column prop="createdAt" label="创建时间" min-width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="isAdmin" link type="danger" @click="onDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>

        <div class="pager">
          <el-pagination
            background
            layout="total, prev, pager, next, sizes"
            :total="total"
            :page-size="query.size"
            :current-page="query.page"
            :page-sizes="[5, 10, 20]"
            @current-change="onPageChange"
            @size-change="onSizeChange"
          />
        </div>
      </section>
    </main>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" @closed="onDialogClosed">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" maxlength="20" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="form.className" maxlength="50" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" maxlength="11" placeholder="选填，11位手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createStudent,
  deleteStudent,
  fetchClassStats,
  fetchStudents,
  updateStudent
} from '../api/student'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const stats = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()

const currentUser = JSON.parse(localStorage.getItem('sms_user') || '{"username":"","role":""}')
const isAdmin = computed(() => currentUser.role === 'ADMIN')
const roleText = computed(() => (isAdmin.value ? '管理员' : '普通用户'))
const dialogTitle = computed(() => (editingId.value ? '编辑学生' : '新增学生'))

const query = reactive({
  studentNo: '',
  name: '',
  className: '',
  page: 1,
  size: 10
})

const form = reactive({
  studentNo: '',
  name: '',
  gender: '男',
  className: '',
  phone: ''
})

const rules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9]{4,20}$/, message: '学号须为4到20位字母或数字', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  className: [{ required: true, message: '请输入班级', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

function formatTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadStats() {
  const res = await fetchClassStats()
  stats.value = res.data || []
}

async function loadList() {
  loading.value = true
  try {
    const res = await fetchStudents({
      studentNo: query.studentNo,
      name: query.name,
      className: query.className,
      page: query.page,
      size: query.size
    })
    records.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.page = 1
  loadList()
}

function onReset() {
  query.studentNo = ''
  query.name = ''
  query.className = ''
  query.page = 1
  loadList()
}

function onPageChange(page) {
  query.page = page
  loadList()
}

function onSizeChange(size) {
  query.size = size
  query.page = 1
  loadList()
}

function resetForm() {
  form.studentNo = ''
  form.name = ''
  form.gender = '男'
  form.className = ''
  form.phone = ''
}

async function clearFormValidate() {
  await nextTick()
  formRef.value?.clearValidate()
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
  clearFormValidate()
}

function openEdit(row) {
  editingId.value = row.id
  form.studentNo = row.studentNo
  form.name = row.name
  form.gender = row.gender
  form.className = row.className
  form.phone = row.phone || ''
  dialogVisible.value = true
  clearFormValidate()
}

function onDialogClosed() {
  resetForm()
  formRef.value?.clearValidate()
}

async function onSave() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateStudent(editingId.value, form)
      ElMessage.success('修改成功')
    } else {
      await createStudent(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await Promise.all([loadList(), loadStats()])
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除学生 ${row.name} 吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  if (records.value.length === 1 && query.page > 1) {
    query.page -= 1
  }
  await Promise.all([loadList(), loadStats()])
}

function logout() {
  localStorage.removeItem('sms_token')
  localStorage.removeItem('sms_user')
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadList(), loadStats()])
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.topbar {
  height: 60px;
  padding: 0 24px;
  background: #1f2d3d;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.sub {
  margin-left: 12px;
  color: #c0c4cc;
  font-size: 13px;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.content {
  padding: 20px 24px 32px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-title {
  margin-bottom: 10px;
  font-weight: 600;
}

.stat-tag {
  margin: 0 8px 8px 0;
}

.search-form {
  margin-bottom: 8px;
}

.table-wrap {
  width: 100%;
  overflow-x: auto;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  overflow-x: auto;
}

@media (max-width: 768px) {
  .topbar {
    height: auto;
    padding: 12px 16px;
    flex-wrap: wrap;
    gap: 8px;
  }

  .sub {
    display: block;
    margin: 4px 0 0;
  }

  .content {
    padding: 12px;
  }

  .pager {
    justify-content: flex-start;
  }

  .pager :deep(.el-pagination) {
    flex-wrap: wrap;
    row-gap: 8px;
  }
}
</style>
