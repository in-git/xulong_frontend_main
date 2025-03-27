<template>
  <div class="flex flex-nowrap">
    <a-dropdown :popup-max-height="false">
      <a-button>{{ t["硬件"] }} <icon-down /></a-button>
      <template #content>
        <a-doption :disabled="selectedKeys.length == 0" @click="hardwareModel = true">
          {{ t["升级固件"] }}
        </a-doption>

        <a-doption v-auth @click="upgradeHardware"> {{ t["上传固件"] }}</a-doption>
      </template>
    </a-dropdown>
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
          <a-button type="primary" long @click="oneKeyUpgrade">
            {{ t["升级"] }}
          </a-button>
        </div>
      </a-space>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { queryModel } from "@/api/service/model/model";
import { listFw, upgradeVersion } from "@/api/service/priceTag/priceTag";
import { updateFile } from "@/api/service/utils";

import { useUploadFile } from "@/utils/file";

const t = translate("价签管理");
const props = defineProps<{
  selectedKeys: string[];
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

const oneKeyUpgrade = () => {
  upgradeVersion({
    firmware: {
      modelId: upgrade.value.resolution,
      version: upgrade.value.version
    },
    tags: props.selectedKeys
  });
};
</script>
