<template>
  <div>
    <div class="flex gap-4">
      <a-button-group>
        <a-button @click="upload">批量新增</a-button>
        <a-button @click="downloadFileTemplate('/priceTag/priceTag/warehouse/xlsx')">
          下载模板
        </a-button>
      </a-button-group>
      <a-button-group>
        <a-button>批量新增</a-button>
        <a-button>下载模板</a-button>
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

interface Result {
  sum: number;
  suc: number;
  exists: number;
  unknown: number;
  tips: any[];
}
const result = ref<Result>();
const upload = async () => {
  const { data } = await uploadTemplate({
    link: '/priceTag/priceTag/warehouse/xlsx',
    type: '0',
  });

  result.value = data.data;
  console.log(result.value);
  open.value = true;
};

const open = ref(false);
</script>

<style lang="scss" scoped></style>
