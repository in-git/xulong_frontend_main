import type { Station } from '@/api/modules/esl/station';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<Station>();
export const table = useTable({
  rowKey: 'stationId',
  moduleName: 'station',
});
