import { App } from 'vue';

// eslint-disable-next-line import/prefer-default-export
export const auth = (app: App) => {
  app.directive('auth', {
    beforeMount(el: HTMLElement, config) {
      console.log(config.value.admin);

      if (!config.value.admin) {
        el.style.display = 'none';
      }
    },
  });
};
