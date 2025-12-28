<template>
  <div class="transaction-list-view">
    <el-card class="header-card">
      <div class="header-content">
        <h1>交易管理</h1>
        <el-button type="primary" @click="handleCreate" :size="isMobile ? 'default' : 'default'">
          <el-icon><Plus /></el-icon>
          <span v-if="!isMobile">新增交易</span>
        </el-button>
      </div>
    </el-card>

    <el-card class="filter-card">
      <el-form :inline="!isMobile" :model="filters" class="filter-form" label-position="top">
        <el-form-item label="日期範圍">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="開始日期"
            end-placeholder="結束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :size="isMobile ? 'default' : 'default'"
            style="width: 100%"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        <el-form-item label="卡號">
          <el-input
            v-model="filters.cardNum"
            placeholder="請輸入卡號"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="交易類型">
          <el-select
            v-model="filters.transactionType"
            placeholder="請選擇交易類型"
            clearable
            style="width: 100%"
            @clear="handleSearch"
          >
            <el-option label="購買 (01)" value="01" />
            <el-option label="退款 (02)" value="02" />
            <el-option label="提現 (03)" value="03" />
            <el-option label="轉帳 (04)" value="04" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isMobile" label="金額範圍">
          <el-input-number
            v-model="filters.minAmount"
            :min="0"
            :precision="2"
            placeholder="最小金額"
            style="width: 120px"
          />
          <span style="margin: 0 8px">-</span>
          <el-input-number
            v-model="filters.maxAmount"
            :min="0"
            :precision="2"
            placeholder="最大金額"
            style="width: 120px"
          />
        </el-form-item>
        <el-form-item :label="isMobile ? ' ' : ''">
          <div class="filter-buttons">
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜尋
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
            <el-button v-if="!isMobile" @click="handleExport">
              <el-icon><Download /></el-icon>
              匯出
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <!-- Desktop Table -->
      <el-table
        v-if="!isMobile"
        v-loading="transactionStore.loading"
        :data="transactionStore.transactions"
        stripe
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="tranId" label="交易 ID" width="180" sortable="custom" />
        <el-table-column prop="tranDate" label="交易日期" width="180" sortable="custom">
          <template #default="{ row }">
            {{ formatDateTime(row.tranDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="tranCardNum" label="卡號" width="180">
          <template #default="{ row }">
            {{ maskCardNumber(row.tranCardNum) }}
          </template>
        </el-table-column>
        <el-table-column prop="tranTypeCd" label="交易類型" width="120">
          <template #default="{ row }">
            {{ getTransactionTypeLabel(row.tranTypeCd) }}
          </template>
        </el-table-column>
        <el-table-column prop="tranAmt" label="交易金額" width="150" sortable="custom">
          <template #default="{ row }">
            <span :class="getAmountClass(row.tranTypeCd)">
              {{ formatCurrency(row.tranAmt) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="tranMerchantName" label="商家名稱" min-width="200">
          <template #default="{ row }">
            {{ row.tranMerchantName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="tranDesc" label="交易描述" min-width="200">
          <template #default="{ row }">
            {{ row.tranDesc || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleView(row.tranId)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Mobile Card List -->
      <div v-else class="mobile-list">
        <div v-if="transactionStore.loading" class="mobile-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>載入中...</span>
        </div>
        <div
          v-else
          v-for="transaction in transactionStore.transactions"
          :key="transaction.tranId"
          class="mobile-card"
          @click="handleView(transaction.tranId)"
        >
          <div class="mobile-card-header">
            <div class="mobile-card-title">
              <span class="mobile-card-id">{{ transaction.tranId }}</span>
              <el-tag :type="getTransactionTagType(transaction.tranTypeCd)" size="small">
                {{ getTransactionTypeLabel(transaction.tranTypeCd) }}
              </el-tag>
            </div>
            <div class="mobile-card-date">
              {{ formatDateTime(transaction.tranDate) }}
            </div>
          </div>
          <div class="mobile-card-body">
            <div class="mobile-card-row">
              <span class="mobile-card-label">卡號:</span>
              <span class="mobile-card-value">{{ maskCardNumber(transaction.tranCardNum) }}</span>
            </div>
            <div class="mobile-card-row">
              <span class="mobile-card-label">金額:</span>
              <span :class="['mobile-card-value', getAmountClass(transaction.tranTypeCd)]">
                {{ formatCurrency(transaction.tranAmt) }}
              </span>
            </div>
            <div v-if="transaction.tranMerchantName" class="mobile-card-row">
              <span class="mobile-card-label">商家:</span>
              <span class="mobile-card-value">{{ transaction.tranMerchantName }}</span>
            </div>
            <div v-if="transaction.tranDesc" class="mobile-card-row">
              <span class="mobile-card-label">描述:</span>
              <span class="mobile-card-value mobile-card-desc">{{ transaction.tranDesc }}</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!transactionStore.loading && transactionStore.transactions.length === 0" description="暫無資料" />
      </div>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="currentPageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="transactionStore.total"
          :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
          :small="isMobile"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Plus, Search, Refresh, Download, View, Loading } from '@element-plus/icons-vue';
import { useTransactionStore } from '@/stores/useTransactionStore';

const router = useRouter();
const transactionStore = useTransactionStore();

// Mobile detection
const isMobile = computed(() => window.innerWidth < 768);

// Filters
const filters = ref({
  startDate: '',
  endDate: '',
  cardNum: '',
  transactionType: '',
  minAmount: undefined as number | undefined,
  maxAmount: undefined as number | undefined,
});

// Date range picker
const dateRange = ref<[string, string] | null>(null);

// Pagination
const currentPage = ref(1);
const currentPageSize = ref(10);

// Sorting
const sortBy = ref<string>('tranProcTs');
const sortDirection = ref<'ASC' | 'DESC'>('DESC');

/**
 * Format currency value
 * Requirements: 3.5
 */
const formatCurrency = (value: number): string => {
  return new Intl.NumberFormat('zh-TW', {
    style: 'currency',
    currency: 'TWD',
  }).format(value);
};

/**
 * Format date and time value
 */
const formatDateTime = (dateString: string): string => {
  if (!dateString) return '-';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('zh-TW', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).format(date);
};

/**
 * Mask card number for security
 * Shows only last 4 digits
 */
const maskCardNumber = (cardNum: string): string => {
  if (!cardNum || cardNum.length < 4) return cardNum;
  return '**** **** **** ' + cardNum.slice(-4);
};

/**
 * Get transaction type label
 */
const getTransactionTypeLabel = (typeCode: string): string => {
  const types: Record<string, string> = {
    '01': '購買',
    '02': '退款',
    '03': '提現',
    '04': '轉帳',
  };
  return types[typeCode] || typeCode;
};

/**
 * Get CSS class for amount based on transaction type
 */
const getAmountClass = (typeCode: string): string => {
  // Refunds are positive for the customer
  if (typeCode === '02') {
    return 'amount-positive';
  }
  // Purchases, withdrawals, transfers are negative
  return 'amount-negative';
};

/**
 * Get tag type for transaction type
 */
const getTransactionTagType = (typeCode: string): string => {
  const types: Record<string, string> = {
    '01': 'danger',   // Purchase
    '02': 'success',  // Refund
    '03': 'warning',  // Withdrawal
    '04': 'info',     // Transfer
  };
  return types[typeCode] || '';
};

/**
 * Handle date range change
 */
const handleDateRangeChange = (value: [string, string] | null) => {
  if (value) {
    filters.value.startDate = value[0];
    filters.value.endDate = value[1];
  } else {
    filters.value.startDate = '';
    filters.value.endDate = '';
  }
};

/**
 * Load transactions with current filters and pagination
 * Requirements: 3.1, 3.2
 */
const loadTransactions = async () => {
  try {
    const params = {
      page: currentPage.value - 1, // Backend uses 0-based indexing
      pageSize: currentPageSize.value,
      sortBy: sortBy.value,
      sortDirection: sortDirection.value,
    };

    // Add filters only if they have values
    if (filters.value.startDate) {
      params.startDate = filters.value.startDate + 'T00:00:00';
    }
    if (filters.value.endDate) {
      params.endDate = filters.value.endDate + 'T23:59:59';
    }
    if (filters.value.cardNum) {
      params.cardNum = filters.value.cardNum;
    }
    if (filters.value.transactionType) {
      params.tranTypeCd = filters.value.transactionType;
    }
    if (filters.value.minAmount !== undefined && filters.value.minAmount !== null) {
      params.minAmount = filters.value.minAmount;
    }
    if (filters.value.maxAmount !== undefined && filters.value.maxAmount !== null) {
      params.maxAmount = filters.value.maxAmount;
    }

    await transactionStore.fetchTransactions(params);
  } catch (error) {
    console.error('載入交易列表失敗:', error);
    ElMessage.error('載入交易列表失敗');
  }
};

/**
 * Handle search button click
 */
const handleSearch = () => {
  currentPage.value = 1; // Reset to first page
  loadTransactions();
};

/**
 * Handle reset button click
 */
const handleReset = () => {
  filters.value = {
    startDate: '',
    endDate: '',
    cardNum: '',
    transactionType: '',
    minAmount: undefined,
    maxAmount: undefined,
  };
  dateRange.value = null;
  currentPage.value = 1;
  sortBy.value = 'tranProcTs';
  sortDirection.value = 'DESC';
  loadTransactions();
};

/**
 * Handle page change
 */
const handlePageChange = (page: number) => {
  currentPage.value = page;
  loadTransactions();
};

/**
 * Handle page size change
 */
const handleSizeChange = (size: number) => {
  currentPageSize.value = size;
  currentPage.value = 1; // Reset to first page
  loadTransactions();
};

/**
 * Handle sort change
 */
const handleSortChange = ({ prop, order }: { prop: string; order: string | null }) => {
  if (order) {
    sortBy.value = prop;
    sortDirection.value = order === 'ascending' ? 'ASC' : 'DESC';
  } else {
    sortBy.value = 'tranProcTs';
    sortDirection.value = 'DESC';
  }
  loadTransactions();
};

/**
 * Handle create button click
 */
const handleCreate = () => {
  router.push({ name: 'TransactionCreate' });
};

/**
 * Handle view button click
 */
const handleView = (transactionId: string) => {
  router.push({ name: 'TransactionDetail', params: { id: transactionId } });
};

/**
 * Handle export button click
 * Requirements: 3.1
 */
const handleExport = async () => {
  try {
    ElMessage.info('正在準備匯出資料...');
    
    // Generate CSV content
    const headers = ['交易 ID', '交易日期', '卡號', '交易類型', '交易金額', '商家名稱', '交易描述'];
    const rows = transactionStore.transactions.map(t => [
      t.tranId,
      formatDateTime(t.tranDate),
      t.tranCardNum,
      getTransactionTypeLabel(t.tranTypeCd),
      t.tranAmt.toString(),
      t.tranMerchantName || '',
      t.tranDesc || '',
    ]);
    
    const csvContent = [
      headers.join(','),
      ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
    ].join('\n');
    
    // Create and download file
    const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `transactions_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    ElMessage.success('交易資料已成功匯出');
  } catch (error) {
    ElMessage.error('匯出交易資料失敗');
  }
};

// Load transactions on mount
onMounted(() => {
  loadTransactions();
});
</script>

<style scoped>
.transaction-list-view {
  padding: 20px;
}

@media (max-width: 768px) {
  .transaction-list-view {
    padding: 12px;
  }
}

.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .header-content h1 {
    font-size: 20px;
  }
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

@media (max-width: 768px) {
  .filter-form :deep(.el-form-item) {
    margin-right: 0;
    margin-bottom: 12px;
    width: 100%;
  }

  .filter-form :deep(.el-form-item__content) {
    width: 100%;
  }

  .filter-form :deep(.el-input),
  .filter-form :deep(.el-select),
  .filter-form :deep(.el-date-editor) {
    width: 100%;
  }
}

.filter-buttons {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .filter-buttons {
    width: 100%;
  }

  .filter-buttons .el-button {
    flex: 1;
  }
}

.table-card {
  margin-bottom: 20px;
}

/* Mobile List Styles */
.mobile-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.mobile-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  gap: 12px;
  color: var(--el-text-color-secondary);
}

.mobile-loading .el-icon {
  font-size: 32px;
}

.mobile-card {
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
  padding: 16px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.mobile-card:active {
  background-color: var(--el-fill-color-light);
}

.mobile-card-header {
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.mobile-card-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.mobile-card-id {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.mobile-card-date {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.mobile-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mobile-card-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  font-size: 14px;
  gap: 12px;
}

.mobile-card-label {
  color: var(--el-text-color-secondary);
  flex-shrink: 0;
}

.mobile-card-value {
  font-weight: 500;
  color: var(--el-text-color-primary);
  text-align: right;
}

.mobile-card-desc {
  word-break: break-word;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .pagination-container {
    justify-content: center;
  }
}

.amount-positive {
  color: #67c23a;
  font-weight: 600;
}

.amount-negative {
  color: #f56c6c;
  font-weight: 600;
}
</style>
