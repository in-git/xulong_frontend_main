<template>
  <div
    class="layout-content w-100 relative"
    @mousedown="mousedown"
    ref="parentDom"
    @wheel="wheel"
  >
    <div
      :left="offset.left"
      :top="offset.top"
      :style="style"
      class="canvas relative"
    >
      <div v-show="stageConfig.showRule">
        <HorizontalRule :width="stageConfig.w" />
        <VerticalRule :height="stageConfig.h" />
      </div>
      <DragVue />

      <!-- 框选区域 -->
      <div
        class="selection"
        :style="selectionStyle"
        v-show="selectionConfig.show"
        ref="selection"
      ></div>

      <!-- 拖拽容器，当框选中多个元素后显示 -->
      <div
        :style="containerStyle"
        v-show="dragBoxConfig.show"
        class="drag-container"
        @mousedown="containerMousedown"
      ></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { IShapeProps } from "@/interface/shape/IShape";
import { findShapeById } from "@/store/events/shape.actions";
import {
  dragBoxConfig,
  mouseDirection,
  mutipleSelectMode,
  selectSet,
  showHandler,
} from "@/store/shapes";
import { stageConfig } from "@/store/stage";
import { collide, range } from "@/utils/utils";
import { computed, onMounted, onUnmounted, ref, watch } from "vue";
import DragVue from "./DragVue.vue";
import HorizontalRule from "./rules/HorizontalRule.vue";
import VerticalRule from "./rules/VerticalRule.vue";

const offset = ref({
  left: 0,
  /* 偏移量 */
  top: 0,
  /* 子组件最大能拖拽到的值 */
  maxWidth: 0,
  /* 偏移原点 */
  ox: 0,
  oy: 0,
});
/**
 * todo:  框选区域
 *
 * */
/* 框选的dom */
const selection = ref();

/* 框选样式 */
const selectionConfig = ref({
  left: 0,
  top: 0,
  width: 0,
  height: 0,
  show: false,
});
/**
 * todo: 当键盘按下的时候才能拖拽
 *
 * */

const parentDom = ref();
const keydown = (e: KeyboardEvent) => {
  if (e.key == " ") {
    stageConfig.value.draggable = true;
  }
};
const keyup = (e: KeyboardEvent) => {
  if (e.key == " ") {
    stageConfig.value.draggable = false;
  }
};
/**
 * todo: 1. 滚动放大
 *       2. 控制手柄大小
 *
 * */
/**
 * todo: 设置手柄大小
 *
 * */
const setHandleScale = () => {
  /* 缩放手柄 */
  var handlers = document.querySelectorAll(
    ".handle-tl , .handle-tr , .handle-bl,.handle-br"
  );
  Array.from(handlers).forEach((dom) => {
    var el = dom as HTMLElement;
    let size = 12;
    if (12 / stageConfig.value.scale >= 12) {
      size = 12;
    } else {
      size = 12 / stageConfig.value.scale;
    }
    el.style.width = size + "px";
    el.style.height = size + "px";
  });
};
const wheel = (e: WheelEvent) => {
  e.preventDefault();
  dragBoxConfig.value.show = false;
  if (e.deltaY > 0) {
    if (stageConfig.value.scale < 3) {
      stageConfig.value.scale += 0.05;
    } else {
      stageConfig.value.scale = 3;
    }
  } else {
    if (stageConfig.value.scale > 0.5) {
      stageConfig.value.scale -= 0.05;
    }
  }
  setHandleScale();
  offset.value.ox = e.x;
  offset.value.oy = e.y;
};

/* 初始化居中，监听键盘事件 */
onMounted(() => {
  /* 设置父容器的基本信息 */
  var parent = parentDom.value as HTMLDivElement;
  if (!parent) return;
  setChildCenter();
  setHandleScale();
  window.addEventListener("keydown", keydown);
  window.addEventListener("keyup", keyup);
});
/* 移除事件 */
onUnmounted(() => {
  window.removeEventListener("keydown", keydown);
  window.removeEventListener("keydown", keyup);
});
/**
 * todo: 设置子元素居中
 *
 * */
const setChildCenter = () => {
  var parent = parentDom.value as HTMLDivElement;
  if (!parent) return;
  var parentRect = parent.getBoundingClientRect();
  offset.value.left = parentRect.width / 2 - stageConfig.value.w / 2;
  offset.value.top = parentRect.height / 2 - stageConfig.value.h / 2;

  offset.value.maxWidth = parentRect.width;
};

/**
 * todo: 框选逻辑
 *
 * */
const mousedown = (event: MouseEvent) => {
  /* 释放手柄 */
  showHandler.value = false;
  let ox = event.x - offset.value.left;
  let oy = event.y - offset.value.top;
  var target = event.target as HTMLElement;
  var isInTheDragBox = target.closest(".draggable");
  var allowToSelect = target.closest(".drag-container");
  /* 如果是点在图形里面就取消框选 */
  if (!stageConfig.value.draggable) {
    /* 框选逻辑 */
    mutipleSelectMode.value = true; //打开多选,鼠标抬起关闭多选

    /* 当没有点击到框选容器上，就关闭框选容器 */
    if (!allowToSelect) {
      dragBoxConfig.value.show = false;
      selectionConfig.value.left = event.x;
      selectionConfig.value.top = event.y;
      if (!isInTheDragBox) {
        selectSet.value.clear();
      }
    }
  }
  /* 鼠标拖拽 */
  const mousemove = (evt: MouseEvent) => {
    /* 当鼠标不在组件中点击才能进行框选 */
    if (!isInTheDragBox && !allowToSelect && selectionConfig.value.width > 5) {
      selectionConfig.value.show = true;
    }

    /* shift水平拖拽 */
    if (Math.abs(evt.y - event.y) > 50) {
      mouseDirection.value = true;
    }
    if (Math.abs(evt.x - event.x) > 50) {
      mouseDirection.value = false;
    }

    /* 整个画布拖拽的逻辑 */
    if (stageConfig.value.draggable) {
      offset.value.top = range(
        evt.y - oy,
        0,
        innerHeight - stageConfig.value.h
      );
      offset.value.left = range(
        evt.x - ox,
        0,
        offset.value.maxWidth - stageConfig.value.w
      );
    } else {
      /* 框选的逻辑 */
      var offsetX = evt.x - event.x;
      var offsetY = evt.y - event.y;
      if (offsetX > 0) {
        selectionConfig.value.width = evt.x - event.x;
        selectionConfig.value.left = event.x;
      } else {
        selectionConfig.value.left = evt.x;
        selectionConfig.value.width = Math.abs(evt.x - event.x);
      }
      if (offsetY > 0) {
        /* 很关键的一步，当从上面滑动到下面时，坐标发生改变,需要把坐标重置到原点
           利用闭包的特性，可以直接访问鼠标按下的坐标原点
           x，y轴都需要同样的处理
           否则高速移动出现坐标不一致
        */
        selectionConfig.value.top = event.y;
        selectionConfig.value.height = evt.y - event.y;
      } else {
        selectionConfig.value.top = evt.y;
        selectionConfig.value.height = Math.abs(evt.y - event.y);
      }

      var list = document.querySelectorAll("[data-id]");
      var selectionDom = selection.value as HTMLDivElement;
      var { scale } = stageConfig.value;
      Array.from(list).forEach((dom) => {
        var { x, y, width, height } = dom.getBoundingClientRect();
        var {
          x: x1,
          y: y1,
          width: w1,
          height: h1,
        } = selectionDom.getBoundingClientRect();
        var subRect = {
          x: scale * x,
          y: scale * y,
          width: scale * width,
          height: scale * height,
        };
        var selectionRect = {
          x: scale * x1,
          y: scale * y1,
          width: scale * w1,
          height: scale * h1,
        };
        /* 碰撞检测，如果碰到了，就加入到选中的集合中 */
        var isCollision = collide(subRect, selectionRect);
        /* 当检测到冲突 */
        var id = dom.getAttribute("data-id");
        if (!id) return;
        var current = findShapeById(id);
        if (!current) return;
        if (isCollision) {
          selectSet.value.add(id);
          // current.lock = true;
          showHandler.value = true;
        } else {
          // current.lock = false;
          /* 保留位置 */
          // selectSet.value.delete(id);
        }
      });
    }
  };
  const mouseup = (evt: MouseEvent) => {
    /* 清空宽高，不然下次点击会显示出来 */
    selectionConfig.value.width = 0;
    selectionConfig.value.height = 0;
    selectionConfig.value.show = false; /* 隐藏框选框 */
    mutipleSelectMode.value = false; /* 释放多选 */

    var selectItems = Array.from(selectSet.value);
    let attrList: Array<IShapeProps> = [];
    selectItems.forEach((id) => {
      var shape = findShapeById(id);
      if (!shape) return;
      attrList.push(shape);
    });
    var { scale } = stageConfig.value;
    /* 获取所有的属性 */
    var minXSet = attrList.reduce((arr, item, key) => {
      arr.push(item.x * scale);
      return arr;
    }, [] as any);
    var maxXSet = attrList.reduce((arr, item, key) => {
      arr.push((item.x + item.w) * scale);
      return arr;
    }, [] as any);
    var minYSet = attrList.reduce((arr, item, key) => {
      arr.push(item.y * scale);
      return arr;
    }, [] as any);
    var maxYSet = attrList.reduce((arr, item, key) => {
      arr.push((item.y + item.h) * scale);
      return arr;
    }, [] as any);
    dragBoxConfig.value.left = Math.min(...minXSet);
    dragBoxConfig.value.width = Math.max(...maxXSet) - Math.min(...minXSet);
    dragBoxConfig.value.top = Math.min(...minYSet);
    dragBoxConfig.value.height = Math.max(...maxYSet) - Math.min(...minYSet);

    /* 打开框选容器 */
    if (selectSet.value.size >= 2) {
      dragBoxConfig.value.show = true;
    } else {
      dragBoxConfig.value.show = false;
    }
    window.removeEventListener("mouseup", mouseup);
    window.removeEventListener("mousemove", mousemove);
  };
  window.addEventListener("mousemove", mousemove);
  window.addEventListener("mouseup", mouseup);
};

/**
 * todo: 框选容器被按下,准备拖拽
 * 提示：逻辑复杂,尽量别优化改动
 *      变量不可解构,否则不能检测到动态改变的宽高
 *
 * */
const containerMousedown = (event: MouseEvent) => {
  var { w, h, scale } = stageConfig.value;
  var { left, width, height, top } = dragBoxConfig.value;
  var offsetList = Array.from(selectSet.value).map((id) => {
    var item = findShapeById(id) as any;
    return {
      x: item.x,
      y: item.y,
      ox: item.x - left / scale,
      oy: item.y - top / scale,
    };
  });
  const mousemove = (evt: MouseEvent) => {
    let mx = evt.x - event.x;
    let my = evt.y - event.y;
    var ox = mx + left;
    var oy = my + top;

    dragBoxConfig.value.left = range(
      ox,
      0,
      stageConfig.value.w * scale - width
    );
    dragBoxConfig.value.top = range(
      oy,
      0,
      stageConfig.value.h * scale - height
    );

    var items = Array.from(selectSet.value);

    items.forEach((id, index) => {
      var current = findShapeById(id);
      if (!current) return;
      var cx = mx / scale + offsetList[index].x;
      var cy = my / scale + offsetList[index].y;
      var minx = offsetList[index].ox;
      var miny = offsetList[index].oy;
      current.x = range(cx, minx, w - width / scale + offsetList[index].ox);
      current.y = range(cy, miny, h - height / scale + offsetList[index].oy);
    });
  };

  const mouseup = () => {
    window.removeEventListener("mouseup", mouseup);
    window.removeEventListener("mousemove", mousemove);
  };
  window.addEventListener("mousemove", mousemove);
  window.addEventListener("mouseup", mouseup);
};

/**
 * todo: watch监听属性
 *
 * */

/* 监听框选内容 */
watch(selectSet.value, (value) => {
  if (value.size === 0) {
    dragBoxConfig.value.show = false;
  }
});
/**
 * todo: 核心样式
 *
 * */
const style = computed(() => {
  return {
    width: stageConfig.value.w + "px",
    height: stageConfig.value.h + "px",
    left: offset.value.left / stageConfig.value.scale + "px",
    top: offset.value.top / stageConfig.value.scale + "px",
    zoom: stageConfig.value.scale,
    backgroundColor: stageConfig.value.backgroundColor,
  };
});

const selectionStyle = computed(() => {
  return {
    left: selectionConfig.value.left / stageConfig.value.scale + "px",
    top: selectionConfig.value.top / stageConfig.value.scale + "px",
    width: selectionConfig.value.width / stageConfig.value.scale + "px",
    height: selectionConfig.value.height / stageConfig.value.scale + "px",
  };
});
const containerStyle = computed(() => {
  return {
    left: dragBoxConfig.value.left / stageConfig.value.scale + "px",
    top: dragBoxConfig.value.top / stageConfig.value.scale + "px",
    width: dragBoxConfig.value.width / stageConfig.value.scale + "px",
    height: dragBoxConfig.value.height / stageConfig.value.scale + "px",
  };
});
</script>

<style lang="scss" scoped>
.layout-content {
  background-color: #f8f8f8;
  min-width: 750px;
  overflow: hidden;
  width: 100%;
}
.canvas {
  position: absolute;
}
// 框选样式
.selection,
.drag-container {
  border: 1px solid $primary;
  background-color: #006eff15;
  position: fixed;
}
.drag-container {
  position: absolute;
}
</style>
