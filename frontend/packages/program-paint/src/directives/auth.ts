import { App, nextTick } from "vue";
export let auth = (app: App) => {
  app.directive("auth", {
    beforeMount(el: HTMLElement,config) {
        if(!config.value.admin){
            el.style.display='none'
        }
    },
  });
};
