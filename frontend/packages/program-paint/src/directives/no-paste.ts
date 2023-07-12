import { allowPaste } from "@/data/bus/stage";
import { App, nextTick } from "vue";
export let noPaste = (app: App) => {
  app.directive("noPaste", {
    created(el: HTMLElement) {
      nextTick(() => {
        const focus = () => {
          allowPaste.value = false;
        };
        const blur = () => {
          allowPaste.value = true;
        };
        el.addEventListener("focus", focus);
        el.addEventListener("blur", blur);
      });
    },
  });
};
