import { userStore } from "@/store/modules/user/user";
import { App } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const auth = (app: App) => {
  app.directive("auth", {
    beforeMount(el: HTMLElement) {
      const user = userStore();
      if (!user.user.admin) {
        el.style.display = "none";
      }
    }
  });
};
