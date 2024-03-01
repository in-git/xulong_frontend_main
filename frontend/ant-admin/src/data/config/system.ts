import * as Icons from '@ant-design/icons-vue';
export const getIcon = (name: string) => {
  return (Icons as any)[name];
};
