<template>
  <div class="template-container">
    <TableHead />
    <TableVue></TableVue>
    <!-- 新版 -->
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
    <!-- 旧版 -->
    <a-modal
      v-model:visible="showDispatch"
      :body-style="{ height: '100%', padding: '0' }"
      :title="t['操作']"
      fullscreen
      title-align="start"
      :footer="false"
    >
      <OldVersionDisPatch />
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
import { watch } from "vue";
import { dispatchModal, showForm } from "./data/form";
import Dispatch from "./dispatch/Dispatch.vue";
import FormVue from "./form/Form.vue";
import TableHead from "./table/TableHead.vue";
import Upgrade from "./table/Upgrade.vue";
import TableVue from "./table/table.vue";
import OldVersionDisPatch from "../device/dispatch.vue";
import { showDispatch } from "../device/form";
import { currentComponent } from "./dispatch/data/data";
import { list } from "./data/curd";

const t = translate("公共模块");

watch(
  [showDispatch, dispatchModal],
  (v) => {
    console.log("关闭触发", v);
    if (!v[0] || !v[1]) {
      currentComponent.value = undefined;
      list();
    }
  },
  {
    deep: true
  }
);
</script>

<style lang="scss" scoped></style>
