<template>
  <div
    id="drag-parent"
    class="drag-parent relative w-100 h-100"
    @mousedown="parentMousdown"
  >
    <!-- <PositionInfo
      v-show="
        stageConfig.showSize &&
        !dragBoxConfig.show &&
        shapeList.length !== 0
      "
    /> -->
    <DynoItem
      v-for="item in currentStage.components"
      v-show="item.show"
      :id="item.id"
      :key="item.id"
      :w="item.w"
      :h="item.h"
      :scale="currentStage.scale"
      :x="item.x"
      :y="item.y"
      :parent="item.parent"
      :z="item.z"
      :axis="item.axis"
      :min-height="item.minHeight"
      :min-width="item.minHeight"
      :disable-user-select="item.disableUserSelect"
      :active="selectSet.has(item.id)"
      :prevent-deactivation="item.preventDeactivation"
      :lock-aspect-ratio="item.lockAspectRatio"
      :grid="item.grid"
      :class="['drag-item']"
      class-name-active="drag-active"
      :handles="item.handles"
      :data-id="item.id"
      data-shape
      :draggable="
        item.draggable && !stageConfig.draggable && !item.lock && !item.edit
      "
      :resizable="!item.lock && item.resizable"
      @activated="activated(item)"
      @mouseup="mouseup(item)"
      @dragging="dragging"
      @resizing="onResize"
      @deactivated="deactivated"
      @resize-stop="resizeStop"
      @onContextmenu="createContextmenu(item)"
    >
      <div
        v-if="stageConfig.showOutline"
        class="auxiliary-line w-100 h-100"
      ></div>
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
        @dblclick="uploadVideo"
      >
        <video
          v-if="!!item.src"
          autoplay
          :width="item.w"
          :height="item.h"
          :src="item.src"
        >
          <source :key="item.src" />
        </video>
        <div v-else class="no-video w-100 h-100 flex flex-s">
          {{ t['上传'] }}
        </div>
      </div>
      <!-- 文字 -->
      <div
        v-if="item.type === 'text'"
        data-shape="text"
        :class="[item.textPosition]"
        data-contextmenu
        :style="getTextStyle(item)"
        @dblclick="onDblClick(item)"
        @keydown="onTextKeyDown(item.id)"
      >
        <div
          v-if="!item.edit"
          data-contextmenu
          :style="getTextStyle(item)"
          class="w-100 h-100"
          :class="[item.textPosition]"
          v-text="item.text"
        ></div>
        <textarea
          v-else
          v-model="item.text"
          v-focus
          v-noPaste
          data-contextmenu
          class="w-100 h-100"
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
        @keydown="onTextKeyDown(item.id)"
      >
        <div
          v-if="!item.edit"
          :style="getTextStyle(item)"
          class="w-100 h-100"
          :class="[item.textPosition]"
          data-contextmenu
          v-text="item.text"
        ></div>
        <textarea
          v-else
          v-model="item.text"
          v-focus
          v-noPaste
          data-contextmenu
          class="w-100 h-100"
          :style="getTextStyle(item)"
          @blur="onTextBlur(item)"
          @focus="onTextFocus(item)"
        ></textarea>
      </div>
      <!-- SVG -->
      <div
        v-if="item.type === 'svg'"
        :key="item.src"
        data-shape="svg"
        :style="(svgStyle(item), componentStyle(item))"
        data-contextmenu
      >
        <SvgContainer
          :type="item.child.type"
          :child="item.child"
          :width="item.w"
          :height="item.h"
          :stroke="item.stroke"
          :fill="item.fill"
          :stroke-width="item.strokeWidth"
        />
      </div>
      <!-- canvas -->
      <!-- <div v-if="item.type === 'canvas'" data-shape="canvas">
        <canvas :width="item.w" :height="item.h"></canvas>
      </div> -->
      <!-- 二维码 -->
      <div
        v-if="item.type === 'qrcode'"
        data-shape="qrcode"
        :style="(componentStyle(item), { backgroundImage: `url(${item.src})` })"
        class="w-100 h-100 bgimage"
        data-contextmenu
      ></div>
      <!-- 动态二维码 -->
      <div
        v-if="item.type === 'd-qrcode'"
        data-shape="qrcode"
        class="d-qrcode w-100 h-100 flex flex-s"
        data-contextmenu
        :style="componentStyle(item)"
      >
        <IconQrcode
          class="w-100 h-100"
          style="pointer-events: none; color: black"
        />
      </div>
      <!-- 条形码 -->
      <div
        v-if="item.type === 'barcode'"
        data-shape="barcode"
        data-contextmenu
        :style="(componentStyle(item), { backgroundImage: `url(${item.src})` })"
        class="w-100 h-100 bg-init"
      ></div>
      <!-- 动态条形码 -->
      <div
        v-if="item.type === 'd-barcode'"
        data-shape="d-barcode"
        class="flex flex-s d-barcode"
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
          class="text-12 flex flex-s no-image"
          data-contextmenu
          @dblclick="uploadFile('image/*')"
        >
          <div data-contextmenu>{{ t['上传'] }}</div>
        </div>
        <div
          v-else
          :style="{ transform: `rotate(${item.rotate}deg)` }"
          @dblclick="uploadFile('image/*')"
        >
          <img
            :src="item.cacheSrc"
            data-contextmenu
            :width="item.w"
            :height="item.h"
          />
        </div>
      </div>
      <!-- 动态图片 -->
      <div
        v-if="item.type === 'd-image'"
        data-shape="image"
        class="flex flex-s"
        data-contextmenu
        :style="componentStyle(item)"
      >
        <IconImage
          style="pointer-events: none; color: black"
          data-contextmenu
          class="w-100 h-100"
          name="image-alt"
        ></IconImage>
      </div>
    </DynoItem>
    <!-- position -->

    <!-- subline -->
    <SublineVue
      v-show="stageConfig.showSubline && currentShape.id && !dragBoxConfig.show"
    />
  </div>
</template>

<script setup lang="ts">
  import { DynoItem } from '@/components/drag-vue/index';

  import {
    currentStage,
    propMode,
    setComponentMode,
    setHandleScale,
    stageConfig,
  } from '@/data/bus/stage';
  import {
    dragBoxConfig,
    addIdInSet,
    currentShape,
    selectSet,
  } from '@/data/bus/shapes';
  import { IShapeProps } from '@/interface/shape/IShape';
  import { updateShape } from '@/store/events/shape.actions';
  import { filterBoolean } from '@/utils/utils';
  import { CSSProperties, nextTick } from 'vue';
  import { setMenuData } from '@/plugins/contextmenu/contextmenu';
  import { shapeContextmenu } from '@/data/shapes/contextmenu';
  import translate from '@/hook/useTranslate';
  import SvgContainer from './SvgContainer.vue';
  import SublineVue from './SublineVue.vue';
  import PositionInfo from './PositionInfo.vue';
  import { uploadFile } from './shape-config/image.event';
  import { uploadVideo } from './shape-config/video.event';
  import { svgStyle } from './shape-config/svg.event';
  import {
    getTextStyle,
    onTextBlur,
    onDblClick,
    onTextKeyDown,
    onTextFocus,
  } from './shape-config/text.event';

  const t = translate('模板模块');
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
   * 注释: 拖拽触发
   *
   * */
  const dragging = (x: number, y: number) => {
    currentShape.value.x = Math.ceil(x);
    currentShape.value.y = Math.ceil(y);
  };

  /**
   * 注释: 调整大小结束
   *
   * */
  const resizeStop = (x: number, y: number, w: number, h: number) => {
    // const { type } = currentShape.value;
    // if (type === "qrcode" || type === "d-qrcode") {
    //   currentShape.value.size = (w + h) / 2;
    // }
  };
  /**
   * 注释: 鼠标抬起触发
   *
   * */
  const mouseup = (item: any) => {
    // currentShape.value.resizable = true;
    nextTick(() => {
      setHandleScale();
    });
    if (currentShape.value.x < 0) {
      currentShape.value.x = 0;
    }
    if (currentShape.value.y < 0) {
      currentShape.value.y = 0;
    }
    updateShape(currentShape.value);
  };
  /**
   * 注释: 调整大小触发
   *
   * */
  const onResize = (
    left: number,
    top: number,
    width: number,
    height: number
  ) => {
    currentShape.value.x = Math.ceil(left);
    currentShape.value.y = Math.ceil(top);
    currentShape.value.w = Math.ceil(width);

    currentShape.value.h = Math.ceil(height);
    if (currentShape.value.lockAspectRatio) {
      currentShape.value.w = width;
      currentShape.value.h = height;
      // eslint-disable-next-line no-restricted-globals
      if (isNaN(width) || isNaN(height)) {
        currentShape.value.h = height;
        currentShape.value.w = height;
      }
    }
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
      border: item.hasBorder
        ? `1px solid ${item.borderColor} !important`
        : 'none',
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

  const parentMousdown = (e: MouseEvent) => {
    const target = e.target as HTMLElement;
    propMode.value = target.id === 'drag-parent';
  };
</script>

<script lang="ts">
  export default {
    components: {
      DynoItem,
      SublineVue,
      SvgContainer,
    },
  };
</script>

<style lang="scss" scoped></style>
