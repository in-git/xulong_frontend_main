import { RejectData } from "@/api/service/library/types";

export const showRejectModal = ref(false);

export const reasonForm = ref<RejectData>({
  reason: "",
  resId: ""
});
