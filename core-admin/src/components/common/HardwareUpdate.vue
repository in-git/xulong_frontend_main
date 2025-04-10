<template>
  <div class="flex flex-nowrap">
    <a-button :disabled="selectedKeys.length == 0" @click="hardwareModel = true">
      {{ t["升级固件"] }}
    </a-button>

    <a-button v-auth @click="upgradeHardware"> {{ t["上传固件"] }}</a-button>
    <a-modal v-model:visible="hardwareModel" :title="t['操作']" :footer="false">
      <a-space direction="vertical" fill>
        <a-select
          v-model="upgrade.resolution"
          :options="ratioList"
          :placeholder="t['价签尺寸']"
          @change="getVersionList"
        >
        </a-select>
        <div>
          <a-select
            v-model="upgrade.version"
            :options="upgrade.versionList"
            :placeholder="t['固件版本']"
          >
          </a-select>
        </div>
        <div class="flex justify-between">
          <a-button
            type="primary"
            :disabled="!upgrade.resolution || !upgrade.version"
            long
            @click="oneKeyUpgrade"
          >
            {{ t["升级"] }}
          </a-button>
        </div>
      </a-space>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { upgradeLcdDevice } from "@/api/service/lcd-device/lcd-device";
import { queryModel } from "@/api/service/model/model";
import { listFw, upgradeEslVersion } from "@/api/service/priceTag/priceTag";
import { updateFile } from "@/api/service/utils";

import { useUploadFile } from "@/utils/file";

const t = translate("价签管理");
const props = defineProps<{
  selectedKeys: string[];
  type: "lcd" | "esl";
}>();
const ratioList = ref<any[]>([]);
const hardwareModel = ref(false);
const upgrade = ref({
  versionList: [],
  resolution: "",
  version: ""
});

const getModelList = async () => {
  if (ratioList.value.length === 0) {
    const res = await queryModel();
    ratioList.value = res.data.map((e: any) => {
      return {
        label: e.description,
        value: e.id
      };
    });
  }
};

onMounted(() => {
  getModelList();
});
/**
 * 注释: 升级固件
 *
 * */
const upgradeHardware = async () => {
  const file = await useUploadFile("*");
  await updateFile(file, "/firmware/firmware/upload");
};

/**
 * 注释: 获取版本列表
 *
 * */
const getVersionList = async () => {
  const res = await listFw(upgrade.value.resolution);
  upgrade.value.versionList = res.data;
};

const oneKeyUpgrade = async () => {
  let params = {
    firmware: {
      modelId: upgrade.value.resolution,
      version: upgrade.value.version
    },
    tags: props.selectedKeys
  };
  if (props.type === "esl") {
    await upgradeEslVersion(params);
  } else {
    await upgradeLcdDevice(params);
  }
  hardwareModel.value = false;
};
</script>
