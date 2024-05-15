<template>
  <div>
    <a-modal v-model:visible="upgradeModal" title="固件升级" :footer="false">
      <a-select v-model="upgrade.version" :options="versionList" placeholder="固件版本"> </a-select>
      <a-select
        v-model="upgrade.resolution"
        class="my-12"
        :options="resolutionList"
        placeholder="固件尺寸"
      >
      </a-select>
      <a-button :disabled="!upgrade.resolution || !upgrade.version" @click="save"> 保存</a-button>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listFw } from "@/api/service/priceTag/priceTag";
import { onMounted, ref } from "vue";

import { firmwareUpgrade } from "@/api/service/lcd-device/lcd-device";
import { getResolution } from "../data/curd";
import { upgradeModal } from "../data/form";
import { keys, resolutionList } from "../data/table";

const versionList = ref();
const upgrade = ref({
  resolution: "",
  version: ""
});
const getVersionList = async () => {
  const data = await listFw(upgrade.value.resolution);
  versionList.value = data.data;
};

onMounted(async () => {
  await getVersionList();
  await getResolution();
});

const save = () => {
  firmwareUpgrade({
    tags: keys.value,
    firmware: {
      resolutionId: upgrade.value.resolution,
      version: upgrade.value.version
    }
  });
};
</script>

<style lang="scss" scoped></style>
