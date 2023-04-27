import translate from "./useTranslate";

export default function translateText(text: string) {
  const t = translate("公共模块");
  return t[text];
}
