import { useQuery } from '@/hooks/table';

type DistributionQuery = {
  templateId: string;
  resolutionId: string;
};

type DistributionConfig = {
  templateId: string;
  productId: string;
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
});
