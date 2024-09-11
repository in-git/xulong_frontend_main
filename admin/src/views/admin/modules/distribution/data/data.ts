import { useQuery } from '@/hooks/table';
import type { StepProps } from 'ant-design-vue';

type DistributionQuery = {
  templateId: string;
  resolutionId: string;
};

type DistributionConfig = {
  templateId: string;
  productId: string;
  stationId: string;
  tagId: string;
};

export const distributionQuery = useQuery<DistributionQuery>({
  templateId: '',
  resolutionId: '',
});

export const distributionConfig = ref<DistributionConfig>({
  templateId: '',
  productId: '',
  tagId: '',
  stationId: '',
});

export const currentStep = ref(-1);
export const distributionSteps = ref<StepProps[]>([
  {
    title: '选择商品',
    description: '请选择商品',
  },
  {
    title: '选择标签',
    description: '请选择标签',
  },
  {
    title: '选择模板',
    description: '请选择模板',
  },
]);

interface DistributionStep {
  index: 0 | 1 | 2;
  id: string;
  key: 'templateId' | 'productId' | 'tagId';
}

export const setDistributionStep = (step: DistributionStep) => {
  if (step.id) {
    distributionSteps.value[step.index].status = 'finish';
    distributionSteps.value[step.index].description = step.id;
    distributionConfig.value[step.key] = step.id;
  }
};
