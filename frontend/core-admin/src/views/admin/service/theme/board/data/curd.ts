import { componentList, currentComponent } from "./data";

// eslint-disable-next-line import/prefer-default-export
export const deleteComponent = () => {
  componentList.value = componentList.value.filter((e) => {
    return e.id !== currentComponent.value?.id;
  });
  currentComponent.value = undefined;
};
