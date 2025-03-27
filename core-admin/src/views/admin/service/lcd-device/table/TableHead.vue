<template>
  <div class="table-head">
    <a-card :title="t['设备']">
      <a-form :model="{}" auto-label-width :label-col-props="{ span: 8 }">
        <div>
          <div>
            <a-form-item :label="t['输入关键字']" class="w-[200px]">
              <div>
                <a-input-search
                  v-model="query.keyword"
                  :placeholder="`id`"
                  allows-clear
                  @keydown.enter="search"
                  @search="search"
                />
              </div>
            </a-form-item>
            <a-form-item :label="tc['数据范围']">
              <div class="w-[300px]">
                <Scope
                  :include="['-', '1', '3']"
                  type="select"
                  v-model="query.scope"
                  @change="changeScope"
                >
                </Scope>
              </div>
            </a-form-item>
            <div class="flex">
              <div class="form-item">
                <a-form-item :label="tc['是否在线']">
                  <a-radio-group
                    :type="'button'"
                    v-model="query.status"
                    @change="search"
                    :options="translateOptions(onlineOptions, '公共模块')"
                  ></a-radio-group>
                </a-form-item>
              </div>

              <!-- <div class="form-item">
                <a-form-item label="分辨率">
                  <div class="w-[120px]">
                    <DeviceResolution />
                  </div>
                </a-form-item>
              </div> -->
            </div>

            <div class="form-item">
              <a-form-item :label="tc['门店']">
                <div class="w-[180px]">
                  <StoreSelector v-model="query.filterId" @change="search" />
                </div>
              </a-form-item>
            </div>
            <div class="form-item">
              <a-form-item label="设备升级">
                <HardwareUpdate :selected-keys="keys" />
              </a-form-item>
            </div>
            <a-form-item :label="t['数据导入导出']">
              <a-popover trigger="click" position="bottom">
                <a-button :disabled="keys.length === 0"> {{ t["迁移"] }} </a-button>
                <template #content>
                  <div class="flex justify-between mb-4">
                    <div>{{ tc["选择门店"] }}</div>
                    <div class="flex">
                      <a-button @click="fetchStoreData(true)">{{ tc["刷新"] }}</a-button>
                      <a-button :disabled="!storeId" @click="translateToStore">{{
                        tc["确定"]
                      }}</a-button>
                    </div>
                  </div>
                  <StoreSelector v-model="storeId" mode="list"></StoreSelector>
                </template>
              </a-popover>
              <a-button :disabled="keys.length === 0" @click="upgradeModal = true">
                {{ t["升级"] }}
              </a-button>
              <a-popover trigger="click" position="bottom">
                <a-button>
                  {{ t["数据导入导出"] }}
                  <IconDown />
                </a-button>
                <template #content>
                  <div class="w-fit flex flex-col gap-2">
                    <BatchUpgrade v-bind="updateConfig" />
                    <a-button @click="relations">
                      {{ t["绑定关系"] }}
                      <template #icon>
                        <IconDownload />
                      </template>
                    </a-button>
                    <a-button @click="manifest">
                      {{ t["设备清单"] }}
                      <template #icon>
                        <IconDownload />
                      </template>
                    </a-button>
                  </div>
                </template>
              </a-popover>
              <a-button @click="translateModal = true"> {{ t["分配"] }}</a-button>
              <a-button :disabled="keys.length <= 0" @click="recycleDevice" v-if="false">
                {{ tc["回收"] }}
              </a-button>
            </a-form-item>
          </div>
        </div>
      </a-form>

      <div class="flex justify-between">
        <div class="flex gap-3">
          <div v-auth>
            <a-button type="primary" @click="create">
              {{ tc["新建"] }}
              <template #icon>
                <IconPlus />
              </template>
            </a-button>
          </div>
          <a-button @click="list">{{ tc["刷新"] }}</a-button>
          <a-button @click="resetForm">{{ tc["重置"] }}</a-button>
        </div>
        <div>
          <a-button-group>
            <TranslateByStore v-if="false" />
            <Translate v-if="false" />
            <a-button v-if="false" @click="combinedScreen" :disabled="keys.length < 2">
              联屏
            </a-button>
            <a-button :disabled="keys.length === 0" @click="recoverDevice" v-if="false">
              回收
            </a-button>
            <a-button :disabled="keys.length === 0" @click="batchDisplay('1')">
              {{ t["批量显示"] }}
            </a-button>
            <a-button :disabled="keys.length === 0" @click="batchDisplay('0')">
              {{ t["批量隐藏"] }}
            </a-button>
          </a-button-group>

          <a-button type="text" @click="group">{{ t["自动分组"] }}</a-button>
        </div>
      </div>
    </a-card>

    <a-modal v-model:visible="translateModal" :title="t['转移入库']">
      <StorageTranslate v-bind="translateProps" />
    </a-modal>
    <Time v-model="displayLink"></Time>
  </div>
</template>

<script setup lang="ts">
import {
  automaticGrouping,
  deviceConfig,
  lcdManifest,
  lcdRelations,
  mediaShift,
  lcdRecover
} from "@/api/service/lcd-device/lcd-device";

import BatchUpgrade from "@/views/admin/components/BatchUpgrade.vue";
import StorageTranslate from "@/views/admin/components/StorageTranslate.vue";

import { translateOptions } from "@/utils/form";
import { create, list } from "../data/curd";
import { upgradeModal } from "../data/form";
import { keys, query, resetQuery } from "../data/table";
import Time from "./Time.vue";
import Translate from "./Translate.vue";
import TranslateByStore from "./TranslateByStore.vue";
import { onlineOptions } from "@/data/system/options";
import Scope from "@/components/selector/Scope.vue";
import StoreSelector from "@/components/selector/StoreSelector.vue";
import { fetchStoreData } from "@/api/selector/selector";
import { Message } from "@arco-design/web-vue";

const displayLink = ref();

const storeId = ref<string>("");
const translateToStore = async () => {
  const data = await mediaShift({
    list: keys.value,
    to: storeId.value
  });
  if (data.code === 200) {
    translateModal.value = false;
    list();
  }
};
const updateConfig = {
  uploadType: "0",
  downloadType: "",
  downloadLink: `/media/device/xlsx`,
  uploadLink: `/media/device/xlsx`,
  uploadText: "批量绑定LCD"
};

const recycleDevice = () => {
  lcdRecover(keys.value);
};
const tc = translate("公共模块");
const t = translate("LCD设备");
const group = async () => {
  const { msg } = await automaticGrouping();
  list();
  Message.info(msg);
};
const manifest = () => {
  lcdManifest();
};

const resetForm = () => {
  resetQuery();
  list();
};
const combinedScreen = () => {
  displayLink.value = true;
};
const relations = () => {
  lcdRelations();
};
/* 转移，入库 */
const translateProps = {
  upload: {
    migration: "/media/device/shift/xlsx",
    storage: "/media/device/warehouse/xlsx"
  },
  download: {
    migration: "/media/device/shift/xlsx",
    storage: "/media/device/warehouse/xlsx"
  }
};

const translateModal = ref(false);
const search = () => {
  query.value.pageNum = 1;
  list();
};
const changeScope = () => {
  query.value.pageNum = 1;
  list();
};
const recoverDevice = () => {
  lcdRecover(keys.value);
};
const batchDisplay = async (display: "1" | "0") => {
  await deviceConfig({
    display,
    mediaIds: keys.value
  });
  list();
};
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}

.form-item {
  display: flex;
  width: 300px;
}
</style>
