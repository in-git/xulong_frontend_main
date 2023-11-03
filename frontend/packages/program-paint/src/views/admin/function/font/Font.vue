<template>
  <div>
    <a-modal v-model:visible="showFontModal" :title="t['字体']" width="600px">
      <div>
        <a-button size="mini" @click="upload">{{ tc['新增'] }}</a-button>
      </div>
      <a-divider />
      <a-table :columns="watchColumn" :data="tableData" table-layout-fixed>
        <template #optional="{ record }">
          <in-delete size="mini" @ok="del(record)"> 删除 </in-delete>
        </template>
      </a-table>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { queryFont, font, deleteFont } from '@/api/service/font/font';
  import { Font } from '@/api/service/font/types';
  import { useUploadFile } from '@/utils/file';
  import { updateFile } from '@/api/service/utils';
  import { getResult } from '@/utils/form';
  import { Message } from '@arco-design/web-vue';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import InDelete from '../../components/InDelete.vue';
  import { columns } from './columns';
  import { showFontModal } from './bus';

  const watchColumn = useTranslateTable('字体', columns);
  const tableData = ref<Font[]>([]);
  const t = translate('字体');
  const tc = translate('公共模块');

  const getList = () => {
    queryFont().then((res) => {
      tableData.value = res.rows;
    });
  };

  const upload = async () => {
    const file = await useUploadFile(`.ttf`);
    Message.success('正在上传');
    const result = await updateFile(file);
    const path = result.data.data;

    const res = await font({
      name: file.name.split('.')[0],
      path,
    });
    getResult(res, getList, null);
  };

  const del = async (record: any) => {
    const result = await deleteFont(record.id);
    getResult(result, getList, null);
  };

  onMounted(() => {
    getList();
  });
</script>

<style lang="scss" scoped></style>
