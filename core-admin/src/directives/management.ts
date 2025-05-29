import { userStore } from "@/store/modules/user/user";
import { App } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const management = (app: App) => {
  app.directive("management", {
    beforeMount(el: HTMLElement) {
      const info = userStore();
      console.log(info.manager);

      if (info.manager !== "Y") {
        el.style.display = "none";
      }
    }
  });
};
