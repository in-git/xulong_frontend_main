<template>
  <div>
    <v-item>
      <template #title>大小</template>
      <el-select v-model="fontSize" placeholder="请选择">
        <el-option
          v-for="item in sizeList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <v-item>
      <template #title>颜色</template>

      <el-select v-model="color" placeholder="请选择" size="mini">
        <el-option
          v-for="item in colorList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <v-item>
      <template #title>背景</template>
      <el-select v-model="bgcolor" placeholder="请选择" size="mini">
        <el-option
          v-for="item in colorList"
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
import { colorList } from "../../basedata/baseconfig";
import vItem from "../../component/v-item.vue";
import { setShapeInfo } from "../../mixin/store.utils";
export default {
  components: { vItem },
  name: "x-icon",
  data() {
    return {
      fontSize: 12,
      color: "black",
      bgcolor: "white",
      colorList,
      sizeList: [],
    };
  },
  mounted() {
    Array.from({ length: 5 }, (v, k) => {
      this.sizeList.push({
        value: k * 2 + 12,
        label: k * 2 + 12,
      });
    });
  },
  watch: {
    fontSize() {
      setShapeInfo.call(this, "fontSize", this.fontSize);
    },
    color() {
      setShapeInfo.call(this, "color", this.color);
    },
    bgcolor() {
      setShapeInfo.call(this, "bgcolor", this.bgcolor);
    },
  },
};
</script>

<style>
</style>