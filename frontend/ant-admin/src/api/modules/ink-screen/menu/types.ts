export interface UserRouters {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  children: UserRouters[];
  name?: string;
  meta?: Meta;
}

interface Meta {
  title: string;
  icon: string;
  noCache: boolean;
}
