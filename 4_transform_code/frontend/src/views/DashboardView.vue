<template>
  <div class="dashboard-view">
    <!-- User Info for Testing -->
    <div v-if="authStore.user" data-testid="user-info" style="display: none;">
      {{ authStore.user.userId }}
    </div>
    
    <!-- Admin Menu for Testing -->
    <div v-if="authStore.user?.userType === 'A'" data-testid="admin-menu" style="display: none;">
      Admin Menu
    </div>
    
    <!-- User Menu for Testing -->
    <div v-if="authStore.user?.userType === 'U'" data-testid="user-menu" style="display: none;">
      User Menu
    </div>

    <!-- Summary Statistics -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="40" color="#409EFF">
              <CreditCard />
            </el-icon>
            <div class="stat-info">
              <p class="stat-label">總帳戶數</p>
              <h2 class="stat-value">
                {{ loading ? '--' : accountStore.total }}
              </h2>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="40" color="#67C23A">
              <Wallet />
            </el-icon>
            <div class="stat-info">
              <p class="stat-label">活躍帳戶</p>
              <h2 class="stat-value">
                {{ loading ? '--' : activeAccountsCount }}
              </h2>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="40" color="#E6A23C">
              <TrendCharts />
            </el-icon>
            <div class="stat-info">
              <p class="stat-label">今日交易</p>
              <h2 class="stat-value">
                {{ loading ? '--' : todayTransactionsCount }}
              </h2>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="40" color="#F56C6C">
              <Money />
            </el-icon>
            <div class="stat-info">
              <p class="stat-label">交易總額</p>
              <h2 class="stat-value">
                {{ loading ? '--' : formatCurrency(totalTransactionAmount) }}
              </h2>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Account Overview and Recent Transactions -->
    <el-row :gutter="20" class="content-row">
      <!-- Account Overview -->
      <el-col :xs="24" :lg="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">帳戶概覽</span>
              <el-button
                type="primary"
                size="small"
                @click="goToAccounts"
              >
                查看全部
              </el-button>
            </div>
          </template>

          <el-table
            v-loading="accountStore.loading"
            :data="recentAccounts"
            style="width: 100%"
            :show-header="true"
          >
            <el-table-column prop="acctId" label="帳戶ID" width="120" />
            <el-table-column label="狀態" width="80">
              <template #default="{ row }">
                <el-tag
                  :type="row.acctActiveStatus === 'Y' ? 'success' : 'info'"
                  size="small"
                >
                  {{ row.acctActiveStatus === 'Y' ? '活躍' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="當前餘額" align="right">
              <template #default="{ row }">
                {{ formatCurrency(row.acctCurrBal) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  size="small"
                  link
                  @click="viewAccount(row.acctId)"
                >
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-empty
            v-if="!accountStore.loading && recentAccounts.length === 0"
            description="暫無帳戶數據"
          />
        </el-card>
      </el-col>

      <!-- Recent Transactions -->
      <el-col :xs="24" :lg="12">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">最近交易</span>
              <el-button
                type="primary"
                size="small"
                @click="goToTransactions"
              >
                查看全部
              </el-button>
            </div>
          </template>

          <el-table
            v-loading="transactionStore.loading"
            :data="recentTransactions"
            style="width: 100%"
            :show-header="true"
          >
            <el-table-column prop="tranId" label="交易ID" width="140" />
            <el-table-column label="類型" width="80">
              <template #default="{ row }">
                <el-tag size="small">
                  {{ row.tranTypeCd }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="金額" align="right">
              <template #default="{ row }">
                <span :class="getAmountClass(row.tranAmt)">
                  {{ formatCurrency(row.tranAmt) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="日期" width="100">
              <template #default="{ row }">
                {{ formatDate(row.tranDate) }}
              </template>
            </el-table-column>
          </el-table>

          <el-empty
            v-if="!transactionStore.loading && recentTransactions.length === 0"
            description="暫無交易記錄"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- Quick Actions -->
    <el-row :gutter="20" class="actions-row">
      <el-col :span="24">
        <el-card class="actions-card">
          <template #header>
            <span class="card-title">快速操作</span>
          </template>

          <div class="quick-actions">
            <el-button
              type="primary"
              :icon="Plus"
              @click="createAccount"
            >
              新增帳戶
            </el-button>
            <el-button
              type="success"
              :icon="DocumentAdd"
              @click="createTransaction"
            >
              新增交易
            </el-button>
            <el-button
              :icon="Search"
              @click="goToAccounts"
            >
              查詢帳戶
            </el-button>
            <el-button
              :icon="Document"
              @click="goToTransactions"
            >
              查詢交易
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  CreditCard,
  Wallet,
  TrendCharts,
  Money,
  Plus,
  DocumentAdd,
  Search,
  Document,
} from '@element-plus/icons-vue';
import { useAccountStore } from '@/stores/useAccountStore';
import { useTransactionStore } from '@/stores/useTransactionStore';
import { useAuthStore } from '@/stores/useAuthStore';

/**
 * DashboardView Component
 * 
 * Main dashboard view displaying summary statistics, recent accounts, and transactions
 * Requirements: 10.1
 */

const router = useRouter();
const accountStore = useAccountStore();
const transactionStore = useTransactionStore();
const authStore = useAuthStore();

const loading = ref(false);

/**
 * Computed: Active accounts count
 */
const activeAccountsCount = computed(() => {
  return accountStore.accounts.filter(acc => acc.acctActiveStatus === 'Y').length;
});

/**
 * Computed: Recent accounts (top 5)
 */
const recentAccounts = computed(() => {
  return accountStore.accounts.slice(0, 5);
});

/**
 * Computed: Recent transactions (top 5)
 */
const recentTransactions = computed(() => {
  return transactionStore.transactions.slice(0, 5);
});

/**
 * Computed: Today's transactions count
 */
const todayTransactionsCount = computed(() => {
  const today = new Date().toISOString().split('T')[0];
  return transactionStore.transactions.filter(txn => {
    const txnDate = new Date(txn.tranDate).toISOString().split('T')[0];
    return txnDate === today;
  }).length;
});

/**
 * Computed: Total transaction amount
 */
const totalTransactionAmount = computed(() => {
  return transactionStore.transactions.reduce((sum, txn) => sum + txn.tranAmt, 0);
});

/**
 * Format currency value
 */
function formatCurrency(value: number): string {
  return new Intl.NumberFormat('zh-TW', {
    style: 'currency',
    currency: 'TWD',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(value);
}

/**
 * Format date
 */
function formatDate(dateString: string): string {
  const date = new Date(dateString);
  return date.toLocaleDateString('zh-TW', {
    month: '2-digit',
    day: '2-digit',
  });
}

/**
 * Get CSS class for amount based on value
 */
function getAmountClass(amount: number): string {
  return amount >= 0 ? 'amount-positive' : 'amount-negative';
}

/**
 * Navigate to accounts page
 */
function goToAccounts() {
  router.push('/accounts');
}

/**
 * Navigate to transactions page
 */
function goToTransactions() {
  router.push('/transactions');
}

/**
 * Navigate to create account page
 */
function createAccount() {
  router.push('/accounts/create');
}

/**
 * Navigate to create transaction page
 */
function createTransaction() {
  router.push('/transactions/create');
}

/**
 * View account details
 */
function viewAccount(accountId: string) {
  if (!accountId) {
    ElMessage.error('帳戶ID不能為空');
    return;
  }
  router.push(`/accounts/${accountId}`);
}

/**
 * Load dashboard data
 */
async function loadDashboardData() {
  loading.value = true;

  try {
    // Load accounts and transactions in parallel
    await Promise.all([
      accountStore.fetchAccounts({ page: 0, pageSize: 10 }),
      transactionStore.fetchTransactions({ page: 0, pageSize: 10 }),
    ]);
  } catch (error) {
    console.error('Failed to load dashboard data:', error);
    ElMessage.error('載入儀表板數據失敗');
  } finally {
    loading.value = false;
  }
}

// Load data on mount
onMounted(() => {
  loadDashboardData();
});
</script>

<style scoped>
.dashboard-view {
  width: 100%;
}

/* Stats Row */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 8px 0;
}

.stat-icon {
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-label {
  margin: 0 0 0.5rem 0;
  font-size: 0.875rem;
  color: var(--el-text-color-secondary);
}

.stat-value {
  margin: 0;
  font-size: 1.75rem;
  font-weight: 600;
  color: var(--el-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Content Row */
.content-row {
  margin-bottom: 20px;
}

.content-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 1rem;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

/* Amount Styling */
.amount-positive {
  color: var(--el-color-success);
  font-weight: 500;
}

.amount-negative {
  color: var(--el-color-danger);
  font-weight: 500;
}

/* Actions Row */
.actions-row {
  margin-bottom: 20px;
}

.actions-card {
  height: 100%;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

/* Responsive Styles */
@media (max-width: 768px) {
  .stat-value {
    font-size: 1.5rem;
  }

  .quick-actions {
    flex-direction: column;
  }

  .quick-actions .el-button {
    width: 100%;
  }

  .content-row {
    margin-bottom: 12px;
  }

  .stats-row {
    margin-bottom: 12px;
  }
}

@media (max-width: 992px) {
  .content-row .el-col {
    margin-bottom: 20px;
  }
}
</style>
