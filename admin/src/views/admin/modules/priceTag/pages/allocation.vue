<template>
  <div>
    <a-popover trigger="click">
      <a-button>分配</a-button>
      <template #content>
        <div class="w-[400px]">
          <a-tabs>
            <a-tab-pane key="1" tab="批量迁移">
              <div class="card">
                <div class="text-center">
                  <p class="text-[5rem]">
                    <inbox-outlined></inbox-outlined>
                  </p>
                  <a-button type="primary" @click="upload">上传文件</a-button>
                  <div>
                    <a-button
                      type="link"
                      @click="downloadFileTemplate('/priceTag/priceTag/shift/xlsx')"
                    >
                      下载模板
                    </a-button>
                  </div>
                </div>
              </div>
            </a-tab-pane>
          </a-tabs>
        </div>
      </template>
    </a-popover>
    <UploadCallback
      :suc="result?.suc"
      v-if="result"
      :sum="result.sum"
      :tips="result.tips"
      v-model:visible="open"
      :unknown="result.unknown"
    />
  </div>
</template>

<script setup lang="ts">
import { downloadFileTemplate, uploadTemplate, type UploadResult } from '@/api/modules/utils/files';

const result = ref<UploadResult>();
const open = ref();
const upload = async () => {
  const { data } = await uploadTemplate({
    link: '/priceTag/priceTag/shift/xlsx',
    type: '0',
  });
  open.value = true;
  result.value = data.data;
};
</script>

<style lang="scss" scoped>
.card {
  border: 1px dashed var(--border-color);
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius);
  flex-direction: column;
}
</style>
