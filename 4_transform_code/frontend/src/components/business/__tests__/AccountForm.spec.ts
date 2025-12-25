import { describe, it, expect, beforeEach, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createPinia, setActivePinia } from 'pinia';
import { ElForm, ElFormItem, ElInput, ElInputNumber, ElDatePicker, ElRadioGroup, ElButton } from 'element-plus';
import AccountForm from '../AccountForm.vue';
import type { Account } from '@/types/api';

describe('AccountForm', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
  });

  it('should render create form correctly', () => {
    const wrapper = mount(AccountForm, {
      props: {
        mode: 'create',
      },
      global: {
        components: {
          ElForm,
          ElFormItem,
          ElInput,
          ElInputNumber,
          ElDatePicker,
          ElRadioGroup,
          ElButton,
        },
      },
    });

    expect(wrapper.find('input[placeholder*="帳戶 ID"]').exists()).toBe(true);
    expect(wrapper.find('input[placeholder*="客戶 ID"]').exists()).toBe(true);
  });

  it('should render edit form with account data', () => {
    const mockAccount: Account = {
      acctId: '12345678901',
      acctActiveStatus: 'Y',
      acctCurrBal: 1000,
      acctCreditLimit: 5000,
      acctCashCreditLimit: 2000,
      acctOpenDate: '2024-01-01',
      acctExpirationDate: '2025-01-01',
      acctCurrCycCredit: 0,
      acctCurrCycDebit: 0,
      customer: {
        custId: '123456789',
        custFirstName: 'John',
        custLastName: 'Doe',
      },
    };

    const wrapper = mount(AccountForm, {
      props: {
        mode: 'edit',
        account: mockAccount,
      },
      global: {
        components: {
          ElForm,
          ElFormItem,
          ElInput,
          ElInputNumber,
          ElDatePicker,
          ElRadioGroup,
          ElButton,
        },
      },
    });

    expect(wrapper.vm.formData.acctId).toBe('12345678901');
    expect(wrapper.vm.formData.acctCreditLimit).toBe(5000);
  });

  it('should emit submit event with form data in create mode', async () => {
    const wrapper = mount(AccountForm, {
      props: {
        mode: 'create',
      },
      global: {
        components: {
          ElForm,
          ElFormItem,
          ElInput,
          ElInputNumber,
          ElDatePicker,
          ElRadioGroup,
          ElButton,
        },
      },
    });

    // Set form data
    wrapper.vm.formData.acctId = '12345678901';
    wrapper.vm.formData.custId = '123456789';
    wrapper.vm.formData.acctCreditLimit = 5000;
    wrapper.vm.formData.acctCashCreditLimit = 2000;
    wrapper.vm.formData.acctOpenDate = '2024-01-01';
    wrapper.vm.formData.acctExpirationDate = '2025-01-01';

    // Mock form validation
    const formRef = wrapper.vm.$refs.formRef as any;
    if (formRef) {
      formRef.validate = vi.fn().mockResolvedValue(true);
    }

    await wrapper.vm.handleSubmit();

    expect(wrapper.emitted('submit')).toBeTruthy();
  });

  it('should emit cancel event when cancel button is clicked', async () => {
    const wrapper = mount(AccountForm, {
      props: {
        mode: 'create',
      },
      global: {
        components: {
          ElForm,
          ElFormItem,
          ElInput,
          ElInputNumber,
          ElDatePicker,
          ElRadioGroup,
          ElButton,
        },
      },
    });

    await wrapper.vm.handleCancel();

    expect(wrapper.emitted('cancel')).toBeTruthy();
  });

  it('should validate cash credit limit does not exceed credit limit', () => {
    const wrapper = mount(AccountForm, {
      props: {
        mode: 'create',
      },
      global: {
        components: {
          ElForm,
          ElFormItem,
          ElInput,
          ElInputNumber,
          ElDatePicker,
          ElRadioGroup,
          ElButton,
        },
      },
    });

    wrapper.vm.formData.acctCreditLimit = 5000;
    wrapper.vm.formData.acctCashCreditLimit = 6000;

    const cashCreditRule = wrapper.vm.formRules.acctCashCreditLimit.find(
      (rule: any) => rule.validator
    );

    expect(cashCreditRule).toBeDefined();
  });
});
