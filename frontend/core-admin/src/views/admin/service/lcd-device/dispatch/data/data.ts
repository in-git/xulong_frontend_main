import { ITemplate } from "@/api/service/template/types";
import { ref } from "vue";

export const currentTemplate = ref<ITemplate>();
export const previewImage = ref<string>("");
export const productId = ref<string[]>();
