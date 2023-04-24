import { setLang } from "@/i18n";
import { getLanguage } from "@/store/modules/system/system.utils";
import { TableColumnData } from "@arco-design/web-vue";
import { ref } from "vue";
import { computed, watch } from "vue";

/**
 * todo:
 *
 * */
export default function translate(module: string): any {
  return computed(() => {
    const lang = getLanguage();
    console.log(lang);

    if (!lang.message) {
      const { message, local } = getLanguage();
      if (message) {
        setLang(local);
      } else {
        setLang("zh");
      }
    }
    return getLanguage().message[module];
  });
}
export function useTranslateTable(
  module: string,
  columns: Array<TableColumnData>
) {
  const t = translate(module);
  const _columns_ = ref();
  watch(
    t,
    () => {
      _columns_.value = columns.map((item): TableColumnData => {
        const title = t.value[item.title as string];
        return {
          fixed: "left",
          ellipsis: true,
          tooltip: true,
          align: "center",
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
