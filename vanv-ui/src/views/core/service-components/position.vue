<template>
  <div>
    <config-collapse
      @toggle="active = !active"
      title="基础配置"
      :active="active"
    >
      <!-- 宽高 -->
      <position-slot>
        <input-text
          :title="w.title"
          v-model="w.value"
          :attr="w.attr"
          :id="id"
        ></input-text>
        <input-text
          :title="h.title"
          v-model="h.value"
          :attr="h.attr"
          :id="id"
        ></input-text>

        <template v-slot:plugin>
          <el-button type="text" size="mini">
            <i class="el-icon-lock"></i>
          </el-button>
        </template>
      </position-slot>

      <position-slot>
        <input-text
          :title="x.title"
          v-model="x.value"
          :attr="x.attr"
          :id="id"
        ></input-text>
        <input-text
          :title="y.title"
          v-model="y.value"
          :attr="y.attr"
          :id="id"
        ></input-text>
      </position-slot>

      <base-container>
        <div class="flex justify-between">
          <div>
            <div class="text-gray flex align-center">
              <div class="mr-2">
                <span>拖拽</span>
              </div>
              <el-checkbox v-model="baseConfig.draggable"></el-checkbox>
            </div>
          </div>
          <div>
            <div class="text-gray flex align-center">
              <div class="mr-2">
                <span>调整</span>
              </div>

              <el-checkbox v-model="baseConfig.resizable"></el-checkbox>
            </div>
          </div>
          <div>
            <div class="text-gray flex align-center">
              <div class="mr-2">
                <span>吸附</span>
              </div>
              <el-checkbox v-model="baseConfig.snap"></el-checkbox>
            </div>
          </div>
        </div>

        <div class="mt-4 flex">
          <div>
            <div class="text-gray flex align-center">
              <div>
                <div class="mr-2">
                  <span>锁定</span>
                </div>
              </div>
              <el-checkbox v-model="baseConfig.lockAspectRatio"></el-checkbox>
            </div>
          </div>
        </div>
      </base-container>
    </config-collapse>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import BaseContainer from "../components/base-container.vue";
import configCollapse from "../components/config-collapse.vue";
import ConfigPanel from "../components/config-panel.vue";
import InputText from "../components/input-text.vue";
import PositionSlot from "../components/position-slot.vue";
import SliderSwitch from "../components/slider-switch.vue";
import { booleanList } from "../data/common";
import { setById } from "../mixin/store";
import { getById } from "../mixin/store.utils";
export default {
  components: {
    configCollapse,
    InputText,
    PositionSlot,
    ConfigPanel,
    SliderSwitch,
    BaseContainer,
  },
  data() {
    return {
      active: true,
      w: {
        title: "宽",
        attr: "w",
        value: "",
      },
      h: {
        title: "高",
        attr: "h",
        value: "",
      },
      x: {
        title: "x",
        attr: "x",
        value: "",
      },
      y: {
        title: "y",
        attr: "y",
        value: "",
      },
      booleanList,

      baseConfig: {
        draggable: true,
        resizable: true,
        snap: true,
        lockAspectRatio: false,
      },
    };
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  watch: {
    id: {
      handler() {
        this.setAttr();
      },
      immediate: true,
    },
    templateList() {
      this.setAttr();
    },
  },
  methods: {
    setAttr() {
      var item = getById.call(this, this.id);
      ["x", "y", "w", "h"].forEach((attr) => {
        this[attr].value = parseInt(item[attr]);
      });
    },
    initBaseConfig() {
      var item = getById.call(this, this.id);
      for (const key in this.baseConfig) {
        this.baseConfig[key] = item[key];
      }
    },
    setBaseConfig() {
      for (const key in this.baseConfig) {
        setById.call(this, this.id, {
          key: this.baseConfig[key],
        });
      }
    },
  },
  mounted() {
    this.initBaseConfig();
  },
};
</script>
<style lang="scss" scoped>
.config {
  column-gap: 10px;
}
</style>