import type { LabeledValue } from 'ant-design-vue/es/select';

export const currentScreen = ref<LabeledValue>({
  label: 'a',
  value: '',
});

export const screenList = ref<LabeledValue[]>([currentScreen.value]);
