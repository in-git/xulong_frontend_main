<template>
  <div class="migration h-100 flex-s flex">
    <div class="file w-90 h-90 flex flex-s flex-col text-center gr-12">
      <icon-drive-file size="48" />
      <div>
        <a-button type="primary" @click="upload"> {{ t["上传文件"] }} <IconUpload /> </a-button>
      </div>
      <div>
        <a-link @click="download">
          <span class="text-12 text-blue">{{ t["下载excel"] }}</span>
        </a-link>
      </div>
    </div>
    <a-modal v-model:visible="visible" :title="t['结果']">
      <!-- <div class="flex gc-8">
        <a-card class="flex-1">
          <a-statistic
            :title="t['成功']"
            :value="uploadResult.suc"
            animation
            :value-style="{ color: '#0fbf60' }"
          >
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic :title="t['总数']" :value="uploadResult.sum" show-group-separator>
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic
            :title="t['失败']"
            :value="uploadResult.unknown"
            show-group-separator
            :value-style="{ color: 'red' }"
          >
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic
            :title="t['无权限']"
            :value="uploadResult.unAuths"
            show-group-separator
            :value-style="{ color: 'orange' }"
          >
          </a-statistic>
        </a-card>
      </div>
      <a-divider>{{ t["错误原因"] }}</a-divider>
      <a-table :data="uploadResult.tips" :columns="errorColumns"></a-table> -->
      <Result v-bind="uploadResult"></Result>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import Result from "@/components/result/Result.vue";
import { ExcelResult } from "@/components/result/types";
import translate from "@/hook/useTranslate";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";

const t = translate("价签管理");
const visible = ref(false);
const uploadResult = ref<ExcelResult>({
  sum: 0,
  suc: 0,
  exists: 0,
  unknown: 0,
  tips: []
});
const download = async () => {
  await fileTemplate("/priceTag/priceTag/shift/xlsx");
};
const upload = async () => {
  const file = await useUploadFile(".xls,.xlsx");
  const { data } = await updateFile(file, "/priceTag/priceTag/shift/xlsx", "0");
  if (data.code === 500) {
    Message.warning(data.msg);
    return;
  }
  const { suc, sum, unknown, tips } = data.data;

  visible.value = true;
  uploadResult.value.suc = suc;
  uploadResult.value.sum = sum;

  uploadResult.value.unknown = unknown;
  uploadResult.value.tips = tips || [];

  // Modal.suc({
  //   'title':''
  // })
};
</script>

<style lang="scss" scoped>
.migration {
  background: var(--color-bg-3);
  height: calc(100%);
  .file {
    border: 2px dashed #aaa;
    background: var(--color-bg-3);
  }
}
</style>
