<template>
  <el-form
    ref="formRef"
    :model="formData"
    :rules="formRules"
    label-width="140px"
    label-position="right"
    @submit.prevent="handleSubmit"
  >
    <el-form-item label="交易類型" prop="tranTypeCd">
      <el-select
        v-model="formData.tranTypeCd"
        placeholder="請選擇交易類型"
        style="width: 100%"
      >
        <el-option label="購買 (01)" value="01" />
        <el-option label="退款 (02)" value="02" />
        <el-option label="提現 (03)" value="03" />
        <el-option label="轉帳 (04)" value="04" />
      </el-select>
    </el-form-item>

    <el-form-item label="交易金額" prop="tranAmt">
      <el-input-number
        v-model="formData.tranAmt"
        :min="0.01"
        :max="999999.99"
        :precision="2"
        :step="0.01"
        controls-position="right"
        style="width: 100%"
      />
    </el-form-item>

    <el-form-item label="卡號" prop="tranCardNum">
      <el-input
        v-model="formData.tranCardNum"
        placeholder="請輸入 16 位數字卡號"
        maxlength="16"
      />
    </el-form-item>

    <el-form-item label="交易類別代碼" prop="tranCatCd">
      <el-input
        v-model="formData.tranCatCd"
        placeholder="請輸入 4 位交易類別代碼（選填）"
        maxlength="4"
      />
    </el-form-item>

    <el-form-item label="交易來源" prop="tranSource">
      <el-input
        v-model="formData.tranSource"
        placeholder="請輸入交易來源（選填）"
        maxlength="10"
      />
    </el-form-item>

    <el-form-item label="交易描述" prop="tranDesc">
      <el-input
        v-model="formData.tranDesc"
        type="textarea"
        :rows="3"
        placeholder="請輸入交易描述（選填）"
        maxlength="100"
        show-word-limit
      />
    </el-form-item>

    <el-divider content-position="left">商家資訊（選填）</el-divider>

    <el-form-item label="商家 ID" prop="tranMerchantId">
      <el-input
        v-model="formData.tranMerchantId"
        placeholder="請輸入 9 位商家 ID"
        maxlength="9"
      />
    </el-form-item>

    <el-form-item label="商家名稱" prop="tranMerchantName">
      <el-input
        v-model="formData.tranMerchantName"
        placeholder="請輸入商家名稱"
        maxlength="50"
      />
    </el-form-item>

    <el-form-item label="商家城市" prop="tranMerchantCity">
      <el-input
        v-model="formData.tranMerchantCity"
        placeholder="請輸入商家城市"
        maxlength="50"
      />
    </el-form-item>

    <el-form-item label="商家郵遞區號" prop="tranMerchantZip">
      <el-input
        v-model="formData.tranMerchantZip"
        placeholder="請輸入商家郵遞區號"
        maxlength="10"
      />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" native-type="submit" :loading="loading">
        建立交易
      </el-button>
      <el-button @click="handleCancel">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { transactionSchema } from '@/utils/validation';
import type { CreateTransactionRequest } from '@/types/api';
import { ZodError } from 'zod';

/**
 * TransactionForm Component
 * Form for creating new transactions
 * Requirements: 3.3
 */

interface Props {
  loading?: boolean;
}

interface Emits {
  (e: 'submit', data: CreateTransactionRequest): void;
  (e: 'cancel'): void;
}

withDefaults(defineProps<Props>(), {
  loading: false,
});

const emit = defineEmits<Emits>();

const formRef = ref<FormInstance>();

// Form data
const formData = reactive({
  tranTypeCd: '',
  tranCatCd: '',
  tranSource: '',
  tranDesc: '',
  tranAmt: 0,
  tranCardNum: '',
  tranMerchantId: '',
  tranMerchantName: '',
  tranMerchantCity: '',
  tranMerchantZip: '',
});

// Form validation rules
const formRules: FormRules = {
  tranTypeCd: [
    { required: true, message: '請選擇交易類型', trigger: 'change' },
    { len: 2, message: '交易類型代碼必須為 2 個字元', trigger: 'blur' },
  ],
  tranCatCd: [
    { len: 4, message: '交易類別代碼必須為 4 個字元', trigger: 'blur' },
    { pattern: /^[A-Z0-9]*$/, message: '交易類別代碼只能包含大寫字母和數字', trigger: 'blur' },
  ],
  tranSource: [
    { max: 10, message: '交易來源不能超過 10 個字元', trigger: 'blur' },
  ],
  tranDesc: [
    { max: 100, message: '交易描述不能超過 100 個字元', trigger: 'blur' },
  ],
  tranAmt: [
    { required: true, message: '請輸入交易金額', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '交易金額必須大於 0', trigger: 'blur' },
    { type: 'number', max: 999999.99, message: '交易金額不能超過 999,999.99', trigger: 'blur' },
  ],
  tranCardNum: [
    { required: true, message: '請輸入卡號', trigger: 'blur' },
    { len: 16, message: '卡號必須為 16 位數字', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: '卡號只能包含數字', trigger: 'blur' },
  ],
  tranMerchantId: [
    { len: 9, message: '商家 ID 必須為 9 個字元', trigger: 'blur' },
    { pattern: /^[A-Z0-9]*$/, message: '商家 ID 只能包含大寫字母和數字', trigger: 'blur' },
  ],
  tranMerchantName: [
    { max: 50, message: '商家名稱不能超過 50 個字元', trigger: 'blur' },
  ],
  tranMerchantCity: [
    { max: 50, message: '商家城市不能超過 50 個字元', trigger: 'blur' },
  ],
  tranMerchantZip: [
    { max: 10, message: '商家郵遞區號不能超過 10 個字元', trigger: 'blur' },
  ],
};

/**
 * Initialize form data with default values
 */
const initializeForm = () => {
  formData.tranTypeCd = '';
  formData.tranCatCd = '';
  formData.tranSource = '';
  formData.tranDesc = '';
  formData.tranAmt = 0;
  formData.tranCardNum = '';
  formData.tranMerchantId = '';
  formData.tranMerchantName = '';
  formData.tranMerchantCity = '';
  formData.tranMerchantZip = '';
};

/**
 * Validate form data using Zod schema
 * Requirements: 10.3
 */
const validateWithZod = (): boolean => {
  try {
    transactionSchema.parse({
      tranTypeCd: formData.tranTypeCd,
      tranCatCd: formData.tranCatCd || undefined,
      tranSource: formData.tranSource || undefined,
      tranDesc: formData.tranDesc || undefined,
      tranAmt: formData.tranAmt,
      tranCardNum: formData.tranCardNum,
      tranMerchantId: formData.tranMerchantId || undefined,
      tranMerchantName: formData.tranMerchantName || undefined,
      tranMerchantCity: formData.tranMerchantCity || undefined,
      tranMerchantZip: formData.tranMerchantZip || undefined,
    });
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
 * Requirements: 3.3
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

    // Prepare data
    const data: CreateTransactionRequest = {
      tranTypeCd: formData.tranTypeCd,
      tranCatCd: formData.tranCatCd || undefined,
      tranSource: formData.tranSource || undefined,
      tranDesc: formData.tranDesc || undefined,
      tranAmt: formData.tranAmt,
      tranCardNum: formData.tranCardNum,
      tranMerchantId: formData.tranMerchantId || undefined,
      tranMerchantName: formData.tranMerchantName || undefined,
      tranMerchantCity: formData.tranMerchantCity || undefined,
      tranMerchantZip: formData.tranMerchantZip || undefined,
    };

    emit('submit', data);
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

.el-divider {
  margin: 24px 0;
}
</style>
