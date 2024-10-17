import { getUserInfo } from "@/store/modules/user/utils";
import { type App } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const auth = (app: App) => {
  app.directive("auth", {
    beforeMount(el: HTMLElement) {
      const isAdmin = getUserInfo();
      if (isAdmin && !isAdmin.admin) {
        el.style.display = "none";
      }
    }
  });
};
