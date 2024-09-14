<template>
  <div id="drag-parent" class="drag-parent relative w-full h-full" @mousedown="parentMousedown">
    <VueDraggable
      v-for="item in currentStage.components"
      v-show="item.show"
      :id="item.id"
      :key="item.id"
      v-model:w="item.w"
      v-model:h="item.h"
      v-model:x="item.x"
      v-model:y="item.y"
      :scale="currentStage.scale"
      :parent="item.parent"
      :z="item.z"
      :axis="item.axis"
      :min-height="item.minHeight"
      :min-width="item.minHeight"
      :disable-user-select="item.disableUserSelect"
      :lock-aspect-ratio="item.lockAspectRatio"
      :class="['drag-item']"
      class-name-active="drag-active"
      :handles="item.handles"
      :data-id="item.id"
      data-shape
      :draggable="item.draggable && !stageConfig.draggable && !item.lock && !item.edit"
      :resizable="!item.lock && item.resizable"
      @activated="activated(item)"
      @mouseup="mouseup(item)"
      @deactivated="deactivated"
      @on-contextmenu="createContextmenu(item)"
    >
      <div v-if="stageConfig.showOutline" class="auxiliary-line w-full h-full"></div>
      <!-- 矩形 -->
      <div
        v-if="item.type === 'rect'"
        data-shape="rect"
        data-contextmenu
        :style="componentStyle(item)"
      ></div>
      <!-- 视频类型 -->
      <div
        v-if="item.type === 'video'"
        data-shape
        data-contextmenu
        :style="componentStyle(item)"
        @dblclick="setVideo"
      >
        <video
          v-if="!!item.src"
          autoplay
          :width="item.w"
          :height="item.h"
          :src="item.src"
          :controls="true"
          controlslist="nodownload"
        >
          <source :key="item.src" />
        </video>
        <div v-else class="no-video w-full h-full flex justify-center items-center">上传</div>
      </div>
      <!-- 文字 -->
      <div
        v-if="item.type === 'text'"
        data-shape="text"
        :class="[item.textPosition]"
        data-contextmenu
        :style="getTextStyle(item)"
        @dblclick="onDblClick(item)"
      >
        <div
          v-if="!item.edit"
          data-contextmenu
          :style="getTextStyle(item)"
          class="w-full h-full"
          :class="[item.textPosition]"
          v-text="item.text"
        ></div>
        <textarea
          v-else
          v-model="item.text"
          data-contextmenu
          class="w-full h-full"
          :style="getTextStyle(item)"
          @blur="onTextBlur(item)"
          @focus="onTextFocus(item)"
        ></textarea>
      </div>

      <!-- 动态文字 -->
      <div
        v-if="item.type === 'd-text'"
        data-shape="text"
        :class="[item.textPosition]"
        data-contextmenu
        :style="getTextStyle(item)"
        @dblclick="onDblClick(item)"
      >
        <div
          v-if="!item.edit"
          :style="getTextStyle(item)"
          class="w-full h-full"
          :class="[item.textPosition]"
          data-contextmenu
        >
          {{ item.text }}
        </div>
        <textarea
          v-else
          v-model="item.text"
          data-contextmenu
          class="w-full h-full"
          :style="getTextStyle(item)"
          @blur="onTextBlur(item)"
          @focus="onTextFocus(item)"
        ></textarea>
      </div>

      <!-- 二维码 -->
      <div
        v-if="item.type === 'qrcode'"
        data-shape="qrcode"
        :style="(componentStyle(item), { backgroundImage: `url(${item.src})` })"
        class="w-full h-full bgimage"
        data-contextmenu
      ></div>
      <!-- 动态二维码 -->
      <div
        v-if="item.type === 'd-qrcode'"
        data-shape="qrcode"
        class="d-qrcode w-full h-full flex justify-center items-center"
        data-contextmenu
        :style="componentStyle(item)"
      >
        <QrcodeOutlined class="w-full h-full" style="pointer-events: none; color: black" />
      </div>
      <!-- 条形码 -->
      <div
        v-if="item.type === 'barcode'"
        data-shape="barcode"
        data-contextmenu
        :style="
          (componentStyle(item),
          {
            backgroundImage: `url(${item.src})`,
          })
        "
        class="w-full h-full bg-init"
      ></div>
      <!-- 动态条形码 -->
      <div
        v-if="item.type === 'd-barcode'"
        data-shape="d-barcode"
        class="flex justify-center items-center d-barcode"
        :style="componentStyle(item)"
        data-contextmenu
      ></div>
      <!-- 图片 -->
      <div
        v-if="item.type === 'image'"
        :style="componentStyle(item)"
        data-shape="image"
        data-contextmenu
      >
        <!-- 没有图片 -->
        <div
          v-if="!item.cacheSrc"
          class="flex justify-center items-center no-image"
          data-contextmenu
          @dblclick="setImage"
        >
          <div data-contextmenu>上传</div>
        </div>
        <div v-else :style="{ transform: `rotate(${item.rotate}deg)` }" @dblclick="setImage">
          <img :src="item.cacheSrc" data-contextmenu :width="item.w" :height="item.h" />
        </div>
      </div>
      <!-- 动态图片 -->
      <div
        v-if="item.type === 'd-image'"
        data-shape="image"
        class="flex justify-center items-center"
        data-contextmenu
        :style="componentStyle(item)"
      >
        <FileImageOutlined
          style="pointer-events: none; color: black"
          data-contextmenu
          class="w-full h-full"
          name="image-alt"
        ></FileImageOutlined>
      </div>
      <!-- 动态视频 -->
      <div
        v-if="item.type === 'd-video'"
        data-shape="video"
        class="flex justify-center items-center"
        data-contextmenu
        :style="componentStyle(item)"
      >
        <VideoCameraOutlined
          style="pointer-events: none; color: black"
          data-contextmenu
          name="image-alt"
        ></VideoCameraOutlined>
      </div>
    </VueDraggable>
    <!-- position -->
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import '../../style/shape.scss';
import { setImage, setVideo } from './shape-config/image.event';
import { getTextStyle, onDblClick, onTextBlur, onTextFocus } from './shape-config/text.event';
import type { CSSProperties } from 'vue';
import { currentShape, addIdInSet } from '../../data/shapes';
import { setComponentMode, stageConfig, propMode, currentStage } from '../../data/stage';
import { updateShape } from '../../event/shape.actions';
import type { IShapeProps } from '../../types/IShape';
import { setMenuData, shapeContextmenu } from '../../data/contextmenu';
import { FileImageOutlined, QrcodeOutlined, VideoCameraOutlined } from '@ant-design/icons-vue';

/**
 * 注释: 激活触发
 *
 * */
const activated = (item: IShapeProps) => {
  currentShape.value = item;
  addIdInSet(item);
  /* 设置成组件模式 */
  setComponentMode();
  stageConfig.value.showSize = true;
};

/**
 * 注释: 鼠标抬起触发
 *
 * */
const mouseup = (item: any) => {
  updateShape(currentShape.value);
};
/**
 * 注释: 失焦触发
 *
 * */
const deactivated = () => {
  stageConfig.value.showSize = false;
};
/**
 * 注释:主要用于显示边框
 *
 * */
const componentStyle = (item: IShapeProps): CSSProperties => {
  return {
    outlineColor: item.borderColor,
    border: item.hasBorder ? `1px solid ${item.borderColor} !important` : 'none',
    backgroundColor: item.bgcolor,
  };
};

/**
 * 注释: 创建组件的右键菜单
 *
 * */
const createContextmenu = (shape: IShapeProps) => {
  currentShape.value = shape;
  setMenuData(shapeContextmenu.value);
};

const parentMousedown = (e: MouseEvent) => {
  const target = e.target as HTMLElement;
  propMode.value = target.id === 'drag-parent';
};
</script>

<script lang="ts"></script>

<style lang="scss" scoped></style>
