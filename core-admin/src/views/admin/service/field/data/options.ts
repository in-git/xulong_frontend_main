import translate from "@/hook/useTranslate";

const t = translate("商品字段");
// eslint-disable-next-line import/prefer-default-export
export const filedOptions = [
  {
    label: t.value["文本"],
    value: "0"
  },
  {
    label: t.value["数字"],
    value: "1"
  }
];
