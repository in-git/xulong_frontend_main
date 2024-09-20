import type { FrontendConfig } from './types';

export const form = ref<FrontendConfig>({
  host: '',
  port: '',
  lang: '',
  path: '',
  mode: 'production',
  name: '',
});
