import router from '@/router';
import { isObjectEqual } from '@/utils/data/object';

export interface RouterHistory {
  title: string;
  path: string;
  name: string;
  closeable: boolean;
  icon?: any;
}

export const currentTab = ref<string>('Welcome');
export const routerHistory = ref<RouterHistory[]>([
  {
    title: 'Welcome',
    path: '/layout',
    name: 'welcome',
    closeable: false,
  },
]);
export const createRouterHistory = (history: RouterHistory) => {
  const isExist = routerHistory.value.find(e => {
    if (isObjectEqual(e, history)) {
      return true;
    } else {
      return false;
    }
  });
  if (!isExist) {
    routerHistory.value.push(history);
  }
  currentTab.value = history.name;
  router.push({
    name: history.name,
  });
};
