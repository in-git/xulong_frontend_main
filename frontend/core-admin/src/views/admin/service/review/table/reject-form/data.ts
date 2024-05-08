import { RejectData } from "@/api/service/library/types";
import { ref } from "vue";

export const showRejectModal = ref(false);

export const reasonForm = ref<RejectData>({
  reason: "",
  resId: ""
});
