<template>
  <div class="_main_nav_ px-2 bg-white text-bold flex justify-between">
    <div class="flex flex-s">
      <i class="el-icon-set-up text-gray text-18 mr-1"> </i>
      <span class="text-14">旭龙模板制作中心</span>
    </div>

    <div class="action text-light">
      <ul class="flex">
        <li class="flex flex-s mr-8">
          <img src="../image/app.svg" alt="app" width="30" />
        </li>
        <li class="mr-4">
          <div>
            <el-dropdown>
              <div class="text-12 text-primary cursor-pointer">
                <span>模拟数据</span>
                <i class="el-icon-arrow-down el-icon--right"></i>
              </div>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item>模拟数据类型1</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </li>
        <li class="mr-4">
          <el-button type="text" @click="showExport">
            <span class="text-12 text-gray"> 导出模板</span>
            <i class="text-gray el-icon-download"></i>
          </el-button>
        </li>
        <li>
          <el-button type="primary" size="mini" @click="save">预览</el-button>
        </li>
      </ul>
    </div>
    <drag v-if="panel" :x="exportPanel.x" :y="exportPanel.y">
      <div>导出模板</div>
    </drag>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import drag from "../components/drag.vue";
export default {
  components: { drag },
  data() {
    return {
      /* 导出模板 */
      exportPanel: {
        x: 0,
        y: 0,
      },
    };
  },
  methods: {
    showExport(event) {
      var { x, y } = event;
      this.exportPanel.x = x;
      this.exportPanel.y = y;
    },
       save() {
      togglePreview.call(this);
    },
  },
  computed: {
    ...mapGetters(["panel"]),
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
._main_nav_ {
  height: $nav-height;
  line-height: $nav-height;
  background: #fff;
  min-width: 800px;
  z-index: 10;
}
</style>