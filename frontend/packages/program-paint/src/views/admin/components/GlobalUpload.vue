<template>
  <a-dropdown :popup-max-height="false">
    <a-button type="primary"> {{ t['批量操作'] }} <IconCaretDown /> </a-button>
    <template #content>
      <a-card :title="t['批量操作']" :bordered="false">
        <div class="flex gc-4">
          <a-button
            v-for="item in downloadArray"
            :key="item.type"
            @click="download(item)"
          >
            <IconDownload /> {{ item.text }}
          </a-button>
        </div>
        <a-divider class="my-12" />
        <div class="flex gc-4">
          <a-button
            v-for="item in uploadArray"
            :key="item.type"
            @click="upload(item)"
          >
            <IconUpload /> {{ item.text }}
          </a-button>
        </div>
      </a-card>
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
