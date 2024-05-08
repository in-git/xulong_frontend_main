<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-modal
      v-model:visible="dispatchModal"
      :body-style="{ height: '100%', padding: '0' }"
      :title="t['操作']"
      fullscreen
      :footer="false"
    >
      <Dispatch></Dispatch>
    </a-modal>

    <a-drawer
      v-model:visible="showForm"
      popup-container=".drawer"
      title="Edit"
      width="500px"
      :footer="false"
      :mask-closable="false"
    >
      <FormVue></FormVue>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { onUnmounted } from "vue";
import { dispatchModal, showForm } from "./data/form";
import { query } from "./data/table";
import Dispatch from "./dispatch/Dispatch.vue";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";

const t = translate("公共模块");
onUnmounted(() => {
  dispatchModal.value = false;
  query.value = {
    pageNum: 1,
    pageSize: 10,
    total: 0,
    mType: ["0", "1", "2", "3"],
    keyword: "",
    scope: "3"
  };
});
</script>

<style lang="scss" scoped></style>
