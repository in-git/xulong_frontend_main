import { setLang } from "@/i18n";
import { getLanguage } from "@/store/modules/system/system.utils";
import { TableColumnData } from "@arco-design/web-vue";
import { computed, ref, Ref, watch } from "vue";

const mode = import.meta.env.VITE_LANG;
export default function translate(module: string): Ref<any> {
  return computed(() => {
    const lang = getLanguage();
    if (!lang.value.message) {
      const { message, local } = lang.value;
      if (message) {
        setLang(local);
      } else {
        setLang(mode);
      }
    }
    if (!lang.value.message) {
      return {};
    }
    return lang.value.message[module];
  });
}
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
