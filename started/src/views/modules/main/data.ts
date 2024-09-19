import type { FrontendConfig } from './types';

export const form = ref<FrontendConfig>({
  host: '',
  port: '',
  server: '',
  lang: '',
  filePosition: '',
  mode: 'production',
});
