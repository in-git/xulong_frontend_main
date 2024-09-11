<template>
  <a-card class="distribution relative" :body-style="{ height: '100%', padding: '0' }">
    <div class="flex h-[100%]">
      <TemplateSelector
        v-model="distributionConfig.templateId"
        @select="selectTemplate"
        :template-id="distributionConfig.templateId"
      ></TemplateSelector>
      <DistributionCanvas />
      <div class="flex flex-col h-[100%] overflow-y-auto w-[300px]">
        <div class="p-2">
          <a-segmented
            block
            :options="distributionSelectorOptions"
            v-model:value="current"
          ></a-segmented>
        </div>

        <ProductSelector @select="selectProduct" v-show="current === 'product'"></ProductSelector>
        <TagSelector @select="selectTag" v-show="current === 'tag'"></TagSelector>
        <Screen v-show="current === 'screen'"></Screen>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import DistributionCanvas from './canvas/DistributionCanvas.vue';
import { distributionConfig, setDistributionStep } from './data/data';
import { distributionSelectorOptions } from './data/options';
import Screen from './screen/Screen.vue';
import type { ITemplate } from '@/api/modules/esl/template';
import type { Goods } from '@/api/modules/data/goods';
import type { ITag } from '@/api/modules/esl/priceTag';
import { currentScreen } from './screen/screen';

const current = ref('tag');

const route = useRoute();

const selectTag = (data: ITag) => {
  setDistributionStep({
    index: 1,
    id: data.tagCode!,
    key: 'tagId',
  });
};
const selectTemplate = (data: ITemplate) => {
  setDistributionStep({
    index: 2,
    id: data.templateId!,
    key: 'templateId',
  });
};

const selectProduct = (data: Goods) => {
  setDistributionStep({
    index: 0,
    id: data.goodsId!,
    key: 'productId',
  });
  currentScreen.value.value = distributionConfig.value.productId;
};
onMounted(() => {
  const data: any = route.query;
  console.log(data);

  if (
    !data ||
    (Object.keys(data).length === 0 && !data.productId && !data.tagCode && !data.templateId)
  )
    return;
  [
    {
      index: 0,
      id: data.goodsId,
      key: 'productId',
    },
    {
      index: 1,
      id: data.tagCode,
      key: 'tagId',
    },
    {
      index: 2,
      id: data.templateId,
      key: 'templateId',
    },
  ].forEach((e: any) => {
    setDistributionStep(e);
  });
});
</script>

<style lang="scss" scoped>
.distribution {
  height: calc(100vh - 156px);
}

:deep(.ant-tabs, .ant-tabs-content, .ant-tabs-content-holder) {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
}
:deep(.ant-card) {
  box-shadow: none;
  border-radius: 0;
  overflow: hidden;
}
</style>
