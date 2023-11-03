<template>
  <div class="goods-list flex flex-col">
    <div
      class="py-4 text-666 border-bottom sticky-top header flex justify-between px-16"
    >
      <div class="flex align-center">
        <IconList></IconList>
        <span>{{ t['商品列表'] }} [{{ goods.total }}]</span>
      </div>
    </div>
    <ul class="mt-8 list-container px-6 flex-1 flex flex-col gr-2">
      <li
        v-for="item in goods.list"
        :key="item"
        class="px-16 py-2"
        :class="{ active: active == item }"
        @click="selectItem(item)"
      >
        <div>
          {{ item.goodsName }}
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
  import { previewTpl } from '@/api/service/template/template';
  import { shapeList } from '@/data/bus/shapes';
  import { stageConfig } from '@/data/bus/stage';
  import { onMounted, ref } from 'vue';
  import { listGoods } from '@/api/service/goods/goods';
  import translate from '@/hook/useTranslate';
  import { previewImageSrc } from './bus';

  const t = translate('模板模块');
  const goods = ref({
    list: [] as any,
    total: 0,
  });
  onMounted(() => {
    listGoods({
      pageSize: 20,
    }).then((res) => {
      goods.value.list = res.rows;
      goods.value.total = res.total;
    });
  });
  const active = ref(-1);
  /**
   * 注释: 选择商品触发
   *
   * */
  const selectItem = async (item: any) => {
    active.value = item;
    const config = { ...stageConfig.value };
    config.goodsId = item.goodsId;
    previewTpl({
      stage: config,
      templateList: shapeList.value,
    }).then((res) => {
      previewImageSrc.value = res.data;
    });
  };
</script>

<style lang="scss" scoped>
  .goods-list {
    width: 200px;
    height: 100%;
    background-color: white;
    overflow-y: auto;
    .header {
      background-color: white;
    }
    li {
      line-height: $item-height;
      border-radius: 4px;
      cursor: pointer;
      &:hover {
        background-color: #eee;
      }
    }
    li.active {
      background-color: $primary;
      color: white;
    }
  }
</style>
