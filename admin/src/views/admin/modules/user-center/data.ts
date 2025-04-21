import type { PageForm } from '@/api/modules/auth/store';
import { SYS_THEME } from '@/enum/system';

export const pageForm = ref<PageForm>({
  title: '',
  logo: '',
  theme: SYS_THEME.LIGHT,
});
