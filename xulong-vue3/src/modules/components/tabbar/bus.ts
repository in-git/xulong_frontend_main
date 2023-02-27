import { getRightNav, getLeftNav } from '@/store/utils/system';
import { ref } from 'vue';

export var tabbarLeftIndex = ref(0);
export var tabbarLeftComponent = ref();


export var tabbarRightIndex = ref(0);
export var tabbarRightComponent = ref();

export const setRightComponent = (index: number) => {
    tabbarRightComponent.value = getRightNav()[index].component;
};
export const setLeftComponent = (index: number) => {
    tabbarLeftComponent.value = getLeftNav()[index].component;
    console.log(tabbarRightComponent.value);
};