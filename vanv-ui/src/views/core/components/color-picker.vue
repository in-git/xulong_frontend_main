<template>
  <div>
    <div class="_color_picker_ py-1">
      <ul class="flex justify-between px-4">
        <li
          v-for="item in list"
          :key="item.value"
          :style="{ backgroundColor: item.display }"
          :class="[
            'cursor-pointer',
            'flex flex-s',
            item.display == 'transparent' ? 'mask' : '',
          ]"
          @click="selectColor(item)"
        >
          <div
            :class="{ active: active == item.value }"
            :style="{
              backgroundColor:
                item.display === 'white' || item.display === 'transparent'
                  ? '#2b2d42'
                  : 'white',
            }"
          ></div>
        </li>
      </ul>
    </div>
  </div>
</template>

<script>
import { colorList } from "../data/common";
export default {
  /* 当前选中的颜色 */
  props: {
    active: {},
  },
  data() {
    return {
      list: colorList,
    };
  },
  methods: {
    /* 点击选择颜色  */
    selectColor(item) {
      // 父组件调用  :color.sync="color"
      this.$emit("update:color", item.value);
    },
  },
};
</script>

<style lang="scss" scoped>
._color_picker_ {
  background-color: #4d4d4d17;
  border-radius: 5px;

  li {
    border-radius: 50%;
    height: 20px;
    width: 20px;
    &:hover {
      filter: brightness(150%);
    }
  }
}
div.active {
  border-radius: 50%;
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.mask {
  border: 1px solid #999;
}
</style>