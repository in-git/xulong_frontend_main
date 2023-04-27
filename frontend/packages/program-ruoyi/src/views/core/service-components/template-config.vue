<template>
  <div v-loading.fullscreen.lock="fullscreenLoading">
    <config-panel :title="t['模板名称']">
      <el-input v-model="comStageName" placeholder="输入模板名称"></el-input>
    </config-panel>

    <config-panel :title="t['选择模板尺寸']" :align="'top'" class="mt-4">
      <ul>
        <li
          class="text-center mb-4 cursor-pointer"
          v-for="(v, k) in comStageList"
          :key="k"
          :class="{ active: k === active }"
          @click="selectSize(v, k)"
        >
          <div class="flex-2">
            <span class="mr-2">{{ v.w }} x {{ v.h }}</span>
            <span>[{{ v.desc }}]</span>
          </div>
        </li>
      </ul>
    </config-panel>
    <config-panel title="" :inline="true">
      <div class="cursor-pointer" @click="goto('price-template/resolution')">
        <div class="flex-2 text-blue">
          <i class="el-icon-edit mr-2"></i>
          <span>{{ t["尺寸管理"] }}</span>
        </div>
      </div>
    </config-panel>
    <config-panel :title="t['适配价签颜色']" :inline="false">
      <el-radio-group v-model="templateColor">
        <el-radio :label="'黑白'">{{ t["黑白"] }}</el-radio>
        <el-radio :label="'黑白红'">{{ t["黑白红"] }}</el-radio>
        <el-radio :label="'黑白黄'">{{ t["黑白黄"] }}</el-radio>
      </el-radio-group></config-panel
    >
    <!-- <config-panel title="屏幕类型" :inline="true">
      <div class="flex justify-right">
        <el-select v-model="type" @change="selectType">
          <el-option
            v-for="item in screenTypes"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </div>
    </config-panel> -->
    <!-- <div class="px-4 w-100 mt-8">
      <el-button size="mini" type="primary" class="w-100" @click="openPreview">
        {{ t["下发"] }}
      </el-button>
    </div> -->
  </div>
</template>

<script>
import { getTemplate } from "@/api/template/template";
import { mapGetters } from "vuex";
import BaseContainer from "../components/base-container.vue";
import ConfigPanel from "../components/config-panel.vue";
import SliderSwitch from "../components/slider-switch.vue";
import {
  clearStage,
  setStage,
  setTemplateList,
  stageToCenter,
} from "../mixin/store";
import { listResolution } from "@/api/resolution/resolution";
import { openPreview } from "../mixin/addon.store";

export default {
  data() {
    return {
      active: 0,
      /* 价签尺寸列表 */
      stageList: [],
      type: "0",
      screenTypes: [
        {
          label: "水墨屏",
          value: "0",
        },
        {
          label: "LCD",
          value: "1",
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
      templateColor: "黑白红",
      mode: false,
      fullscreenLoading: false,
      t: undefined,
      tc: undefined,
    };
  },
  methods: {
    selectType(type) {
      setStage.call(this, {
        type,
      });
    },
    openPreview() {
      openPreview.call(this);
    },
    setParentInfo() {
      const stage = this.$refs.stage;
      setStage.call(this, {
        pw: stage.offsetWidth,
        ph: stage.offsetHeight,
      });
    },
    selectSize(v, k) {
      this.$confirm("切换尺寸将会清空所有数据?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        clearStage.call(this);
        this.selectItem(v, k);
      });
    },
    setParentInfo() {
      var stageEl = document.getElementById("stage");
      let w = stageEl.offsetWidth;
      let h = stageEl.offsetHeight;
      setStage.call(this, {
        pw: w,
        ph: h,
      });
    },
    /* 选择列表 */
    selectItem(v, k) {
      this.active = k;
      this.setParentInfo();
      for (const key in v) {
        setStage.call(this, {
          [key]: v[key],
          [key]: v[key],
        });
      }
      stageToCenter.call(this);
    },
    /*获取尺寸列表 */
    listResolution() {
      return listResolution().then((res) => {
        for (const key in res.rows) {
          var row = res.rows[key];
          let item = {
            w: row.width,
            h: row.height,
            desc: row.description,
            scale: parseFloat(row.scale),
            templateResolution: row.resolutionId,
          };
          this.stageList.push(item);
        }
      });
    },
    /* 跳转 */
    goto(path) {
      this.$router.push(path);
    },
  },
  computed: {
    comDeviceColorList() {
      return this.deviceColorList.filter((item) => {
        item.text = this.tc[item.text];
        console.log(item.text);
        return item;
      });
    },
    ...mapGetters(["stage", "templateList"]),
    /* 展开/收起功能 */
    comStageList() {
      return this.stageList;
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
    /* 改变设备颜色 */
    templateColor: {
      handler(templateColor) {
        setStage.call(this, {
          templateColor,
        });
      },
      immediate: true,
    },
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  mounted() {
    /* 判断是更新|新增 */
    var templateId = this.$route.query.id;
    this.listResolution().then(() => {
      /* 如果模板数据 --不存在-- */
      if (!templateId) {
        this.stage.mode = false;
        setStage.call(this, this.stage);
        var defaultKey = 0; /* 没有绑定的默认值 */
        this.selectItem(this.stageList[defaultKey], defaultKey);
        return;
      } else {
        this.fullscreenLoading = true;
        /* 如果模板数据存在 */
        getTemplate(templateId).then((res) => {
          if (!res.data) {
            this.$message.warning("模板数据不存在");
          }
          var data = JSON.parse(res.data.templateData);
          var { stage, templateList } = data;
          var index = this.stageList.findIndex((e) => {
            if (stage.templateResolution == e.templateResolution) {
              return e;
            }
          });
          this.selectItem(this.stageList[index], index);
          /* 将模式改成更新模式 */
          stage.mode = true;
          stage.id = templateId;
          setStage.call(this, stage);
          stageToCenter.call(this);
          setTemplateList.call(this, templateList);
          this.fullscreenLoading = false;
          var index = this.stageList.findIndex((item) => {
            return item.templateResolution === stage.templateResolution;
          });
          this.active = index;
        });
      }
    });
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
::v-deep .el-input input {
  border-top: none !important;
  border-left: none !important;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #777 !important;
}
</style>
