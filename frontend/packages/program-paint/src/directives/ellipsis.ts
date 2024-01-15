import { App } from 'vue';

// eslint-disable-next-line import/prefer-default-export
export const ellipsis = (app: App) => {
  app.directive('ellipsis', {
    beforeMount(el: HTMLElement, binding) {
      el.style.width = binding.arg || `${100}px`;
      el.style.whiteSpace = 'nowrap';
      el.style.overflow = 'hidden';
      el.style.textOverflow = 'ellipsis';
    },
  });
};
