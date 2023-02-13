<template>
  <div class="_main_nav_ px-2 bg-white text-bold flex justify-between">
    <div class="flex flex-s">
      <i class="el-icon-set-up text-gray text-18 mr-1"> </i>
      <span class="text-14">{{ t["旭龙模板制作中心"] }}</span>
    </div>

    <div class="action text-light">
      <ul class="flex">
        <li class="flex flex-s mr-8">
          <img src="../image/app.svg" alt="app" width="30" />
        </li>
        <!-- <li class="mr-4">
          <div>
            <el-dropdown>
              <div class="text-12 text-primary cursor-pointer">
                <span>模拟数据</span>
                <i class="el-icon-arrow-down el-icon--right"></i>
              </div>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item @click.native="selectGoods">
                  模拟数据类型A
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </li> -->
        <li class="mr-4">
          <el-button type="text" @click.stop.prevent="showExport" class="py-0">
            <span class="text-12 text-gray"> {{ t["导出模板"] }}</span>
            <i class="text-gray el-icon-download"></i>
          </el-button>
        </li>
        <li>
          <el-tooltip
            class="item"
            effect="dark"
            content="快捷键ctrl+s"
            placement="bottom-start"
          >
            <el-button
              type="primary"
              size="mini"
              @click.stop="createImage"
              class="preview-btn"
            >
              {{ t["预览"] }}
            </el-button>
          </el-tooltip>
        </li>
      </ul>
    </div>

    <!-- 导出模板 -->
    <drag v-if="exportPanel.show" :x="exportPanel.x" :y="exportPanel.y">
      <div class="export-panel">
        <div class="text-gray">{{ t["导出参数"] }}</div>
        <div
          class="flex justify-between"
          v-for="(item, key) in exportList"
          :key="key"
        >
          <div>{{ t[item.text] }}</div>
          <div>
            <el-button
              type="plain"
              size="mini"
              @click="
                item.actions();
                closePanel();
              "
            >
              {{ tc["导出"] }}
            </el-button>
          </div>
        </div>
      </div>
    </drag>
  </div>
</template>

<script>
import { previewTpl } from "@/api/template/template";
import { mapGetters } from "vuex";
import drag from "../components/drag.vue";
import { openPreview, setPreview } from "../mixin/addon.store";
import { setStage } from '../mixin/store';
export default {
  components: { drag },
  data() {
    return {
      /* 导出模板 */
      exportPanel: {
        x: 0,
        y: 0,
        show: false,
      },
      exportList: [
        {
          text: "导出全部参数",
          actions: () => {
            const data = {
              templateList: this.templateList,
              stage: this.stage,
            };
            this.exportFile("all.json", JSON.stringify(data));
          },
        },
        {
          text: "仅导出画布参数",
          actions: () => {
            this.exportFile("stage.json", JSON.stringify(this.stage));
          },
        },
        {
          text: "仅导出图形参数",
          actions: () => {
            if (this.templateList.length === 0) {
              this.$message.info("没有检测到画布中有图形,请添加后在导出");
              return;
            }
            this.exportFile("template.json", JSON.stringify(this.templateList));
          },
        },
      ],
      t: undefined,
      tc: undefined,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  methods: {
    exportFile(fileName, content) {
      const urlObject = window.URL || window.webkitURL || window;
      const link = document.createElement("a");
      link.href = urlObject.createObjectURL(new Blob([content]));
      link.download = fileName;
      link.click();
    },
    showExport(event) {
      var { x, y } = event;
      this.closePanel();
      this.exportPanel.x = x - 160;
      this.exportPanel.y = y + 30;
    },
    /* 预览 */
    createImage() {

      setStage.call(this, {
        id: this.$route.query.id ? this.$route.query.id : "",
      });
      const data = {
        templateList: this.templateList,
        stage: this.stage,
      };
      previewTpl(data)
        .then((res) => {
          setPreview.call(this, res.data);
          openPreview.call(this);
        })
        .catch((err) => {
          console.log("发生了错误");
        });
    },
    openPreview() {
      this.openPreview.call(this);
    },
    closePanel() {
      this.exportPanel.show = !this.exportPanel.show;
    },
  },
  computed: {
    ...mapGetters(["mouseupEvent", "templateList", "stage", "preview"]),
  },
  watch: {
    mouseupEvent(event) {
      this.$nextTick(() => {
        var exportPanel = document.querySelector(".export-panel");
        if (!exportPanel) return;
        if (!exportPanel.contains(event.target)) {
          this.closePanel();
        }
      });
    },
    // "preview.show"(value) {
    //   if (value) {
    //     this.createImage();
    //   }
    // },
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
.export-panel {
  box-shadow: 0 0 5px #bbb;
  width: 260px;
  border-radius: 5px;
  padding: 0 20px;
  background-color: white;
  height: fit-content;
}
.preview-btn {
  min-width: 100px;
}
</style>
