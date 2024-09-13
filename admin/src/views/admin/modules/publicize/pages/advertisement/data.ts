import type { StepProps } from 'ant-design-vue';
import SelectMaterial from './SelectMaterial.vue';

export const currentStep = ref(0);
export const stepItems: StepProps[] = [
  {
    title: '素材选择',
    description: '选择素材，已经配置基础信息',
  },
  {
    title: '设备选择',
    description: '将素材配置到目标设备上',
  },
  {
    title: '时间选择',
    description: '选择投放时间',
  },
];
