import { LibrarySize } from "@/api/service/library/types";
import { ref } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const currentLibrarySize = ref<LibrarySize>();
export const sizeList = ref<LibrarySize[]>([]);
