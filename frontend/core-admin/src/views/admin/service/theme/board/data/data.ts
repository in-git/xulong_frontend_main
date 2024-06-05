import { ref } from "vue";
import { DragBox } from "./types";

export const componentList = ref<DragBox[]>([]);

export const currentComponent = ref<DragBox>();
