import type { ResolutionModel } from '@/api/modules/esl/model';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<ResolutionModel>();
export const table = useTable<ResolutionModel>({
  rowKey: 'id',
  moduleName: 'model',
});
