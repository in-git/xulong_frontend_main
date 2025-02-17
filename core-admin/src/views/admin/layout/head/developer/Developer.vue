<template>
  <div v-auth>
    <a-popover trigger="click" position="right">
      <a-button shape="circle">
        <IconCode />
      </a-button>
      <template #content>
        <a-card title="本地配置">
          <a-form-item label="当前服务器">
            <div class="text-[12px]">{{ system.$state.baseUrl }}</div>
          </a-form-item>

          <a-form-item label="服务器选择">
            <a-select style="width: 200px" :options="options" @change="onChange"> </a-select>
          </a-form-item>
        </a-card>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { logoff } from "@/api/service/utils";
import { LocalForageEnum } from "@/enum/localforage";
import { systemStore } from "@/store/modules/system/system";

const system = systemStore();
const options = [
  {
    label: "局域网-213",
    value: "http://192.168.0.213:9020/epts-api"
  },
  {
    label: "局域网-166",
    value: "http://192.168.0.166:9020/epts-api"
  },
  {
    label: "局域网-96",
    value: "http://192.168.0.96:9020/epts-api"
  },
  {
    label: "sunlux.site",
    value: "https://sunlux.site:9000/epts-api"
  },
  {
    label: "47.104.145.175",
    value: "http://47.104.145.175:9020/epts-api"
  }
];

const onChange = (value: any) => {
  system.$state.baseUrl = value;
  localStorage.setItem(LocalForageEnum.BASE_URL, value);
  logoff();
};
</script>

<style lang="scss" scoped></style>
