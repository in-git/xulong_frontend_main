<template>
  <div class="content-shortcut relative px-32 flex align-center">
    <ul class="flex gc-12 justify-between align-center nav-ul">
      <template v-for="(item, key) in allShapeNav" :key="key">
        <a-tooltip :content="t[item.title]">
          <li
            :key="item.title"
            class="px-2"
            @click="selectNav(item)"
            @mouseenter="item.showSubItems = true"
          >
            <!-- 底部导航 -->
            <x-icon :name="item.icon" size="18px"></x-icon>
          </li>
        </a-tooltip>
      </template>
      <!-- 分割线 -->
      <a-divider direction="vertical"></a-divider>
      <li>
        <div class="save" @click="preview">{{ t['预览'] }}</div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
  import {
    createBarcode,
    createImage,
    createQrcode,
    createText,
    createRect,
  } from '@/store/events/shape.create';
  import { IShapeNavConfigProps } from '@/interface/shape/IShape';
  import { reactive } from 'vue';
  import { IType } from '@/interface/shape/IStage';
  import { showLogin, showPreview } from '@/views/paint/layout/bus';
  import { getUserInfo } from '@/store/modules/user/utils';
  import translate from '@/hook/useTranslate';
  import XIcon from '@/components/icons/index.vue';

  const t = translate('模板模块');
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
   * 注释: 预览
   *
   * */
  const preview = () => {
    if (getUserInfo()) {
      showPreview.value = true;
    } else {
      showLogin.value = true;
    }
  };

  const allShapeNav = reactive([
    // {
    //   icon: "camera-video",
    //   title: "多媒体",
    //   showIcon: false,
    //   type: IType.SVG,
    //   hotkey: "ALT + Q",
    //   showSubItems: false,
    //   event() {
    //     mediaPlugin.value = true;
    //   },
    // },
    {
      icon: 'upc-scan',
      title: '条形码',
      showIcon: false,
      type: IType.BARCODE,
      hotkey: 'ALT + E',
      showSubItems: false,
      event() {
        createBarcode();
      },
    },
    {
      icon: 'image-alt',
      title: '图片',
      showIcon: false,
      type: IType.IMAGE,
      hotkey: 'ALT + E',
      showSubItems: false,
      event() {
        createImage();
      },
    },
    {
      icon: 'qr-code',
      title: '二维码',
      showIcon: false,
      type: IType.QRCODE,
      hotkey: 'ALT + Q',
      showSubItems: false,
      event() {
        createQrcode();
      },
    },
    {
      icon: 'square',
      title: '矩形',
      showIcon: false,
      type: IType.RECT,
      hotkey: 'ALT + R',
      showSubItems: false,
      event() {
        createRect();
      },
    },
    {
      icon: 'fonts',
      title: '文本',
      showIcon: false,
      type: IType.TEXT,
      hotkey: 'ALT + T',
      showSubItems: false,
      event() {
        createText();
      },
    },
  ]);
</script>

<style lang="scss" scoped>
  .content-shortcut {
    position: fixed;
    bottom: 60px;
    left: 50%;
    transform: translateX(-50%);
    color: var(--color-text-1);
    background: var(--color-bg-3);
    border: 1px solid #eee;
    height: 48px;
    border-radius: 24px;
    z-index: 60;
    .nav-ul {
      li {
        cursor: pointer;
        text-align: center;
      }
    }

    .save {
      background-color: $primary;
      color: white;
      width: 60px;
      line-height: 24px;
      border-radius: 2px;
    }
  }
</style>
