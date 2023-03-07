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
            { active: active == item.value },
          ]"
          @click="selectColor(item)"
        >
          <i class="el-icon-check text-bold" v-if="active == item.value"></i>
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
  background-color: #f8f8f8;
  border: 1px solid #eee;
  border-radius: 2px;

  li {
    border-radius: 2px;
    height: 16px;
    width: 16px;
    border: 1px solid #000;
  }
  .active {
    border-radius: 50% !important;
    color: #00d5f1b6;
  }
}

.mask {
  border: 1px solid #999;
}
</style>