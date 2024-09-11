<template>
  <div>
    <div class="flex gap-4">
      <a-button-group>
        <a-button @click="create">
          <template #icon>
            <UploadOutlined />
          </template>
          标签批量新增
        </a-button>
        <a-button @click="downloadFileTemplate('/priceTag/priceTag/warehouse/xlsx')">
          <template #icon>
            <DownloadOutlined />
          </template>
          下载模板
        </a-button>
      </a-button-group>

      <a-button-group>
        <a-button @click="update">
          <template #icon>
            <UploadOutlined />
          </template>
          标签批量绑定
        </a-button>
        <a-button @click="downloadFileTemplate('/priceTag/priceTag/xlsx')">
          <template #icon>
            <DownloadOutlined />
          </template>
          下载模板
        </a-button>
      </a-button-group>
      <a-button>分配</a-button>

      <a-modal width="800px" centered title="结果" v-model:open="open">
        <UploadCallback
          :suc="result?.suc"
          v-if="result"
          :sum="result.sum"
          :tips="result.tips"
          :unknown="result.unknown"
        />
      </a-modal>
    </div>
  </div>
</template>

<script setup lang="ts">
import { downloadFileTemplate, uploadTemplate } from '@/api/modules/utils/files';
import { DownloadOutlined, UploadOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';

interface Config {
  link: string;
  type: '0' | '1' | '';
}
interface Result {
  sum: number;
  suc: number;
  exists: number;
  unknown: number;
  tips: any[];
}

const result = ref<Result>();
const open = ref(false);
/* 批量新增 */
const create = async () => {
  let createConfig: Config = {
    link: '/priceTag/priceTag/warehouse/xlsx',
    type: '',
  };
  const { data } = await uploadTemplate(createConfig);
  result.value = data.data;
  open.value = true;
};
/* 批量绑定 */
const update = async () => {
  const updateConfig: Config = {
    type: '0',
    link: `/priceTag/priceTag/xlsx`,
  };

  const { data } = await uploadTemplate(updateConfig);
  message.info(data.msg);
};
</script>

<style lang="scss" scoped></style>
