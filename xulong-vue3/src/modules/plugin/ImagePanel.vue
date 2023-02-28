<template>
    <div class="image-panel" v-draggable="true">
      <x-drag title="自由绘图配置" @onClose="onClose">
        Lorem ipsum dolor sit amet, consectetur adipisicing elit. Alias, aliquid
        quo consectetur ad vel in dignissimos eos suscipit. Cumque architecto
        cupiditate adipisci consequuntur quisquam consequatur, dolorem autem
        accusantium maiores qui!
      </x-drag>
    </div>
  </template>

  <script setup lang="ts">
  import { deletePanelComponent, PanelEnum } from './bus';

  /**
   * todo: 关闭当前窗口
   *
   * */
  const onClose = ()=>{
    // deletePanelComponent(PanelEnum.IMAGE_PANEL)
  }
  </script>

  <style lang="scss" scoped>
  .image-panel {
    position: absolute;
    z-index: 60;
    width: 300px;
    height: 400px;
    left: 65%;
    top: calc(50% - 200px);
  }
  </style>
