<template>
  <div class="migration h-100 flex-s flex">
    <div class="file w-90 h-90 flex flex-s flex-col text-center gr-12">
      <icon-drive-file size="48" />
      <div>
        <a-button size="mini" type="primary" @click="upload">
          上传文件 <IconUpload />
        </a-button>
      </div>
      <div>
        <a-link @click="download">
          <span class="text-12 text-blue">下载excel模板</span>
        </a-link>
      </div>
    </div>
    <a-modal v-model:visible="visible" title="结果">
      <div class="flex gc-8">
        <a-card class="flex-1">
          <a-statistic
            title="成功"
            :value="uploadResult.success"
            animation
            :value-style="{ color: '#0fbf60' }"
          >
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic
            title="总数"
            :value="uploadResult.total"
            show-group-separator
          >
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic
            title="失败"
            :value="uploadResult.unknown"
            show-group-separator
            :value-style="{ color: 'red' }"
          >
          </a-statistic>
        </a-card>
        <a-card class="flex-1">
          <a-statistic
            title="无权限"
            :value="uploadResult.unAuths"
            show-group-separator
            :value-style="{ color: 'orange' }"
          >
          </a-statistic>
        </a-card>
      </div>
      <a-divider>错误信息</a-divider>
      <a-table
        size="small"
        :data="uploadResult.tips"
        :columns="errorColumns"
      ></a-table>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { fileTemplate, updateFile } from '@/api/service/utils';
  import { useUploadFile } from '@/utils/file';
  import { getResult } from '@/utils/form';
  import { Message, Modal, TableColumnData } from '@arco-design/web-vue';
  import { ref } from 'vue';

  const visible = ref(true);
  const errorColumns: TableColumnData[] = [
    { title: '门店名称', dataIndex: 'name', align: 'center' },
    { title: '错误原因', dataIndex: 'msg', align: 'center' },
  ];

  const uploadResult = ref({
    success: 0,
    total: 0,
    unknown: 0,
    unAuths: 0,
    tips: [],
  });
  const download = async () => {
    await fileTemplate('/priceTag/priceTag/shift/xlsx');
  };
  const upload = async () => {
    const file = await useUploadFile('.xls,.xlsx');
    const { data } = await updateFile(
      file,
      '/priceTag/priceTag/shift/xlsx',
      '0'
    );
    if (data.code === 500) {
      Message.warning(data.msg);
      return;
    }
    const { suc, sum, unknown, unAuths, tips } = data.data;

    visible.value = true;
    uploadResult.value.success = suc;
    uploadResult.value.total = sum;

    uploadResult.value.unknown = unknown?.length || 0;
    uploadResult.value.unAuths = unAuths?.length || 0;
    uploadResult.value.tips = tips || [];
    console.log(tips);

    // Modal.success({
    //   'title':''
    // })
  };
</script>

<style lang="scss" scoped>
  .migration {
    background-color: #eee;
    height: calc(100%);
    .file {
      border: 2px dashed #aaa;
      background-color: white;
    }
  }
</style>
