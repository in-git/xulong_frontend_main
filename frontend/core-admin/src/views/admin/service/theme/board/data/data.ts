import { nanoid } from "nanoid";
import { ref } from "vue";
import { DragBox } from "./types";

export const componentList = ref<DragBox[]>([
  {
    x: 20,
    y: 20,
    w: 60,
    h: 60,
    id: nanoid()
  },
  {
    x: 120,
    y: 120,
    w: 60,
    h: 60,
    id: nanoid()
  }
]);

export const currentComponent = ref<DragBox>();
