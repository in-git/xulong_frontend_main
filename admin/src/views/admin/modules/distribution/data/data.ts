import type { Goods } from '@/api/modules/data/goods';
import type { ITag } from '@/api/modules/esl/priceTag';
import type { ITemplate } from '@/api/modules/esl/template';
import { useQuery } from '@/hooks/table';

type DistributionQuery = {
  templateId: string;
  resolutionId: string;
};

type DistributionConfig = {
  templateId: string;
};
export const distributionQuery = useQuery<DistributionQuery>({
  templateId: '',
  resolutionId: '',
});
export const distributionConfig = ref<DistributionConfig>({
  templateId: '',
});
