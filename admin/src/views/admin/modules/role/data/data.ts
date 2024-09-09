import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery();
export const table = useTable({
  rowKey: 'roleId',
  moduleName: 'role',
});
export const menuRoleTree = ref();
export const roleSelectedKeys = ref();
