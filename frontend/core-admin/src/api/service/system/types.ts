export type navItem = {
  alwaysShow: boolean;
  children: any[];
  component: string;
  hidden: boolean;
  meta: {
    title: string;
    icon: string;
    noCache: boolean;
    link: string;
  };
  name: string;
  path: string;
  redirect: string;
  params?: any;
};

interface Meta {
  title: string;
  icon: string;
  path: string;
  noCache: boolean;
  link: string;
}
export interface Routers {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  children: Routers[];
  meta: Meta;
  name?: string;
}
