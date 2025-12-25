<template>
  <el-form
    ref="formRef"
    :model="formData"
    :rules="formRules"
    :label-width="isMobile ? '100%' : '140px'"
    :label-position="isMobile ? 'top' : 'right'"
    @submit.prevent="handleSubmit"
  >
    <el-form-item label="帳戶 ID" prop="acctId">
      <el-input
        v-model="formData.acctId"
        placeholder="請輸入 11 位數字帳戶 ID"
        :disabled="mode === 'edit'"
        maxlength="11"
      />
    </el-form-item>

    <el-form-item label="客戶 ID" prop="custId">
      <el-input
        v-model="formData.custId"
        placeholder="請輸入 9 位數字客戶 ID"
        :disabled="mode === 'edit'"
        maxlength="9"
      />
    </el-form-item>

    <el-form-item v-if="mode === 'edit'" label="帳戶狀態" prop="acctActiveStatus">
      <el-radio-group v-model="formData.acctActiveStatus">
        <el-radio label="Y">啟用</el-radio>
        <el-radio label="N">停用</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item label="信用額度" prop="acctCreditLimit">
      <el-input-number
        v-model="formData.acctCreditLimit"
        :min="0"
        :max="999999.99"
        :precision="2"
        :step="100"
        controls-position="right"
        style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="現金信用額度" prop="acctCashCreditLimit">
      <el-input-number
        v-model="formData.acctCashCreditLimit"
        :min="0"
        :max="999999.99"
        :precision="2"
        :step="100"
        controls-position="right"
        style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="開戶日期" prop="acctOpenDate">
      <el-date-picker
        v-model="formData.acctOpenDate"
        type="date"
        placeholder="請選擇開戶日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        :disabled="mode === 'edit'"
        style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="到期日期" prop="acctExpirationDate">
      <el-date-picker
        v-model="formData.acctExpirationDate"
        type="date"
        placeholder="請選擇到期日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="群組 ID" prop="acctGroupId">
      <el-input
        v-model="formData.acctGroupId"
        placeholder="請輸入群組 ID（選填）"
        maxlength="10"
      />
    </el-form-item>

    <el-form-item>
      <div class="form-actions">
        <el-button type="primary" native-type="submit" :loading="loading">
          {{ mode === 'create' ? '建立' : '更新' }}
        </el-button>
        <el-button @click="handleCancel">取消</el-button>
      </div>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { accountSchema, updateAccountSchema } from '@/utils/validation';
import type { Account, CreateAccountRequest, UpdateAccountRequest } from '@/types/api';
import { ZodError } from 'zod';

/**
 * AccountForm Component
 * Reusable form for creating and editing accounts
 * Requirements: 2.3, 10.2, 10.3
 */

interface Props {
  mode: 'create' | 'edit';
  account?: Account | null;
  loading?: boolean;
}

interface Emits {
  (e: 'submit', data: CreateAccountRequest | UpdateAccountRequest): void;
  (e: 'cancel'): void;
}

const props = withDefaults(defineProps<Props>(), {
  account: null,
  loading: false,
});

const emit = defineEmits<Emits>();

const formRef = ref<FormInstance>();

// Mobile detection
const isMobile = computed(() => window.innerWidth < 768);

// Form data
const formData = reactive({
  acctId: '',
  custId: '',
  acctActiveStatus: 'Y' as 'Y' | 'N',
  acctCreditLimit: 0,
  acctCashCreditLimit: 0,
  acctOpenDate: '',
  acctExpirationDate: '',
  acctGroupId: '',
});

// Form validation rules
const formRules: FormRules = {
  acctId: [
    { required: true, message: '請輸入帳戶 ID', trigger: 'blur' },
    { len: 11, message: '帳戶 ID 必須為 11 個字元', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: '帳戶 ID 只能包含數字', trigger: 'blur' },
  ],
  custId: [
    { required: true, message: '請輸入客戶 ID', trigger: 'blur' },
    { len: 9, message: '客戶 ID 必須為 9 個字元', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: '客戶 ID 只能包含數字', trigger: 'blur' },
  ],
  acctCreditLimit: [
    { required: true, message: '請輸入信用額度', trigger: 'blur' },
    { type: 'number', min: 0, message: '信用額度不能為負數', trigger: 'blur' },
    { type: 'number', max: 999999.99, message: '信用額度不能超過 999,999.99', trigger: 'blur' },
  ],
  acctCashCreditLimit: [
    { required: true, message: '請輸入現金信用額度', trigger: 'blur' },
    { type: 'number', min: 0, message: '現金信用額度不能為負數', trigger: 'blur' },
    { type: 'number', max: 999999.99, message: '現金信用額度不能超過 999,999.99', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value > formData.acctCreditLimit) {
          callback(new Error('現金信用額度不能超過總信用額度'));
        } else {
          callback();
        }
      },
      trigger: 'blur',
    },
  ],
  acctOpenDate: [
    { required: true, message: '請選擇開戶日期', trigger: 'change' },
  ],
  acctExpirationDate: [
    { required: true, message: '請選擇到期日期', trigger: 'change' },
    {
      validator: (_rule, value, callback) => {
        if (value && formData.acctOpenDate) {
          const openDate = new Date(formData.acctOpenDate);
          const expirationDate = new Date(value);
          if (expirationDate <= openDate) {
            callback(new Error('到期日期必須晚於開戶日期'));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
  acctGroupId: [
    { max: 10, message: '群組 ID 不能超過 10 個字元', trigger: 'blur' },
  ],
};

/**
 * Initialize form data from account prop
 */
const initializeForm = () => {
  if (props.mode === 'edit' && props.account) {
    formData.acctId = props.account.acctId;
    formData.custId = props.account.customer?.custId || '';
    formData.acctActiveStatus = props.account.acctActiveStatus;
    formData.acctCreditLimit = props.account.acctCreditLimit;
    formData.acctCashCreditLimit = props.account.acctCashCreditLimit;
    formData.acctOpenDate = props.account.acctOpenDate;
    formData.acctExpirationDate = props.account.acctExpirationDate;
    formData.acctGroupId = props.account.acctGroupId || '';
  } else {
    // Set default values for create mode
    formData.acctId = '';
    formData.custId = '';
    formData.acctActiveStatus = 'Y';
    formData.acctCreditLimit = 0;
    formData.acctCashCreditLimit = 0;
    formData.acctOpenDate = '';
    formData.acctExpirationDate = '';
    formData.acctGroupId = '';
  }
};

/**
 * Validate form data using Zod schema
 */
const validateWithZod = (): boolean => {
  try {
    if (props.mode === 'create') {
      accountSchema.parse({
        acctId: formData.acctId,
        custId: formData.custId,
        acctCreditLimit: formData.acctCreditLimit,
        acctCashCreditLimit: formData.acctCashCreditLimit,
        acctOpenDate: formData.acctOpenDate,
        acctExpirationDate: formData.acctExpirationDate,
        acctGroupId: formData.acctGroupId || undefined,
      });
    } else {
      updateAccountSchema.parse({
        acctActiveStatus: formData.acctActiveStatus,
        acctCreditLimit: formData.acctCreditLimit,
        acctCashCreditLimit: formData.acctCashCreditLimit,
        acctExpirationDate: formData.acctExpirationDate,
        acctGroupId: formData.acctGroupId || undefined,
      });
    }
    return true;
  } catch (error) {
    if (error instanceof ZodError) {
      error.errors.forEach((err) => {
        ElMessage.error(`${err.path.join('.')}: ${err.message}`);
      });
    }
    return false;
  }
};

/**
 * Handle form submission
 */
const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    // Validate with Element Plus
    await formRef.value.validate();

    // Additional validation with Zod
    if (!validateWithZod()) {
      return;
    }

    // Prepare data based on mode
    if (props.mode === 'create') {
      const data: CreateAccountRequest = {
        acctId: formData.acctId,
        custId: formData.custId,
        acctCreditLimit: formData.acctCreditLimit,
        acctCashCreditLimit: formData.acctCashCreditLimit,
        acctOpenDate: formData.acctOpenDate,
        acctExpirationDate: formData.acctExpirationDate,
        acctGroupId: formData.acctGroupId || undefined,
      };
      emit('submit', data);
    } else {
      const data: UpdateAccountRequest = {
        acctActiveStatus: formData.acctActiveStatus,
        acctCreditLimit: formData.acctCreditLimit,
        acctCashCreditLimit: formData.acctCashCreditLimit,
        acctExpirationDate: formData.acctExpirationDate,
        acctGroupId: formData.acctGroupId || undefined,
      };
      emit('submit', data);
    }
  } catch (error) {
    ElMessage.error('表單驗證失敗，請檢查輸入');
  }
};

/**
 * Handle cancel button click
 */
const handleCancel = () => {
  emit('cancel');
};

/**
 * Reset form
 */
const resetForm = () => {
  formRef.value?.resetFields();
  initializeForm();
};

// Watch for account prop changes
watch(
  () => props.account,
  () => {
    initializeForm();
  },
  { deep: true }
);

// Initialize form on mount
onMounted(() => {
  initializeForm();
});

// Expose methods for parent component
defineExpose({
  resetForm,
});
</script>

<style scoped>
.el-form {
  max-width: 600px;
}

@media (max-width: 768px) {
  .el-form {
    max-width: 100%;
  }
}

.form-actions {
  display: flex;
  gap: 12px;
}

@media (max-width: 768px) {
  .form-actions {
    width: 100%;
  }

  .form-actions .el-button {
    flex: 1;
  }
}
</style>
