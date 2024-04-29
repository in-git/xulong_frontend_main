import { ITemplate } from "@/api/service/template/types";
import { ref } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const currentTemplate = ref<ITemplate>();
export const previewImage = ref<string>("");
export const productId = ref<string[]>();
