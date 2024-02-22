import { navItem } from '@/api/service/system/types';
import { ref } from 'vue';

// eslint-disable-next-line import/prefer-default-export
export const currentNavigation = ref<navItem>({
  alwaysShow: true,
  children: [],
  component: '',
  hidden: false,
  meta: {
    title: '首页',
    icon: '',
    noCache: false,
  },
  name: '',
  path: '',
  redirect: '',
  params: undefined,
});
