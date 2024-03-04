import * as Icons from '@ant-design/icons-vue';
export const getIcon = (name: string): any => {
  const icons = Icons as any;
  let target = undefined;
  Object.values(icons).forEach((e: any) => {
    if (e.name === name) {
      target = e;
      return target;
    }
  });

  return target;
};
