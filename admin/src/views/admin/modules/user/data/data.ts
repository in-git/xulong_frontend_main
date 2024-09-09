import type { UserProfile } from '@/api/modules/user/types';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<UserProfile>();
export const table = useTable({
  rowKey: 'userId',
  moduleName: 'user',
});
