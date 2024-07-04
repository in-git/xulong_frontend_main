<template>
  <div class="template-container">
    <TableHead />
    <TableVue></TableVue>
    <a-modal
      v-model:visible="dispatchModal"
      :body-style="{ height: '100%', padding: '0' }"
      :title="t['操作']"
      fullscreen
      title-align="start"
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
    <Upgrade />
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { dispatchModal, showForm } from "./data/form";
import Dispatch from "./dispatch/Dispatch.vue";
import FormVue from "./form/Form.vue";
import TableHead from "./table/TableHead.vue";
import Upgrade from "./table/Upgrade.vue";
import TableVue from "./table/table.vue";

const t = translate("公共模块");
</script>

<style lang="scss" scoped></style>
