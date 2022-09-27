<template>
  <div>
    <config-panel :title="'模板名称'">
      <el-input v-model="comStageName" placeholder="输入模板名称"></el-input>
    </config-panel>

    <config-panel :title="'选择模板尺寸'" :align="'top'" class="mt-4">
      <ul>
        <li
          class="text-center mb-4 cursor-pointer"
          v-for="(v, k) in comStageList"
          :key="k"
          :class="{ active: k === active }"
          @click="selectItem(v, k)"
        >
          <div class="flex-2">
            <span class="text-">{{ v.w }} x {{ v.h }}</span>
            <span>[{{ v.inch }}]寸</span>
          </div>
        </li>
      </ul>

      <!-- 配置 -->
      <div class="flex justify-between align-center">
        <el-checkbox v-model="custom.mode" @change="changeMode">
          <span class="text-12 text-gray">自定义尺寸</span>
        </el-checkbox>
        <el-button size="mini" type="text">
          <span v-if="count == 5" @click="more">更多</span>
          <span v-else @click="reset">收起</span>
        </el-button>
      </div>

      <div class="flex custom mt-2" v-if="custom.mode">
        <div class="flex align-center">
          <span class="text-gray">宽 </span>
          <el-input max="3000" v-model.number="custom.w"></el-input>
        </div>
        <div class="flex align-center">
          <span class="text-gray">高</span>
          <el-input max="3000" v-model.number="custom.h"></el-input>
        </div>
      </div>
    </config-panel>

    <config-panel title="适配价签颜色" :inline="true">
      <div class="flex justify-right">
        <slider-switch
          :list="deviceColorList"
          :active.sync="deviceColor"
        ></slider-switch>
      </div>
    </config-panel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import BaseContainer from "../components/base-container.vue";
import ConfigPanel from "../components/config-panel.vue";
import SliderSwitch from "../components/slider-switch.vue";
import { resetStage, setStage, stageToCenter } from "../mixin/store";

export default {
  data() {
    return {
      /* 自定义尺寸 */
      custom: {
        mode: false,
        w: 0,
        h: 0,
      },
      active: 0,
      stageList: [
        {
          w: 800,
          h: 480,
          scale: 1,
          name: "",
          inch: "7.5",
          deviceColor: "danger",
        },
        {
          w: 960,
          h: 640,
          scale: 1,
          name: "",
          inch: "10.2",
          deviceColor: "danger",
        },
        {
          w: 200,
          h: 200,
          scale: 1.5,
          name: "",
          inch: "1.54",
          deviceColor: "danger",
        },
        {
          w: 255,
          h: 122,
          scale: 1.5,
          name: "",
          inch: "2.13",
          deviceColor: "danger",
        },
        {
          w: 255,
          h: 122,
          scale: 1.5,
          name: "",
          inch: "2.13",
          deviceColor: "danger",
        },
        {
          w: 255,
          h: 122,
          scale: 1.5,
          name: "",
          inch: "2.13",
          deviceColor: "danger",
        },
      ],
      /* 价签支持显示的颜色,值是颜色首字母缩写 */
      deviceColorList: [
        {
          text: "黑白红",
          value: "黑白红",
        },
        {
          text: "黑白",
          value: "黑白",
        },
        {
          text: "黑白黄",
          value: "黑白黄",
        },
      ],
      deviceColor: "黑白红",
      /* 点击更多展示所有尺寸 */
      count: 5,
    };
  },
  methods: {
    /* 选择列表 */
    selectItem(v, k) {
      this.active = k;
      for (const key in v) {
        setStage.call(this, {
          [key]: v[key],
        });
        stageToCenter.call(this);
      }
    },
    /* 显示更多 */
    more() {
      this.count = this.stageList.length;
    },
    /* 收起 */
    reset() {
      this.count = 5;
    },
    changeMode() {
      var { w, h } = this.stageList[this.active];
      this.custom.w = w;
      this.custom.h = h;
    },
  },
  computed: {
    ...mapGetters(["stage"]),

    /* 展开/收起功能 */
    comStageList() {
      return this.stageList.slice(0, this.count);
    },
    /* 模板名字 */
    comStageName: {
      get() {
        return this.stage.name;
      },
      set(value) {
        setStage.call(this, {
          name: value,
        });
      },
    },
  },
  components: {
    ConfigPanel,
    BaseContainer,
    SliderSwitch,
  },
  watch: {
    deviceColor: {
      handler(deviceColor) {
        console.log(deviceColor);
        setStage.call(this, {
          deviceColor,
        });
      },
      immediate: true,
    },
  },
};
</script>
<style lang="scss" scoped>
li {
  $hh: 25px;
  height: $hh;
  line-height: $hh;
  border-radius: 5px;
  background-color: #eee;
  color: #777;
}
.active {
  background-color: var(--primary);
  color: #fff;
}
.custom ::v-deep .el-input input {
  border-top: none !important;
  border-left: none !important;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #777 !important;
  line-height: 25px;
  height: 25px;
}
::v-deep .el-input input {
  border-top: none !important;
  border-left: none !important;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #777 !important;
}
</style>