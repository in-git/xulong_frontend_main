<template>
    <div>
        <a-popover trigger="click" :title="t['升级']">
          <a-button :disabled="selectedKeys.length == 0">
            {{ t["升级固件"] }}
          </a-button>

          <template #content>
            <a-divider />
            <a-space direction="vertical">
              <a-select
                :style="{ width: '220px' }"
                @change="getVersionList"
                :options="ratioList"
                v-model="upgrade.resolution"
                :placeholder="t['价签分辨率']"
              >
              </a-select>

              <div>
                <a-select
                  :style="{ width: '220px' }"
                  @change="() => {}"
                  :options="upgrade.versionList"
                  v-model="upgrade.version"
                  :placeholder="t['固件版本']"
                >
                </a-select>
              </div>
              <div class="flex justify-between">
                <a-button
                  type="primary"
                  @click="oneKeyUpgrade"
                  long
                  size="small"
                >
                  {{ t["升级"] }}
                </a-button>
              </div>
            </a-space>
          </template>
        </a-popover>
        <a-button type="secondary" @click.self="upgradeHardware">
          {{ t["上传固件"] }}
        </a-button>
    </div>
</template>

<script setup lang="ts">
import { listFw, upgradeVersion } from '@/api/service/priceTag/priceTag';
import { updateFile } from '@/api/service/utils';
import translate from '@/hook/useTranslate';
import { useUploadFile } from '@/utils/file';
import { getResult } from '@/utils/form';
import { SelectOption } from '@arco-design/web-vue';
import { ref } from 'vue';
const t = translate("价签管理");
const upgrade = ref({
  versionList: [],
  resolution: "",
  version: "",
});
/**
 * todo:
 *
 * */
const props = defineProps<{
    selectedKeys:string[],
    ratioList:Array<SelectOption>
}>()
/**
 * todo: 升级固件
 *
 * */
 const upgradeHardware = async () => {
  const file = await useUploadFile(".bin");
  const res = await updateFile(file, "/firmware/firmware/upload");
  getResult(res.data, null, null);
};


/**
 * todo: 获取版本列表
 *
 * */
 const getVersionList = () => {
  console.log(upgrade.value.resolution);
  listFw(upgrade.value.resolution)
    .then((res) => {
      upgrade.value.versionList = res.data;
    })
    .catch((err) => {
      console.log(err);
    });
};
const oneKeyUpgrade = () => {
  upgradeVersion({
    firmware: {
      resolutionId: upgrade.value.resolution,
      version: upgrade.value.version,
    },
    tags: props.selectedKeys,
  }).then((res) => {
    getResult(res, null, null);
  });
};
</script>

<style lang="scss" scoped>

</style>