interface RouterHistory {
  title: string;
  path: string;
  name: string;
  closeable: boolean;
}
export const routerHistory = ref<RouterHistory[]>([
  {
    title: 'Home',
    path: '/layout',
    name: 'home',
    closeable: false,
  },
]);
