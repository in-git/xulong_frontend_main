import translate from "@/hook/useTranslate";

const td = translate("菜单");
// eslint-disable-next-line import/prefer-default-export
export function buildTree(data: Array<any>, parentId = "0") {
  const result = [];
  // eslint-disable-next-line no-restricted-syntax
  for (const item of data) {
    if (item.parentId === parentId) {
      // item.menuName
      item.menuName = `${td.value[item.menuName] || item.menuName}`;
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        item.children = [];
      }
      result.push(item);
    }
  }
  return result;
}
