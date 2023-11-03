<template>
  <a-dropdown :popup-max-height="false">
    <a-button size="mini" type="primary">
      {{ t['批量操作'] }} <IconCaretDown />
    </a-button>
    <template #content>
      <a-doption
        v-for="item in downloadArray"
        :key="item.type"
        @click="download(item)"
      >
        <a-button size="mini"> <IconDownload /> {{ item.text }} </a-button>
      </a-doption>
      <a-divider class="my-8" />
      <a-doption
        v-for="item in uploadArray"
        :key="item.type"
        @click="upload(item)"
      >
        <a-button size="mini"> <IconUpload /> {{ item.text }} </a-button>
      </a-doption>
    </template>
  </a-dropdown>
</template>

<script setup lang="ts">
  import { fileTemplate, updateFile } from '@/api/service/utils';
  import translate from '@/hook/useTranslate';
  import { useUploadFile } from '@/utils/file';
  import { getResult } from '@/utils/form';

  const t = translate('公共模块');
  interface Config {
    type: number;
    text: string;
  }
  const props = defineProps<{
    uploadArray: Array<Config>;
    downloadArray: Array<Config>;
    url: string;
  }>();

  const download = (item: Config) => {
    fileTemplate(props.url, item.type);
  };
  const upload = async (item: Config) => {
    const file = await useUploadFile('.xls,.xlsx');
    const result = await updateFile(file, props.url, item.type.toString());
    getResult(result.data, null, null);
  };
</script>
