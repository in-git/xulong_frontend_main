<template>
  <div class="settingbar">
    <div class="wrap">
      <div class="header px-4 pt-4 vh-between">
        <div>
          <i class="el-icon-s-tools mr-2"></i>
          <span>高级属性配置</span>
        </div>
      </div>
      <el-divider></el-divider>
      <div class="config px-4 mt-4">
        <ConfigItem title="显示标尺">
          <el-switch
            v-model="advancedConfig.showRule"
            active-color="#13ce66"
            inactive-color="#ff4949"
          >
          </el-switch>
        </ConfigItem>
        <ConfigItem title="允许拖拽画布" class="mt-3">
          <el-switch
            v-model="advancedConfig.draggable"
            active-color="#13ce66"
            inactive-color="#ff4949"
          >
          </el-switch>
        </ConfigItem>

        <!-- <ConfigItem title="画布拖拽范围" class="mt-3">
        
        </ConfigItem> -->
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ConfigItem from "../component/config-item.vue";
export default {
  data() {
    return {};
  },
  computed: {
    ...mapGetters(["advancedConfig"]),
  },
  components: { ConfigItem },
  watch: {
    "advancedConfig.showRule"(val) {
      console.log(val);
    },
  },
};
</script>

<style lang="scss" scoped>
.settingbar {
  position: absolute;
  width: 400px;
  top: calc(61px);
  color: orange;
  height: calc(100% - 61px);
  font-size: 12px;
  right: 0;
  .wrap {
    width: 100%;
    height: 100%;
    background-color: #000000c0;
    backdrop-filter: blur(1px);
  }
  .header {
    color: var(--white);
    font-size: 14px;
    font-weight: bold;
  }
}
</style>
