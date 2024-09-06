import type { PageForm } from '@/api/modules/auth/store';

export const pageForm = ref<PageForm>({
  title: '',
  logo: '',
  theme: 'dark',
});
