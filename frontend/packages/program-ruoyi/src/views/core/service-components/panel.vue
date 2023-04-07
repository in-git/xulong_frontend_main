<template>
  <div class="core-pannel">
    <div
      class="_pannel_nav_ text-bold text-12 flex justify-between bg-white px-4"
    >
      <div>
        <el-tooltip effect="dark" content="返回上一页">
          <el-button
            size="mini"
            circle
            type="primary"
            icon="el-icon-house"
            @click="$router.back()"
          >
          </el-button>
        </el-tooltip>
      </div>
      <div>{{ t["图形模板"] }}</div>
    </div>
    <ul class="dropdown pt-4">
      <li
        v-for="(v, k) in comList"
        :key="k"
        class="mb-2 drag-item"
        draggable="false"
        ref="panel"
      >
        <div
          class="title flex justify-between px-2 align-center cursor-move"
          v-drag
        >
          <div class="pl-4">
            <i :class="v.icon"></i>
            <span class="ml-2" v-text="t[v.title]"></span>
          </div>
          <div>
            <el-button
              :icon="!v.show ? 'el-icon-plus' : 'el-icon-minus'"
              type="text"
              circle
              @click="v.show = !v.show"
            ></el-button>
          </div>
        </div>

        <!--
          ***********
          下拉内容区域
          ***********
          -->
        <div v-show="v.show">
          <ul class="static-image gr-4 px-4 py-5 flex swing-in-top-fwd">
            <li
              class="flex flex-col text-center flex-s"
              v-for="item in v.imageList"
              :key="item.id"
              draggable="true"
              @click="selectItem(item, k)"
              @dragstart="dragstart(item)"
            >
              <div
                class="image-container text-center flex cursor-grab flex-s"
                v-if="item.config.type !== 'd-text'"
              >
                <el-tooltip
                  class="item"
                  effect="dark"
                  :content="t[item.config.desc]"
                  placement="top"
                >
                  <img
                    class="cursor-drag"
                    :src="item.src"
                    alt="rect"
                    draggable="false"
                  />
                </el-tooltip>
              </div>
              <div class="text-center cursor-grab w-100" v-else>
                <el-tooltip
                  class="item"
                  effect="dark"
                  :content="item.config.desc"
                  placement="top"
                >
                  <div class="text-nowrap w-100 text-tag">
                    <span v-if="text.includes(item.config.fieldName)">
                      {{ tc[item.config.fieldName] }}
                    </span>
                    <span v-else>
                      {{ item.config.fieldName }}
                    </span>
                  </div>
                </el-tooltip>
              </div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
/* 静态图形 */
import staticImage from "../data/static";
/* 动态图形 */
import dynamicImage from "../data/dynamic";
import { uuid } from "../mixin/utils";
import { mapGetters } from "vuex";
import { add } from "../mixin/store";
import { listField } from "@/api/goods/field";

export default {
  data() {
    return {
      text: ["商品名称", "计价单位", "零售价", "会员价", "促销价", "二维码"],
      list: [
        {
          title: "静态模板",
          icon: "el-icon-menu",
          imageList: [...staticImage],
          show: true,
        },
        {
          title: "动态模板",
          icon: "el-icon-c-scale-to-original",
          imageList: [...dynamicImage],
          show: true,
        },
        {
          title: "文本属性",
          icon: "el-icon-film",
          imageList: [],
          show: true,
        },
      ],
      /* 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 60,
        status: undefined,
        totalPage: 0,
      },
      t: undefined,
      tc: undefined,
    };
  },
  methods: {
    /* 单击选择某一项 */
    selectItem(v) {
      var { w: sw, h: sh } = this.stage;
      var { w, h } = v.config;
      let x = sw / 2 - w / 2;
      let y = sh / 2 - h / 2;
      v.config.x = x;
      v.config.y = y;
      v.config.id = uuid();
      var config = JSON.parse(JSON.stringify(v.config));
      add.call(this, config);
    },
    /* 拖动开始 */
    dragstart(v) {
      v.config.id = uuid();
      event.dataTransfer.setData("shape", JSON.stringify(v));
    },
    /* 查询字段信息 */
    listField() {
      listField(this.queryParams).then((res) => {
        var data = res.rows;
        for (const key in data) {
          let dx = {
            src: require("../image/text.svg"),
            show: true,
            text: "文字",
            config: {
              ...this.config,
              /* 宽度 */
              w: 70,
              /* 高度 */
              h: 16,
              /* 类名,用于区分文字和其他图形 */
              type: "d-text",
              /* 描述信息 */
              desc: "文字",
              /* 默认字体 */
              text: "",
              /* 最小拉伸高度 */
              textColor: "black",
              /* 背景颜色 */
              bgcolor: "transparent",
              /* flex 对齐属性 */
              textPosition: "flex-q",
              /* 字体大小 */
              fontSize: 12,
              /* 字体 */
              fontFamily: "微软雅黑",
              /* 字体粗细 */
              bold: false,
              /* 是否允许编辑 */
              editable: false,
              /* 是否禁止换行 */
              wrap: false,
              /* 装饰线样式 */
              decoration: null,
              /* 快捷键 */
              shortcutKey: "W",
              /* 是否有外边框 */
              hasBorder: false,
              /* 字体倾斜 */
              fontStyle: null,
              /* 字体倾斜 */
              fontStyle: null,
              fieldCode: "",
              fieldId: "",
              fieldName: "",
              remark: "",
            },
          };
          for (const k of ["fieldCode", "fieldId", "fieldName", "remark"]) {
            dx.config[k] = data[key][k];
            if (k === "fieldName") {
              dx.config.desc = data[key]["fieldName"];
              dx.config.text = `{{${data[key]["fieldName"]}}}`;
            }
          }
          this.list[2].imageList.push(dx);
        }
      });
    },
  },
  /* 自定义指令,用于拖拽模板列表 */
  directives: {
    drag: {
      inserted(el) {
        var parent = el.parentNode;
        el.onmousedown = function (ev) {
          // 获取鼠标按下时的偏移量（鼠标位置 - 元素位置）
          const disX = ev.offsetX;
          const disY = ev.offsetY;

          document.onmousemove = function (ev) {
            // 获取鼠标实时移动时，元素的位置（鼠标实时位置 - 偏移量）
            const l = ev.x - disX;
            const t = ev.y - disY;
            if (l > 100) {
              parent.style.position = "fixed";
            }
            // 实时设置元素位置
            // el.style.transform = `translate(${l}px,${t}px)`;
            parent.style.left = l + "px";
            parent.style.top = t + "px";
          };
          document.onmouseup = function () {
            // 鼠标抬起时，销毁移动事件和鼠标抬起事件
            document.onmousemove = null;
            document.onmouseup = null;
          };
        };
      },
    },
  },
  computed: {
    ...mapGetters(["config", "stage", "templateList"]),
    comList() {
      let res = this.list.filter((item) => {
        item.imageList = item.imageList.filter((el) => {
          for (const key in this.config) {
            if (!el.config.hasOwnProperty(key)) {
              el.config[key] = this.config[key];
            }
          }
          return el;
        });
        return item;
      });
      return res;
    },
  },
  created() {
    this.listField(this.queryParams);
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-pannel {
  min-width: 250px;
  background-color: white;
  border-radius: 5px;
  width: 250px;
  user-select: none;
  overflow-y: scroll;
  height: 100%;
  &::-webkit-scrollbar {
    display: none;
  }
}
.drag-item {
  z-index: 1000;
  width: 250px;
}
.static-image {
  flex-wrap: wrap;
  justify-content: space-between;
  background-color: white;
  li {
    width: 45%;
  }
}
._pannel_nav_ {
  height: $nav-height;
  line-height: $nav-height;
  box-shadow: 0px 4px 4px rgba(0, 0, 0, 0.03);
}
ul.dropdown {
  .title {
    $hh: 30px;
    line-height: $hh;
    background-color: #eee;
    margin-bottom: 0;
  }
}
.el-divider__text {
  font-size: 12px;
  color: #999;
}
.field-name {
  color: rgba(153, 153, 153, 0.288);
}
.text-tag {
  background-color: #f8f8f8;
  width: 100%;
  line-height: 25px;
  height: 25px;
  border-radius: 5px;
}
</style>
