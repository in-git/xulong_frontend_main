<template>
  <div>
    <v-item>
      <template #title>线条颜色</template>
      <el-select
        v-model="strokeColor"
        placeholder="请选择"
        size="mini"
        class="w-100"
      >
        <el-option
          v-for="item in colors"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <v-item>
      <template #title>填充颜色</template>
      <el-select v-model="fill" placeholder="请选择" size="mini" class="w-100">
        <el-option
          v-for="item in colors"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>
  </div>
</template>

<script>
import vItem from "../../component/v-item.vue";
import { setShapeInfo } from "../../mixin/store.utils";
export default {
  components: { vItem },
  name: "x-star",
  data() {
    return {
      strokeColor: "",/* 线条颜色 */
      fill: "" /* 填充颜色 */,
      colors: [
        {
          value: "red",
          label: "红色",
        },
        {
          value: "white",
          label: "白色",
        },
        {
          value: "black",
          label: "黑色",
        },
        {
          value: "transparent",
          label: "透明",
        },
      ],
    };
  },
  watch: {
    strokeColor(val) {
      setShapeInfo.call(this, "stroke", val);
    },
    fill(val) {
      console.log("fill");
      setShapeInfo.call(this, "fill", val);
    },
  },
};
</script>

<style></style>
