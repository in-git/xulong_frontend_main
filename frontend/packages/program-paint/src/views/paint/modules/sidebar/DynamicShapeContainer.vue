<template>
  <div class="dynamic-tempalte">
    <x-collapse expand :title="t['静态模板']" class="px-16">
      <ul class="item-list">
        <template v-for="item in allShapeNav" :key="item.title">
          <a-tooltip :content="item.title">
            <li
              class="px-1 text-center cursor-pointer mt-8"
              @click="selectNav(item)"
              @mouseenter="item.showSubItems = true"
            >
              <!-- 底部导航 -->
              <component :is="item.icon" :size="20"></component>
              <div class="text-999 text-12 item-desc">{{ item.title }}</div>
            </li>
          </a-tooltip>
        </template>
      </ul>
    </x-collapse>
    <x-collapse expand :title="t['动态模板']" class="px-16">
      <ul class="flex gc-4 item-list mt-8">
        <li
          v-for="(item, key) in dynamicImageList"
          :key="key"
          class="text-center cursor-pointer"
          @click="item.event"
        >
          <component :is="item.icon" :size="20"></component>
          <div class="text-12 text-999 item-desc">{{ item.text }}</div>
        </li>
      </ul>
    </x-collapse>
    <x-collapse expand :title="t['动态文本']" class="px-16">
      <ul class="filed-list gc-2 gr-2">
        <li
          v-for="(item, key) in filedList"
          :key="key"
          class="flex flex-s cursor-pointer"
          @click="createDText(item)"
        >
          <div class="text-button text-wrap cursor-pointer text-12 text-666">
            {{ item.fieldName }}
          </div>
        </li>
      </ul>
      <div
        v-if="query.pageSize !== query.total"
        class="load-more text-999 text-center cursor-pointer"
        @click="loadMore"
      >
        {{ t['加载全部'] }}
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
  import { findGoodsExpandFields } from '@/api/service/goods/goods';
  import translate from '@/hook/useTranslate';
  import { IShapeNavConfigProps } from '@/interface/shape/IShape';
  import { IType } from '@/interface/shape/IStage';
  import { mediaPlugin } from '@/plugins/media';
  import {
    createBarcode,
    createDynamicBarcode,
    createDynamicImage,
    createDynamicQrcode,
    createDynamicText,
    createImage,
    createQrcode,
    createRect,
    createText,
  } from '@/store/events/shape.create';
  import XCollapse from '@/components/collapse/index.vue';
  import { markRaw, onMounted, reactive, ref } from 'vue';
  import {
    IconFontColors,
    IconImage,
    IconPaste,
    IconPlayArrowFill,
    IconQrcode,
    IconScan,
  } from '@arco-design/web-vue/es/icon';

  const t = translate('模板模块');
  const query = ref({
    total: 0,
    pageSize: 10,
    loadAll: true,
  });

  const dynamicImageList = ref([
    {
      text: t.value['条形码'],
      icon: markRaw(IconScan),
      event() {
        createDynamicBarcode();
      },
    },
    {
      text: t.value['二维码'],
      icon: markRaw(IconQrcode),
      event() {
        createDynamicQrcode();
      },
    },
    {
      text: t.value['图片'],
      icon: markRaw(IconImage),
      event() {
        createDynamicImage();
      },
    },
  ]);
  const allShapeNav = reactive([
    {
      icon: markRaw(IconPlayArrowFill),
      title: t.value['多媒体'],
      showIcon: false,
      type: IType.SVG,
      hotkey: 'ALT + Q',
      showSubItems: false,
      event() {
        mediaPlugin.value = true;
      },
    },
    {
      icon: markRaw(IconScan),
      title: t.value['条形码'],
      showIcon: false,
      type: IType.BARCODE,
      hotkey: 'ALT + E',
      showSubItems: false,
      event() {
        createBarcode();
      },
    },
    {
      icon: markRaw(IconImage),
      title: t.value['图片'],
      showIcon: false,
      type: IType.IMAGE,
      hotkey: 'ALT + E',
      showSubItems: false,
      event() {
        createImage();
      },
    },
    {
      icon: markRaw(IconQrcode),
      title: t.value['二维码'],
      showIcon: false,
      type: IType.QRCODE,
      hotkey: 'ALT + Q',
      showSubItems: false,
      event() {
        createQrcode();
      },
    },
    {
      icon: markRaw(IconFontColors),
      title: t.value['文本'],
      showIcon: false,
      type: IType.TEXT,
      hotkey: 'ALT + T',
      showSubItems: false,
      event() {
        createText();
      },
    },
    {
      icon: markRaw(IconPaste),
      title: t.value['矩形'],
      showIcon: false,
      type: IType.RECT,
      hotkey: 'ALT + R',
      showSubItems: false,
      event() {
        createRect();
      },
    },
  ]);

  const filedList = ref([] as Array<any>);

  const getList = async () => {
    const fields = await findGoodsExpandFields(true);
    if (fields.code === 200) {
      query.value.total = fields.data.length;
      filedList.value = fields.data;
    }
  };
  onMounted(async () => {
    getList();
  });
  /**
   * 注释:加载更多
   *
   * */
  const loadMore = () => {
    query.value.pageSize = query.value.total;
    getList();
  };
  /**
   * 注释: 选择触发
   *
   * */
  const selectNav = (item: IShapeNavConfigProps) => {
    // eslint-disable-next-line no-unused-expressions
    item.event && item.event();
    item.showSubItems = !item.showSubItems;
  };
  /**
   * 注释: 创建动态字段
   *
   * */
  const createDText = (item: any) => {
    createDynamicText(
      `{{${item.fieldName}}}`,
      item.fieldCode,
      item.fieldId,
      item.fieldType
    );
  };
</script>

<style lang="scss" scoped>
  .dynamic-tempalte {
    width: 100%;
    color: var(--color-text-1);
    background: var(--color-bg-3);
    right: 20%;
    top: 40%;
    ul.filed-list {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(100px, 0.5fr));
      justify-content: space-between;
      li {
        text-align: center;
        height: 32px;
        border: 1px solid #eee;
      }
    }
    .item-list {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(58px, 0.3fr));
      flex-wrap: wrap;
      column-gap: 8px;
      .item-desc {
        line-height: 16px;
      }
    }
  }
  .load-more {
    font-size: 12px;
    line-height: 24px;
    border: 1px solid #eee;
    margin-top: 12px;
  }
</style>
