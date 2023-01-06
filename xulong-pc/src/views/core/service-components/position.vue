<template>
  <div>
    <config-collapse
      @toggle="active = !active"
      :title="t['基础配置']"
      :active="active"
    >
      <!-- 宽高 -->
      <position-slot>
        <input-text
          :title="t[w.title]"
          v-model="w.value"
          :attr="w.attr"
          :id="id"
        ></input-text>
        <input-text
          :title="t[h.title]"
          v-model="h.value"
          :attr="h.attr"
          :id="id"
        ></input-text>

        <template v-slot:plugin>
          <el-tooltip :content="t['锁定宽高比']" placement="top-start">
            <el-button type="text" size="mini" @click="lockAspectRatio">
              <i
                class="el-icon-lock"
                :class="isLockAspectRatio ? 'text-red' : 'text-gray'"
              ></i>
            </el-button>
          </el-tooltip>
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
          <div v-for="(v, k) in configList" :key="k" class="flex">
            <div class="text-gray flex align-center">
              <div class="mr-2">
                <span>{{ t[v.text] }}</span>
              </div>
              <el-checkbox v-model="v.value" @change="set(v)"></el-checkbox>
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
  created() {
    this.t = this.$t("模板模块");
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
      configList: [
        {
          value: true,
          key: "draggable",
          text: "允许拖拽",
        },
        {
          value: true,
          key: "snap",
          text: "允许吸附",
        },
        {
          value: false,
          key: "lock",
          text: "锁定",
        },
      ],
      booleanList,
      isLockAspectRatio: false,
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
    set(item) {
      var { key, value } = item;
      setById.call(this, this.id, {
        [key]: value,
      });
    },
    setAttr() {
      var item = getById.call(this, this.id);
      if (!item) return;
      ["x", "y", "w", "h"].forEach((attr) => {
        this[attr].value = parseInt(item[attr]);
      });
      for (const key in this.configList) {
        this.configList[key].value = item[this.configList[key].key];
      }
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
    lockAspectRatio() {
      var item = getById.call(this, this.id);
      this.isLockAspectRatio = !this.isLockAspectRatio;
      setById.call(this, this.id, {
        lockAspectRatio: !item.lockAspectRatio,
      });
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
