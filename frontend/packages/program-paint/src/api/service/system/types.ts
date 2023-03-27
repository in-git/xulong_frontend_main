export type navItem = {
    alwaysShow: boolean;
    children: any[];
    component: string;
    hidden: boolean;
    meta: {
      title: string;
      icon: string;
      noCache: boolean;
    };
    name: string;
    path: string;
    redirect: string;
  };