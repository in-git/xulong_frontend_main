<template>
  <div class="position-relative h-100">
    <div
      class="canvas grid_line"
      :class="{ rotate }"
      :style="comStageConfig"
      @drop="drop"
      @mouseup="cancelDefault"
      @dragover="cancelDefault"
      id="html2canvas"
      ref="canvas"
      :key="refresh"
    >
      <vue-draggable-resizable
        :scale-ratio="stageConfig.scale"
        :handles="v.handles"
        :w="v.width"
        :h="v.height"
        @dragging="onDrag"
        @resizing="onResize"
        @activated="onActivated(v, k)"
        @contextmenu="contextmenu(v, k)"
        :draggable="v.draggable"
        :parent="true"
        @refLineParams="getRefLineParams"
        :snap="true"
        :snap-tolerance="5"
        v-for="(v, k) in templateJSON"
        :key="k"
        :class="[
          'draggable-resizable',
          { active: v.active },
          `class-${v.class}`,
        ]"
        :x="v.x"
        :y="v.y"
        ref="items"
        :grid="v.grid"
        :min-height="v.minHeight"
        :min-width="v.minWidth"
        :lockAspectRatio="v.lockAspectRatio"
        :prevent-deactivation="false"
        v-show="v.show"
        :data-key="k"
        :z="v.z"
        :id="v.id"
        :maxHeight="v.maxHeight"
        :maxWidth="v.maxWidth"
        :scale="v.scale"
      >
        <!-- data-type :用于监听事件区分 DIV -->
        <!-- 矩形 -->
        <div
          v-if="v.class === 'rect'"
          :data-type="v.class"
          :style="rectStyle(v)"
        ></div>
        <!-- 图形 -->
        <div
          class="image"
          v-if="v.class === 'image'"
          :data-type="v.class"
          v-show="v.show"
        >
          <img :src="v.src" class="w-100 h-100" v-show="v.src.length > 0" />
        </div>
        <!-- 字体 -->
        <div
          class="text h-100 w-100"
          v-if="v.class === 'text'"
          :data-type="v.class"
          :class="[v.textColor, v.bgcolor, v.alignClass]"
          :style="textStyle(v)"
        >
          {{ v.text }}
        </div>
        <!-- 二维码 -->
        <img
          :src="v.src"
          :width="v.width"
          :height="v.height"
          class="qrcode"
          v-if="v.class === 'qrcode'"
          :data-type="v.class"
        />

        <!-- 条形码 -->
        <img
          :src="v.src"
          :width="v.width"
          :height="v.height"
          class="barcode"
          v-if="v.class === 'barcode'"
          :data-type="v.class"
        />

        <!-- 图标 -->
        <div
          class="icon"
          v-if="v.class === 'icon'"
          :data-type="v.class"
          :class="[v.icon]"
          :style="iconStyle(v)"
        ></div>
        <!-- 线 -->
        <div
          class="line"
          v-if="v.class === 'line'"
          :data-type="v.class"
          :width="v.width"
          :height="v.height"
          :style="line(v)"
        ></div>
        <!-- 星形 -->
        <div
          class="star"
          v-if="v.class === 'star'"
          :data-type="v.class"
          :width="v.width"
          :height="v.height"
        >
          <svg
            :width="v.width"
            :height="v.height"
            viewBox="0 0 40 40"
            xmlns="http://www.w3.org/2000/svg"
            :transform="`scale(${v.scale})`"
          >
            <path
              d="M18.208 5.80002C18.3731 5.46509 18.6286 5.18305 18.9456 4.98583C19.2627 4.78861 19.6286 4.68408 20.002 4.68408C20.3754 4.68408 20.7413 4.78861 21.0584 4.98583C21.3754 5.18305 21.631 5.46509 21.796 5.80002L25.656 13.62L34.29 14.876C34.6594 14.9297 35.0064 15.0856 35.2918 15.3262C35.5772 15.5668 35.7895 15.8825 35.9048 16.2375C36.0201 16.5926 36.0337 16.9728 35.9442 17.3351C35.8546 17.6975 35.6654 18.0276 35.398 18.288L29.15 24.376L30.626 32.976C30.689 33.3438 30.6479 33.7219 30.5073 34.0676C30.3666 34.4132 30.1321 34.7126 29.8302 34.9319C29.5282 35.1512 29.171 35.2817 28.7988 35.3086C28.4266 35.3355 28.0543 35.2577 27.724 35.084L20.004 31.024L12.28 35.084C11.9496 35.2573 11.5773 35.3347 11.2053 35.3075C10.8332 35.2803 10.4761 35.1496 10.1744 34.9301C9.87276 34.7106 9.63849 34.4111 9.4981 34.0654C9.35772 33.7197 9.31681 33.3417 9.38001 32.974L10.854 24.376L4.60601 18.288C4.33861 18.0276 4.14942 17.6975 4.05986 17.3351C3.9703 16.9728 3.98393 16.5926 4.09922 16.2375C4.21451 15.8825 4.42685 15.5668 4.71222 15.3262C4.9976 15.0856 5.34461 14.9297 5.71401 14.876L14.348 13.622L18.208 5.79802V5.80002Z"
              :fill="v.fill"
              :stroke="v.stroke"
            />
          </svg>
        </div>
        <!-- 圆形 -->
        <div
          class="circle"
          v-if="v.class === 'circle'"
          :data-type="v.class"
          :width="v.width"
          :height="v.height"
        >
          <svg
            :width="v.width"
            :height="v.height"
            viewBox="0 0 80 80"
            fill="none"
            xmlns="http://www.w3.org/2000/svg"
          >
            <circle
              cx="40"
              cy="40"
              r="39.5"
              :fill="v.fill"
              :stroke="v.stroke"
            />
          </svg>
        </div>
        <!-- 心形 -->
        <div
          class="heart"
          v-if="v.class === 'heart'"
          :data-type="v.class"
          :width="v.width"
          :height="v.height"
        >
          <svg
            :width="v.width"
            :height="v.height"
            viewBox="0 0 40 40"
            xmlns="http://www.w3.org/2000/svg"
          >
            <path
              d="M36.0547 11.0782C35.5311 9.8658 34.7761 8.76717 33.832 7.84378C32.8872 6.91763 31.7733 6.18163 30.5508 5.67581C29.2831 5.14922 27.9235 4.87968 26.5508 4.88284C24.625 4.88284 22.7461 5.41018 21.1133 6.40628C20.7227 6.64456 20.3516 6.90628 20 7.19143C19.6484 6.90628 19.2773 6.64456 18.8867 6.40628C17.2539 5.41018 15.375 4.88284 13.4492 4.88284C12.0625 4.88284 10.7187 5.14847 9.44922 5.67581C8.22266 6.18362 7.11719 6.91409 6.16797 7.84378C5.22264 8.76613 4.46749 9.86501 3.94531 11.0782C3.40234 12.3399 3.125 13.6797 3.125 15.0586C3.125 16.3594 3.39063 17.7149 3.91797 19.0938C4.35938 20.2461 4.99219 21.4414 5.80078 22.6485C7.08203 24.5586 8.84375 26.5508 11.0312 28.5703C14.6562 31.918 18.2461 34.2305 18.3984 34.3242L19.3242 34.918C19.7344 35.1797 20.2617 35.1797 20.6719 34.918L21.5977 34.3242C21.75 34.2266 25.3359 31.918 28.9648 28.5703C31.1523 26.5508 32.9141 24.5586 34.1953 22.6485C35.0039 21.4414 35.6406 20.2461 36.0781 19.0938C36.6055 17.7149 36.8711 16.3594 36.8711 15.0586C36.875 13.6797 36.5977 12.3399 36.0547 11.0782V11.0782Z"
              :fill="v.fill"
              :stroke="v.stroke"
            />
          </svg>
        </div>
        <!-- 三角形 -->
        <div
          class="triangle"
          v-if="v.class === 'triangle'"
          :data-type="v.class"
          :width="v.width"
          :height="v.height"
        >
          <svg
            :width="v.width"
            :height="v.height"
            viewBox="0 0 40 40"
            xmlns="http://www.w3.org/2000/svg"
          >
            <path
              d="M20 10L36 30L4 30L20 10Z"
              :fill="v.fill"
              :stroke="v.stroke"
            />
          </svg>
        </div>
      </vue-draggable-resizable>
      <span
        class="ref-line v-line"
        v-for="item in vLine"
        v-show="item.display"
        :style="{
          left: item.position,
          top: item.origin,
          height: item.lineLength,
        }"
        :key="item.x"
      ></span>
      <span
        class="ref-line h-line"
        v-for="item in hLine"
        v-show="item.display"
        :key="item.x"
        :style="{
          top: item.position,
          left: item.origin,
          width: item.lineLength,
        }"
      ></span>
    </div>
    <!-- <div id="svg"></div> -->
    <!-- <Contextmenu v-show="contextmenuProps.show" :left="contextmenuProps.x" :top="contextmenuProps.y"/> -->
  </div>
</template>

<script>
import data from "./data";

export default data;
</script>
<style lang="scss" scoped>
@import "./resize-style.scss";
@import "../../component/vue-draggable-resizable.css";
</style>

<style lang="scss" scoped>
.subline {
  position: absolute;
}

.v-center {
  top: 0;
  height: 100%;
  width: 0;
  left: calc(50% - 1px);
  border-left: 1px dashed var(--primary);
}
#svg {
  position: absolute;
  z-index: 10000;
  top: 0;
  width: 100%;
  height: 100%;
  left: 0;
}
.canvas {
  border: none;
}

.rotate {
  transform: rotate(0deg);
  transform-origin: center;
}

#html2canvas {
  transform-origin: 50% 50%;
  image-rendering: pixelated !important;
  position: absolute;
}
</style>
