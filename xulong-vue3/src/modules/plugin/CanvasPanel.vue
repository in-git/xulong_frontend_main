<template>
  <div class="canvas-panel" v-draggable="true">
    <x-drag title="自由绘图配置" @onClose="onClose">
      Lorem ipsum dolor sit amet, consectetur adipisicing elit. Alias, aliquid
      quo consectetur ad vel in dignissimos eos suscipit. Cumque architecto
      cupiditate adipisci consequuntur quisquam consequatur, dolorem autem
      accusantium maiores qui!
    </x-drag>
  </div>
</template>

<script setup lang="ts">
import { stageConfig } from "@/store/static/stage";
import { computed, onMounted } from "vue";
import { deletePanelComponent, PanelEnum } from './bus';

/**
 * todo: 关闭当前窗口
 *
 * */
const onClose = ()=>{
  deletePanelComponent(PanelEnum.CANVAS)
}
</script>

<style lang="scss" scoped>
.canvas-panel {
  position: absolute;
  z-index: 60;
  width: 300px;
  height: 400px;
  left: 65%;
  top: calc(50% - 200px);
}
</style>
