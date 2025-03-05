import { msgData, setLang } from "@/i18n";
import { useLanguageStore } from "@/store/modules/lang/lang";

import { TableColumnData } from "@arco-design/web-vue";

const mode = import.meta.env.VITE_LANG;
export const translate = (moduleName: string): Ref<any> => {
  return computed(() => {
    if (!msgData.value) {
      return null;
    }
    return msgData.value[moduleName];
  });
};
export function useTranslateTable(module: string, columns: Array<any>) {
  const t = translate(module);
  const columnsRef = ref();
  watch(
    t,
    () => {
      columnsRef.value = columns.map((item): TableColumnData => {
        const title = t.value[item.title as string];
        return {
          ellipsis: true,
          tooltip: true,
          align: "center",
          // width:100,
          ...item,
          dataIndex: item.dataIndex,
          slotName: item.dataIndex,
          title
        };
      });
    },
    { immediate: true }
  );
  return columnsRef;
}
