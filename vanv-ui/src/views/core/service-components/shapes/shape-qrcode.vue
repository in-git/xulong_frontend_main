<template>
  <div>
    <config-collapse
      title="专有配置"
      :active="panel.exclusive"
      @toggle="panel.exclusive = !panel.exclusive"
      class="mb-4"
    >
      <config-panel title="文本">
        <el-input v-model="config.text" placeholder="输入二维码文本"></el-input>
      </config-panel>
      <config-panel title="背景颜色">
        <color-picker
          :color.sync="config.bgcolor"
          :active="config.bgcolor"
        ></color-picker>
      </config-panel>
      <config-panel title="线条颜色">
        <color-picker
          :color.sync="config.lineColor"
          :active="config.lineColor"
        ></color-picker>
      </config-panel>
    </config-collapse>
  </div>
</template>

<script>
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import ConfigPanel from "../../components/config-panel.vue";
import empty from "../../components/empty.vue";
export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker },
  data(){
    return{
      config:{
        text:"",
        bgcolor:"",
        lineColor:"",
      },
      panel:{
        exclusive:true
      }
    }
  }
};
</script>
<style lang="scss" scoped>
::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #666;
  font-size: 12px;
}
</style>