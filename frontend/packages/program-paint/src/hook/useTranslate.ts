import { setLang } from "@/i18n";
import { getLanguage } from "@/store/modules/system/system.utils";
import { TableColumnData } from "@arco-design/web-vue";
import { ref } from "vue";
import { computed, watch } from "vue";

export default function translate(module: string): any {
  return computed(() => {
    const lang = getLanguage();
    if (!lang.value.message) {
      const { message, local } = lang.value;
      if (message) {
        setLang(local);
      } else {
        setLang("zh");
      }
    }
    return lang.value.message[module];
  });
}
export function useTranslateTable(
  module: string,
  columns: Array<any>
) {
  const t = translate(module);
  const _columns_ = ref();
  watch(
    t,
    () => {
      _columns_.value = columns.map((item): TableColumnData => {
        const title = t.value[item.title as string];
        return {
          ellipsis: true,
          tooltip: true,
          align: "center",
          // width:100,
          ...item,
          dataIndex: item.dataIndex,
          slotName: item.dataIndex,
          title,

        };
      });
    },
    { immediate: true }
  );
  return _columns_;
}
