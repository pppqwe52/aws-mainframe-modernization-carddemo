<template>
  <div class="card-management">
    <div class="page-header">
      <h1>信用卡管理</h1>
      <p>管理所有信用卡資訊</p>
      <el-button type="primary" @click="showCreateDialog = true">
        新增信用卡
      </el-button>
    </div>

    <!-- 搜尋和篩選 -->
    <el-card class="filter-card">
      <el-form :model="filters" inline>
        <el-form-item label="卡號">
          <el-input v-model="filters.cardNum" placeholder="輸入卡號" clearable />
        </el-form-item>
        <el-form-item label="帳戶ID">
          <el-input v-model="filters.accountId" placeholder="輸入帳戶ID" clearable />
        </el-form-item>
        <el-form-item label="狀態">
          <el-select v-model="filters.status" placeholder="選擇狀態" clearable>
            <el-option label="啟用" value="Y" />
            <el-option label="停用" value="N" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchCards">搜尋</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 信用卡列表 -->
    <el-card>
      <el-table :data="cards" style="width: 100%" v-loading="loading">
        <el-table-column prop="cardNum" label="卡號" width="180">
          <template #default="scope">
            <span>{{ formatCardNumber(scope.row.cardNum) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="cardAcctId" label="帳戶ID" width="120" />
        <el-table-column prop="cardEmbossedName" label="持卡人姓名" width="150" />
        <el-table-column prop="cardExpiryDate" label="到期日" width="120">
          <template #default="scope">
            <span>{{ formatDate(scope.row.cardExpiryDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="cardActiveStatus" label="狀態" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.cardActiveStatus === 'Y' ? 'success' : 'danger'">
              {{ scope.row.cardActiveStatus === 'Y' ? '啟用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="viewCard(scope.row)">查看</el-button>
            <el-button size="small" type="warning" @click="editCard(scope.row)">編輯</el-button>
            <el-button 
              size="small" 
              :type="scope.row.cardActiveStatus === 'Y' ? 'danger' : 'success'"
              @click="toggleCardStatus(scope.row)"
            >
              {{ scope.row.cardActiveStatus === 'Y' ? '停用' : '啟用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分頁 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增信用卡對話框 -->
    <el-dialog v-model="showCreateDialog" title="新增信用卡" width="600px">
      <el-form :model="newCard" :rules="cardRules" ref="cardFormRef" label-width="120px">
        <el-form-item label="帳戶ID" prop="cardAcctId">
          <el-input v-model="newCard.cardAcctId" />
        </el-form-item>
        <el-form-item label="持卡人姓名" prop="cardEmbossedName">
          <el-input v-model="newCard.cardEmbossedName" />
        </el-form-item>
        <el-form-item label="到期日" prop="cardExpiryDate">
          <el-date-picker
            v-model="newCard.cardExpiryDate"
            type="date"
            placeholder="選擇到期日"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="CVV" prop="cardCvvCd">
          <el-input v-model="newCard.cardCvvCd" maxlength="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createCard">確定</el-button>
      </template>
    </el-dialog>

    <!-- 信用卡詳情對話框 -->
    <el-dialog v-model="showDetailDialog" title="信用卡詳情" width="600px">
      <div v-if="selectedCard" class="card-detail">
        <div class="detail-item">
          <label>卡號:</label>
          <span>{{ formatCardNumber(selectedCard.cardNum) }}</span>
        </div>
        <div class="detail-item">
          <label>帳戶ID:</label>
          <span>{{ selectedCard.cardAcctId }}</span>
        </div>
        <div class="detail-item">
          <label>持卡人姓名:</label>
          <span>{{ selectedCard.cardEmbossedName }}</span>
        </div>
        <div class="detail-item">
          <label>到期日:</label>
          <span>{{ formatDate(selectedCard.cardExpiryDate) }}</span>
        </div>
        <div class="detail-item">
          <label>狀態:</label>
          <el-tag :type="selectedCard.cardActiveStatus === 'Y' ? 'success' : 'danger'">
            {{ selectedCard.cardActiveStatus === 'Y' ? '啟用' : '停用' }}
          </el-tag>
        </div>
        <div class="detail-item">
          <label>創建時間:</label>
          <span>{{ formatDateTime(selectedCard.createdAt) }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const showCreateDialog = ref(false)
const showDetailDialog = ref(false)
const selectedCard = ref(null)

const filters = ref({
  cardNum: '',
  accountId: '',
  status: ''
})

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const cards = ref([
  {
    cardNum: '4000123456789010',
    cardAcctId: '00000000001',
    cardEmbossedName: 'JOHN A DOE',
    cardExpiryDate: '2027-01-31',
    cardActiveStatus: 'Y',
    cardCvvCd: '123',
    createdAt: '2024-01-01T00:00:00'
  },
  {
    cardNum: '4000123456789011',
    cardAcctId: '00000000002',
    cardEmbossedName: 'JANE B SMITH',
    cardExpiryDate: '2026-06-30',
    cardActiveStatus: 'Y',
    cardCvvCd: '456',
    createdAt: '2024-01-02T00:00:00'
  },
  {
    cardNum: '4000123456789012',
    cardAcctId: '00000000003',
    cardEmbossedName: 'BOB C JOHNSON',
    cardExpiryDate: '2028-03-31',
    cardActiveStatus: 'Y',
    cardCvvCd: '789',
    createdAt: '2024-01-03T00:00:00'
  },
  {
    cardNum: '4000123456789013',
    cardAcctId: '00000000004',
    cardEmbossedName: 'ALICE D WILSON',
    cardExpiryDate: '2027-09-30',
    cardActiveStatus: 'Y',
    cardCvvCd: '456',
    createdAt: '2024-01-04T00:00:00'
  },
  {
    cardNum: '4000123456789014',
    cardAcctId: '00000000005',
    cardEmbossedName: 'CHARLIE E BROWN',
    cardExpiryDate: '2028-01-31',
    cardActiveStatus: 'Y',
    cardCvvCd: '789',
    createdAt: '2024-01-05T00:00:00'
  }
])

const newCard = ref({
  cardAcctId: '',
  cardEmbossedName: '',
  cardExpiryDate: '',
  cardCvvCd: ''
})

const cardRules = {
  cardAcctId: [{ required: true, message: '請輸入帳戶ID', trigger: 'blur' }],
  cardEmbossedName: [{ required: true, message: '請輸入持卡人姓名', trigger: 'blur' }],
  cardExpiryDate: [{ required: true, message: '請選擇到期日', trigger: 'change' }],
  cardCvvCd: [{ required: true, message: '請輸入CVV', trigger: 'blur' }]
}

const formatCardNumber = (cardNum: string) => {
  return cardNum.replace(/(\d{4})(?=\d)/g, '$1 ')
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-TW')
}

const formatDateTime = (date: string) => {
  return new Date(date).toLocaleString('zh-TW')
}

const searchCards = () => {
  ElMessage.info('搜尋功能開發中')
}

const resetFilters = () => {
  filters.value = {
    cardNum: '',
    accountId: '',
    status: ''
  }
}

const viewCard = (card: any) => {
  selectedCard.value = card
  showDetailDialog.value = true
}

const editCard = (card: any) => {
  ElMessage.info('編輯功能開發中')
}

const toggleCardStatus = async (card: any) => {
  const action = card.cardActiveStatus === 'Y' ? '停用' : '啟用'
  try {
    await ElMessageBox.confirm(`確定要${action}此信用卡嗎？`, '確認', {
      confirmButtonText: '確定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    card.cardActiveStatus = card.cardActiveStatus === 'Y' ? 'N' : 'Y'
    ElMessage.success(`信用卡已${action}`)
  } catch {
    // 用戶取消
  }
}

const createCard = () => {
  ElMessage.success('新增信用卡功能開發中')
  showCreateDialog.value = false
}

const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size
  loadCards()
}

const handleCurrentChange = (page: number) => {
  pagination.value.page = page
  loadCards()
}

const loadCards = () => {
  pagination.value.total = cards.value.length
}

onMounted(() => {
  loadCards()
})
</script>

<style scoped>
.card-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header div {
  flex: 1;
}

.page-header h1 {
  margin: 0 0 8px 0;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #606266;
}

.filter-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.card-detail {
  padding: 20px 0;
}

.detail-item {
  display: flex;
  margin-bottom: 15px;
  align-items: center;
}

.detail-item label {
  width: 120px;
  font-weight: bold;
  color: #606266;
}

.detail-item span {
  color: #303133;
}
</style>
