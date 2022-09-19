<template>
  <div>
    <config-collapse
      @toggle="active = !active"
      title="位置信息"
      :active="active"
    >
      <!-- 宽高 -->

      <position-slot>
        <input-text title="宽" v-model="w"></input-text>
        <input-text title="高" v-model="h"></input-text>

        <template v-slot:plugin>
          <el-button type="text" size="mini">
            <i class="el-icon-lock"></i>
          </el-button>
        </template>
      </position-slot>

      <position-slot>
        <input-text title="x" v-model="x"></input-text>
        <input-text title="y" v-model="y"></input-text>
      </position-slot>
    </config-collapse>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import configCollapse from "../components/config-collapse.vue";
import InputText from "../components/input-text.vue";
import PositionSlot from "../components/position-slot.vue";
import { getById } from "../mixin/store.utils";
export default {
  components: { configCollapse, InputText, PositionSlot },
  data() {
    return {
      active: true,
      w: 0,
      h: 0,
      x: 0,
      y: 0,
    };
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  watch: {
    id: {
      handler(id) {},
      immediate: true,
    },
  },
  mounted() {
    var item = getById.call(this, this.id);
    console.log(item.x);
    ["x", "y", "w", "h"].forEach((attr) => {
      this[attr] = item[attr];
    });
  },
};
</script>
<style lang="scss" scoped>
.config {
  column-gap: 10px;
}
</style>