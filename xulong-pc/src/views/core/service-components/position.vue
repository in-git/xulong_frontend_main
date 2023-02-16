<template>
  <div>
    <config-collapse
      @toggle="active = !active"
      :title="t['基础配置']"
      :active="active"
    >
      <!-- 宽高 -->
      <position-slot>
        <input-text :title="t['宽']" v-model="currentObject.w"></input-text>
        <input-text :title="t['高']" v-model="currentObject.h"></input-text>

        <template v-slot:plugin>
          <el-tooltip :content="t['锁定宽高比']" placement="top-start">
            <label for="isLockAspectRatio">
              <input type="checkbox" v-model="currentObject.lockAspectRatio" />
            </label>
          </el-tooltip>
        </template>
      </position-slot>

      <position-slot>
        <input-text title="x" v-model="currentObject.x"></input-text>
        <input-text title="y" v-model="currentObject.y"></input-text>
      </position-slot>

      <base-container>
        <div class="flex justify-between">
          <div class="text-gray flex align-center">
            <div class="mr-2">
              <span>{{ t["允许拖拽"] }}</span>
            </div>
            <el-checkbox v-model="currentObject.draggable"></el-checkbox>
          </div>

          <div class="text-gray flex align-center">
            <div class="mr-2">
              <span>{{ t["允许吸附"] }}</span>
            </div>
            <el-checkbox v-model="currentObject.snap"></el-checkbox>
          </div>

          <div class="text-gray flex align-center">
            <div class="mr-2">
              <span>{{ t["锁定"] }}</span>
            </div>
            <el-checkbox v-model="currentObject.lock"></el-checkbox>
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
  created() {
    this.t = this.$t("模板模块");
    this.currentObject = getById.call(this, this.id);
  },
  data() {
    return {
      currentObject: null,
      active: true,
      booleanList,
      isLockAspectRatio: false,
    };
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  methods: {
    set(item) {
      var { key, value } = item;
      setById.call(this, this.id, {
        [key]: value,
      });
    },
  },
};
</script>
<style lang="scss" scoped>
.config {
  column-gap: 10px;
}
</style>
