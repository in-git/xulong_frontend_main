import type { SystemRole } from '@/api/modules/auth/roles';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<SystemRole>();
export const table = useTable({
  rowKey: 'roleId',
  moduleName: 'role',
});
export const menuRoleTree = ref();
export const roleSelectedKeys = ref<any>();
