<template>
  <div class="system-admin">
    <div class="page-header">
      <h1>系統管理</h1>
      <p>管理系統設定和用戶權限</p>
    </div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="admin-card">
          <template #header>
            <div class="card-header">
              <span>用戶管理</span>
              <el-button type="primary" size="small" @click="showUserDialog = true">
                新增用戶
              </el-button>
            </div>
          </template>
          <div class="stat-item">
            <span class="stat-label">總用戶數:</span>
            <span class="stat-value">{{ userStats.total }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">管理員:</span>
            <span class="stat-value">{{ userStats.admins }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">一般用戶:</span>
            <span class="stat-value">{{ userStats.users }}</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="admin-card">
          <template #header>
            <span>系統狀態</span>
          </template>
          <div class="stat-item">
            <span class="stat-label">系統狀態:</span>
            <el-tag type="success">正常運行</el-tag>
          </div>
          <div class="stat-item">
            <span class="stat-label">資料庫連接:</span>
            <el-tag type="success">已連接</el-tag>
          </div>
          <div class="stat-item">
            <span class="stat-label">Redis 緩存:</span>
            <el-tag type="success">已連接</el-tag>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="admin-card">
          <template #header>
            <span>系統統計</span>
          </template>
          <div class="stat-item">
            <span class="stat-label">總帳戶數:</span>
            <span class="stat-value">{{ systemStats.accounts }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">總交易數:</span>
            <span class="stat-value">{{ systemStats.transactions }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">總信用卡數:</span>
            <span class="stat-value">{{ systemStats.cards }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 用戶列表 -->
    <el-card class="mt-4">
      <template #header>
        <span>用戶列表</span>
      </template>
      <el-table :data="users" style="width: 100%">
        <el-table-column prop="userId" label="用戶ID" width="120" />
        <el-table-column prop="firstName" label="姓名" width="150" />
        <el-table-column prop="userType" label="類型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.userType === 'A' ? 'danger' : 'primary'">
              {{ scope.row.userType === 'A' ? '管理員' : '一般用戶' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="創建時間" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="editUser(scope.row)">編輯</el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row)">刪除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增用戶對話框 -->
    <el-dialog v-model="showUserDialog" title="新增用戶" width="500px">
      <el-form :model="newUser" label-width="100px">
        <el-form-item label="用戶ID">
          <el-input v-model="newUser.userId" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="newUser.firstName" />
        </el-form-item>
        <el-form-item label="用戶類型">
          <el-select v-model="newUser.userType">
            <el-option label="管理員" value="A" />
            <el-option label="一般用戶" value="U" />
          </el-select>
        </el-form-item>
        <el-form-item label="密碼">
          <el-input v-model="newUser.password" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUserDialog = false">取消</el-button>
        <el-button type="primary" @click="createUser">確定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const showUserDialog = ref(false)
const users = ref([
  {
    userId: 'ADMIN001',
    firstName: 'Administrator',
    lastName: 'User',
    userType: 'A',
    createdAt: '2024-01-01'
  }
])

const userStats = ref({
  total: 1,
  admins: 1,
  users: 0
})

const systemStats = ref({
  accounts: 5,
  transactions: 10,
  cards: 5
})

const newUser = ref({
  userId: '',
  firstName: '',
  userType: 'U',
  password: ''
})

const editUser = (user: any) => {
  ElMessage.info('編輯用戶功能開發中')
}

const deleteUser = (user: any) => {
  ElMessage.warning('刪除用戶功能開發中')
}

const createUser = () => {
  ElMessage.success('新增用戶功能開發中')
  showUserDialog.value = false
}

onMounted(() => {
  // 載入系統數據
})
</script>

<style scoped>
.system-admin {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0 0 8px 0;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #606266;
}

.admin-card {
  height: 200px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.stat-label {
  color: #606266;
}

.stat-value {
  font-weight: bold;
  color: #303133;
}

.mt-4 {
  margin-top: 20px;
}
</style>
