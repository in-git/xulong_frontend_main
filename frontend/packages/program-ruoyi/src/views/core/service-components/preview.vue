<template>
  <div class="absolute preview-mask">
    <div class="inner flex flex-col justify-between">
      <div class="flex justify-between align-center">
        <div class="text-16 text-bold text-primary">{{ t["预览图片"] }}</div>
        <!-- 关闭 -->
        <div>
          <el-button circle @click="closeThisPage">
            <i class="el-icon-close"></i>
          </el-button>
        </div>
      </div>
      <ul class="flex justify-between info-list mt-4">
        <li>
          <span class="text-nowrap text-gray">{{ t["模板名称"] }}</span>
          <el-input
            type="text"
            :placeholder="t['模板名称']"
            v-model="stage.name"
          />
        </li>
        <li>
          <span class="text-nowrap text-gray">{{ t["模板尺寸"] }}</span>
          <span class="text-bold">{{ stage.w }}x{{ stage.h }}</span>
        </li>
        <li>
          <span class="text-nowrap text-gray"> {{ t["模板颜色"] }} </span>
          <span class="text-bold">{{ tc[stage.deviceColor] }}</span>
        </li>
        <li>
          <span class="text-nowrap text-gray">{{ t["已绑定价签个数"] }}</span>
          <span v-if="count > 0" class="text-bold">
            {{ count }}
          </span>
          <span v-else class="text-bold">{{ t["未绑定"] }}</span>
        </li>
      </ul>
      <!-- 图片 -->
      <div class="image-container flex flex-s flex-1 mt-4">
        <div>
          <el-image
            style="width: 400px"
            :src="preview.src"
            :preview-src-list="[preview.src, preview.src]"
          >
          </el-image>
        </div>
      </div>
      <!-- 操作 -->
      <div class="flex justify-right mt-4">
        <el-button
          type="primary"
          @click="saveTpl"
          size="mini"
          v-if="!stage.mode || count == 0"
        >
          <i class="el-icon-files"></i>
          <span>{{ t["保存"] }}</span>
        </el-button>
        <el-button type="primary" @click="batchUpdateByTpl" size="mini" v-else>
          <i class="el-icon-files"></i>
          <span>{{ t["批量更新"] }}</span>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { countEPTsUnderTpl } from "@/api/priceTag/priceTag";
import { saveTpl, editTpl, batchUpdateByTpl } from "@/api/template/template";
import { mapGetters } from "vuex";
import { togglePreview } from "../mixin/addon.store";
import { setStage } from "../mixin/store";
import { uuid } from "../mixin/utils";
export default {
  data() {
    return {
      count: 0,
      t: undefined,
      tc: undefined,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
    this.countEPTsUnderTpl();
  },
  methods: {
    /* 关闭这个页面 */
    closeThisPage() {
      togglePreview.call(this);
    },
    /* 编辑模板 */
    editTpl() {
      var data = {
        templateList: this.templateList,
        stage: this.stage,
      };
      editTpl(data).then((res) => {
        // console.log(res);
      });
    },
    countEPTsUnderTpl() {
      var templateId = this.$route.query.id;
      if (!templateId) return;
      countEPTsUnderTpl({
        templateId,
      }).then((res) => {
        this.count = res.data;
      });
    },
    /* 添加模板 */
    saveTpl() {
      this.templateList.forEach((item) => {
        if (item.type === "image" && item.cache) {
          item.cache = {
            source: "",
            ditheredSrc: "",
            mode: true,
          };
        }
      });
      var id = this.$route.query.id ? this.$route.query.id : "";
      setStage.call(this, {
        id,
      });
      saveTpl({ stage: this.stage, templateList: this.templateList })
        .then((res) => {
          if (res.code === 200) {
            this.closeThisPage();
            this.$message.success("SUCCESS");
            setStage.call(this, {
              id: uuid(),
            });
          }
        })
        .catch((e) => {
          this.$message.error("保存出错");
        });
    },
    batchUpdateByTpl() {
      var id = this.$route.query.id ? this.$route.query.id : "";
      setStage.call(this, {
        id,
      });
      const h = this.$createElement;

      this.$notify({
        title: "下发成功",
        message: h("i", { style: "color: teal" }, "即将刷新页面"),
      });
      /* 不再等待后端执行结果 */
      batchUpdateByTpl({
        stage: this.stage,
        templateList: this.templateList,
      });
      setTimeout(() => {
        window.location.reload();
      }, 1000);
    },
  },
  computed: {
    ...mapGetters(["preview", "stage", "templateList"]),
  },
  filters: {
    value(value) {
      return value;
    },
  },
};
</script>

<style lang="scss" scoped>
.preview-mask {
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background-color: #9999994f;
  backdrop-filter: blur(1px);
  z-index: 5;
  .inner {
    width: 50vw;
    height: 600px;
    background-color: #f5f5f5;
    left: calc(50% - 500px);
    top: calc(50% - 300px);
    position: absolute;
    padding: 20px 60px;
    padding-top: 30px;
    border-radius: 5px;
    min-width: 1000px;
  }
  .image-container {
    min-width: 940px;
    height: 600px;
    border: 1px solid #eee;
  }
}
.text-primary {
  color: var(--primary);
}
.info-list {
  min-width: 640px;
  li {
    background-color: white;
    width: 200px;
    height: 40px;
    line-height: 40px;
    border-radius: 5px;
    text-align: center;
    display: flex;
    padding: 0 16px;
    justify-content: space-between;
  }
}
::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #666;
  font-size: 12px;
  height: 30px;
  line-height: 30px;
  width: 80px;
}
.text-gray {
  color: gray;
}
</style>
