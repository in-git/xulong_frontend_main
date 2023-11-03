<template>
  <div>
    <a-input-search
      v-model="queryParam.templateName"
      v-noPaste
      size="mini"
      type="text"
      style="width: 140px"
      @keydown.enter="loadTemplate"
      @blur="loadTemplate"
    />
  </div>
</template>

<script setup lang="ts">
  import { listTemplate } from '@/api/service/template/template';
  import { ITemplate } from '@/api/service/template/types';
  import { IQueryParams, ITableResponse } from '@/interface/http/IAxios';
  import { ref } from 'vue';

  const emit = defineEmits(['onSearch']);
  const queryParam = ref<IQueryParams>({
    pageSize: 10,
    pageNum: 1,
    templateName: '',
  });
  /**
   * 注释: 加载模板
   *
   * */
  const loadTemplate = async () => {
    const result: ITableResponse<ITemplate> = await listTemplate(
      queryParam.value
    );
    if (!result.rows) return;
    emit('onSearch', result.rows);
  };
</script>
