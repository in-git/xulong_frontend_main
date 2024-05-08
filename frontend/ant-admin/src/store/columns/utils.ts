import type { SystemModule } from '../page/types';
import useColumnsStore from './columns';

export const columnsStore = () => {
  return useColumnsStore();
};
export const findColumnByName = (moduleName: SystemModule) => {
  const columnStore = useColumnsStore();
  return columnStore.$state.data.find(e => {
    if (e.key === moduleName) {
      return e;
    }
  });
};
