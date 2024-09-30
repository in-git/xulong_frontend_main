<template>
  <div>
    <a-modal v-model:visible="upgradeModal" :title="tc['固件升级']" :footer="false">
      <a-form layout="vertical" :model="upgrade">
        <a-form-item :label="tc['固件尺寸']" name="modelId">
          <a-select
            v-model="upgrade.modelId"
            :options="resolutionList"
            :placeholder="tc['固件尺寸']"
            @change="getVersionList"
          >
          </a-select>
        </a-form-item>

        <a-form-item :label="tc['固件版本']" name="version">
          <a-select
            v-model="upgrade.version"
            class="my-12"
            :options="versionList"
            :placeholder="tc['固件版本']"
          >
          </a-select>
        </a-form-item>

        <a-button type="primary" :disabled="!upgrade.modelId || !upgrade.version" @click="save">
          {{ tc["保存"] }}
        </a-button>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listFw } from "@/api/service/priceTag/priceTag";
import { onMounted, ref } from "vue";

import { firmwareUpgrade } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";
import translate from "@/hook/useTranslate";
import { getResolution } from "../data/curd";
import { upgradeModal } from "../data/form";
import { keys, resolutionList } from "../data/table";

const tc = translate("公共模块");
const versionList = ref();
const upgrade = ref({
  modelId: "",
  version: ""
});
const getVersionList = async () => {
  const data = await listFw(upgrade.value.modelId);
  versionList.value = data.data;
};

onMounted(async () => {
  await getResolution();
});

const save = async () => {
  await resp(firmwareUpgrade, {
    tags: keys.value,
    firmware: {
      resolutionId: upgrade.value.modelId,
      version: upgrade.value.version
    }
  });
  upgrade.value = {
    modelId: "",
    version: ""
  };
  upgradeModal.value = false;
};
</script>

<style lang="scss" scoped></style>
