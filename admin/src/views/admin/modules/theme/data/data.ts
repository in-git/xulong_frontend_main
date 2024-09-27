import type { LcdTheme } from '@/api/modules/lcd/theme';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);
export const displayCanvas = ref(false);

export const query = useQuery<LcdTheme>();
export const table = useTable<LcdTheme>({
  rowKey: 'themeId',
  moduleName: 'theme',
});
