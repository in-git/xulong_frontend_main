import DynoItem from "./components/DynoItem.vue";

const DynoItemPlugin = () => ({
  install(Vue: any) {
    const isDuplicateComponent = Vue.options.components[DynoItem.name as any];

    if (isDuplicateComponent) {
      if (typeof window !== "undefined") {
        // console.warn('[] Duplicate registration componentName of Item.');
      }
    } else {
      Vue.component(DynoItem.name, DynoItem);
    }
  }
});

export { DynoItem, DynoItemPlugin as any };
