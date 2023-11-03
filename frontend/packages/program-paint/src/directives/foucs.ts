import { App, nextTick } from 'vue';

// eslint-disable-next-line import/prefer-default-export
export const focus = (app: App) => {
  app.directive('focus', {
    created(el: HTMLElement) {
      nextTick(() => {
        el.focus();
      });
    },
  });
};
