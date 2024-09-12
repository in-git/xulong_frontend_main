import type { Library } from '@/api/modules/data/library';
import type { Media } from '@/api/modules/lcd/lcd-device';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<Media>();
export const table = useTable({
  rowKey: 'mediaId',
  moduleName: 'lcd-device',
});
