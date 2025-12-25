<template>
  <div class="transaction-detail-view">
    <el-card class="header-card">
      <div class="header-content">
        <h1>交易詳情</h1>
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
      </div>
    </el-card>

    <el-card v-loading="transactionStore.loading" class="detail-card">
      <template v-if="transaction">
        <div class="detail-section">
          <h2>基本資訊</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="交易 ID">
              {{ transaction.tranId }}
            </el-descriptions-item>
            <el-descriptions-item label="交易類型">
              <el-tag :type="getTransactionTypeTagType(transaction.tranTypeCd)">
                {{ getTransactionTypeLabel(transaction.tranTypeCd) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="交易金額">
              <span :class="getAmountClass(transaction.tranTypeCd)" class="amount-large">
                {{ formatCurrency(transaction.tranAmt) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="交易類別代碼">
              {{ transaction.tranCatCd || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="交易來源">
              {{ transaction.tranSource || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="交易描述" :span="2">
              {{ transaction.tranDesc || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h2>卡片資訊</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="卡號">
              {{ maskCardNumber(transaction.tranCardNum) }}
            </el-descriptions-item>
            <el-descriptions-item label="完整卡號">
              <el-text type="info" size="small">
                {{ transaction.tranCardNum }}
              </el-text>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h2>商家資訊</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="商家 ID">
              {{ transaction.tranMerchantId || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="商家名稱">
              {{ transaction.tranMerchantName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="商家城市">
              {{ transaction.tranMerchantCity || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="商家郵遞區號">
              {{ transaction.tranMerchantZip || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h2>時間資訊</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="交易日期">
              <el-icon><Clock /></el-icon>
              {{ formatDateTime(transaction.tranDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="原始時間戳記">
              {{ transaction.tranOrigTs ? formatDateTime(transaction.tranOrigTs) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="處理時間戳記">
              {{ transaction.tranProcTs ? formatDateTime(transaction.tranProcTs) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="處理時長">
              {{ calculateProcessingTime(transaction.tranOrigTs, transaction.tranProcTs) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-if="relatedAccount" class="detail-section">
          <h2>相關帳戶資訊</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="帳戶 ID">
              <el-link type="primary" @click="handleViewAccount(relatedAccount.acctId)">
                {{ relatedAccount.acctId }}
              </el-link>
            </el-descriptions-item>
            <el-descriptions-item label="帳戶狀態">
              <el-tag :type="relatedAccount.acctActiveStatus === 'Y' ? 'success' : 'danger'">
                {{ relatedAccount.acctActiveStatus === 'Y' ? '啟用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="當前餘額">
              {{ formatCurrency(relatedAccount.acctCurrBal) }}
            </el-descriptions-item>
            <el-descriptions-item label="信用額度">
              {{ formatCurrency(relatedAccount.acctCreditLimit) }}
            </el-descriptions-item>
            <el-descriptions-item label="客戶姓名" :span="2">
              <span v-if="relatedAccount.customer">
                {{ relatedAccount.customer.custFirstName }} {{ relatedAccount.customer.custLastName }}
              </span>
              <span v-else>-</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-else-if="loadingAccount" class="detail-section">
          <h2>相關帳戶資訊</h2>
          <el-skeleton :rows="3" animated />
        </div>
      </template>

      <el-empty v-else-if="!transactionStore.loading" description="找不到交易資料" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { ArrowLeft, Clock } from '@element-plus/icons-vue';
import { useTransactionStore } from '@/stores/useTransactionStore';
import { useAccountStore } from '@/stores/useAccountStore';
import type { Account } from '@/types/api';

const router = useRouter();
const route = useRoute();
const transactionStore = useTransactionStore();
const accountStore = useAccountStore();

const transactionId = route.params.id as string;
const relatedAccount = ref<Account | null>(null);
const loadingAccount = ref(false);

// Computed property for current transaction
const transaction = computed(() => transactionStore.currentTransaction);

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
    hour12: false,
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
 * Get transaction type tag type
 */
const getTransactionTypeTagType = (typeCode: string): string => {
  const tagTypes: Record<string, string> = {
    '01': 'danger',
    '02': 'success',
    '03': 'warning',
    '04': 'info',
  };
  return tagTypes[typeCode] || '';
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
 * Calculate processing time between original and processed timestamps
 */
const calculateProcessingTime = (origTs?: string, procTs?: string): string => {
  if (!origTs || !procTs) return '-';
  
  const orig = new Date(origTs);
  const proc = new Date(procTs);
  const diffMs = proc.getTime() - orig.getTime();
  
  if (diffMs < 0) return '-';
  
  const seconds = Math.floor(diffMs / 1000);
  const minutes = Math.floor(seconds / 60);
  const hours = Math.floor(minutes / 60);
  
  if (hours > 0) {
    return `${hours} 小時 ${minutes % 60} 分鐘`;
  } else if (minutes > 0) {
    return `${minutes} 分鐘 ${seconds % 60} 秒`;
  } else {
    return `${seconds} 秒`;
  }
};

/**
 * Load transaction details
 * Requirements: 3.1
 */
const loadTransaction = async () => {
  try {
    await transactionStore.fetchTransactionById(transactionId);
    
    // Load related account information if we have the card number
    if (transaction.value?.tranCardNum) {
      await loadRelatedAccount(transaction.value.tranCardNum);
    }
  } catch (error) {
    ElMessage.error('載入交易詳情失敗');
  }
};

/**
 * Load related account information by card number
 * Requirements: 3.1
 */
const loadRelatedAccount = async (cardNum: string) => {
  loadingAccount.value = true;
  try {
    // Fetch accounts and find the one with matching card
    await accountStore.fetchAccounts({ pageSize: 100 });
    
    // Find account with matching card number
    const account = accountStore.accounts.find(acc => 
      acc.cards?.some(card => card.cardNum === cardNum)
    );
    
    if (account) {
      // Fetch full account details
      await accountStore.fetchAccountById(account.acctId);
      relatedAccount.value = accountStore.currentAccount;
    }
  } catch (error) {
    console.error('Failed to load related account:', error);
    // Don't show error message as this is optional information
  } finally {
    loadingAccount.value = false;
  }
};

/**
 * Handle back button click
 */
const handleBack = () => {
  router.push({ name: 'TransactionList' });
};

/**
 * Handle view account link click
 */
const handleViewAccount = (accountId: string) => {
  router.push({ name: 'AccountDetail', params: { id: accountId } });
};

// Load transaction on mount
onMounted(() => {
  loadTransaction();
});
</script>

<style scoped>
.transaction-detail-view {
  padding: 20px;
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

.detail-card {
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 30px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.detail-section h2 {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  border-bottom: 2px solid #409eff;
  padding-bottom: 8px;
}

.amount-large {
  font-size: 20px;
  font-weight: 700;
}

.amount-positive {
  color: #67c23a;
}

.amount-negative {
  color: #f56c6c;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
}
</style>
