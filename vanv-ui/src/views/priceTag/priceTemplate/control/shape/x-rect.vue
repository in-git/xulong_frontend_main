<template>
  <div>
    <el-divider content-position="left">
      <span class="text-small">主要配置</span>
    </el-divider>
    <!-- ******* -->
    <!-- 背景颜色 -->
    <!-- ******* -->
    <v-item>
      <template #title> 背景颜色 </template>
      <el-select
        v-model="bgcolor"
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

    <el-divider content-position="left">
      <span class="text-small">边框配置</span>
    </el-divider>

    <!-- ******* -->
    <!-- 边框颜色 -->
    <!-- ******* -->
    <v-item>
      <template #title> 边框颜色 </template>
      <el-select
        v-model="borderConfig.borderColor"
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

    <!-- ******* -->
    <!-- 边框样式 -->
    <!-- ******* -->
    <v-item>
      <template #title> 边框样式 </template>
      <el-select
        v-model="borderConfig.borderStyle"
        placeholder="请选择"
        size="mini"
        class="w-100"
      >
        <el-option
          v-for="item in borderStyle"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <v-item>
      <template #title> 边框宽度 </template>
      <el-input-number
        v-model="borderConfig.borderWidth"
        size="mini"
        class="w-100"
        :min="0"
        :max="10"
      ></el-input-number>
    </v-item>

    <v-item>
      <template #title> 边框圆角 </template>
      <el-slider
        v-model="borderConfig.borderRadius"
        size="mini"
        class="w-100"
        :min="0"
        :max="10"
      ></el-slider>
    </v-item>

    <v-item>
      <template #title> 颜色选择 </template>
      <el-color-picker
        v-model="bgcolor"
        size="mini"
        class="w-100"
      ></el-color-picker>
    </v-item>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import AlignPicker from "../../component/align-picker.vue";
import colorPicker from "../../component/color-picker.vue";
import VItem from "../../component/v-item.vue";
import { setShapeInfo } from "../../mixin/store.utils";

export default {
  name: "x-rect",
  components: { colorPicker, AlignPicker, VItem },
  VItemmputed: {
    ...mapGetters(["activeObject", "rect"]),
  },
  watch: {
    /* 背景颜色 */
    bgcolor(config) {
      setShapeInfo.call(this, "bgcolor", config);
    },

    /* 对齐 */
    align(config) {
      setShapeInfo.call(this, {
        textPosition: config.class,
      });
    },
    "borderConfig.borderColor"(config) {
      setShapeInfo.call(this, "borderColor", config);
    },
    "borderConfig.borderStyle"(config) {
      setShapeInfo.call(this, "borderStyle", config);
    },
    "borderConfig.borderWidth"(config) {
      setShapeInfo.call(this, "borderWidth", config);
    },
    "borderConfig.borderRadius"(config) {
      setShapeInfo.call(this, "borderRadius", config);
    },
  },
  data() {
    return {
      bgcolor: "white",
      borderColor: "black",
      borderConfig: {
        borderStyle: "solid",
        borderColor: "black",
        borderWidth: 1,
        borderRadius: 0,
      },
      align: {},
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
      borderStyle: [
        {
          value: "solid",
          label: "实线",
        },
        {
          value: "dashed",
          label: "虚线",
        },
        {
          value: "dotted",
          label: "点线",
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
.rect-wrap {
  background-color: #ebebeb4b;
}
.title {
  margin-bottom: var(--content-padding);
  color: var(--title-color);
  font-size: 14px;
  font-weight: bold;
}
input {
  border: none;
  outline: none;
  width: 100%;
  padding: 10px 2px;
}
</style>