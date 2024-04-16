import { ref } from "vue";

interface Meta {
  title: string;
  icon: string;
  noCache: boolean;
}

export interface Routers {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  children: Routers[];
  meta: Meta;
}

// eslint-disable-next-line import/prefer-default-export
export const breadcrumbItems = ref<Routers[]>([]);
export function findRouterByPath(
  path: string,
  routers: Routers[],
  parents: Routers[] = []
): Routers[] | null {
  // eslint-disable-next-line no-restricted-syntax
  for (const router of routers) {
    // 如果当前路由项的路径与目标路径匹配，则返回包含当前项及其父级的数组
    if (router.path === path) {
      return [...parents, router];
    }

    // 如果当前路由项有子项，则递归调用该函数查找
    if (router.children && router.children.length > 0) {
      const found = findRouterByPath(path, router.children, [...parents, router]);
      if (found) {
        return found;
      }
    }
  }

  // 如果未找到匹配项，则返回 null
  return null;
}
