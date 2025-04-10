<template>
  <div>
    <div class="flex gap-4">
      <FormItem>
        <div class="label">{{ t["店名"] }}</div>
        <div class="w-[200px]">
          <StoreSelector @change="reload" mode="select" v-model="query.filterId" />
        </div>
      </FormItem>
      <FormItem>
        <div class="label">{{ t["分辨率"] }}</div>
        <div class="w-[200px]">
          <ModelOptions change="reload" v-model="query.tagModel"></ModelOptions>
        </div>
      </FormItem>
      <FormItem>
        <div class="flex items-center gap-4">
          <span class="text-nowrap">{{ tc["数据范围"] }}</span>
          <div class="w-[180px]">
            <Scope v-model="query.scope" @change="emit('search')" :include="['-', '1', '3']" />
          </div>
        </div>
      </FormItem>
    </div>
    <FormItem>
      <div class="label">{{ tc["导出"] }}</div>
      <div>
        <a-button @click="exportFile"> {{ t["标签信息"] }} </a-button>
        <a-button @click="exportManifestFile">
          {{ t["设备清单"] }}
        </a-button>
        <a-button @click="exportRelationsFile">
          {{ t["绑定关系"] }}
        </a-button>
      </div>
    </FormItem>

    <FormItem>
      <div class="label">升级闪灯</div>
      <Upgrade :selected-keys="selectedKeys" />
    </FormItem>
    <FormItem>
      <div class="label">批量操作</div>
      <div class="flex gap-2">
        <BatchBindingOfTags />
        <a-button @click="emit('displayAssignment')">{{ t["分配"] }}</a-button>
      </div>
    </FormItem>
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
import { IQuery } from "@/interface/http/IAxios";
import Upgrade from "./upgrade.vue";
import { downloadFile, manifestFile } from "@/api/service/goods/goods";
import { relations } from "@/api/service/priceTag/priceTag";
import BatchBindingOfTags from "../BatchBindingOfTags.vue";
import FormItem from "./FormItem.vue";

const t = translate("价签管理");
const tc = translate("公共模块");
const emit = defineEmits(["reload", "search", "displayAssignment"]);
defineProps<{
  selectedKeys: string[];
  query: IQuery;
}>();

const reload = () => {
  emit("reload");
};
const exportFile = async () => {
  await downloadFile();
};
const exportManifestFile = async () => {
  await manifestFile();
};

const exportRelationsFile = async () => {
  await relations();
};
</script>
