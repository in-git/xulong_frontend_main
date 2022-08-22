<template>
  <div class="x-pictrue">
    <div class="tabbar">
      <div class="mr-2">
        <v-btn @click="switchFlag = true" :active="switchFlag">图形模板</v-btn>
      </div>
      <div>
        <v-btn @click="switchFlag = false" :active="!switchFlag"
          >属性文本
        </v-btn>
      </div>
    </div>

    <div class="tab-content">
      <div :active="switchFlag" class="tab static" v-if="switchFlag">
        <el-divider content-position="center">
          <span class="text-muted text-small">动态图形</span>
        </el-divider>

        <div class="static-image-list">
          <div
            v-for="(v, k) in dynamicShape"
            :key="k"
            draggable="true"
            @dragstart="dragstart(v.config)"
            v-show="v.show"
            @click="addShape(v)"
          >
            <div
              class="item py-3 px-2 d-flex justify-content-between align-items-center"
            >
              <div class="image mr-2 d-flex align-items-center">
                <img :src="v.src" draggable="false" />
              </div>
              <div class="text-left">
                <div v-text="v.text"></div>
                <div class="text-muted mt-1">
                  <span v-text="v.config.width"></span>
                  <span>*</span>
                  <span v-text="v.config.height"></span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 上 -->
        <el-divider content-position="center">
          <span class="text-muted text-small">静态图形</span>
        </el-divider>
        <div class="up">
          <div class="static-image-list">
            <div
              class=""
              v-for="(v, k) in staticShape"
              :key="k"
              draggable="true"
              @dragstart="dragstart(v.config)"
              v-show="v.show"
              @click="addShape(v)"
            >
              <div
                class="item py-3 px-2 d-flex justify-content-between align-items-center"
              >
                <div class="image mr-2 d-flex align-items-center">
                  <img :src="v.src" draggable="false" />
                </div>
                <div class="text-left">
                  <div v-text="v.text"></div>
                  <div class="text-muted mt-1">
                    <span v-text="v.config.width"></span>
                    <span>*</span>
                    <span v-text="v.config.height"></span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 动态文字 -->
      <div :active="!switchFlag" class="tab dynamic" v-else>
        <div class="dynamic-list">
          <!--  -->
          <div
            class="item p-2 d-flex justify-content-between align-items-center"
            v-for="(v, k) in dynamicList"
            :key="k"
            draggable="true"
            @dragstart="dragstart(v.config)"
            @click="addShape(v)"
          >
            <div class="image mr-2 d-flex align-items-center">
              <img :src="v.src" draggable="false" />
            </div>
            <div class="text-left">
              <div v-text="v.text" class="text-truncate"></div>
              <div class="text-muted mt-1">
                <span v-text="v.config.width"></span>
                <span>*</span>
                <span v-text="v.config.height"></span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import vBtn from "../component/v-btn.vue";
import {
  staticShape,
  dynamicShape,
  baseConfig,
  textConfig,
  iconConfig,
} from "../basedata/baseconfig";
import { listField } from "@/api/goods/field";
import iconList from "../basedata/elementui-icon";
export default {
  data() {
    return {
      switchFlag: true,
      staticShape,
      dynamicShape,
      dynamicList: [],
      iconList,
      drag: true,
    };
  },
  methods: {
    switchTab() {
      this.switchFlag = !this.switchFlag;
    },
    /* 开始拖拽 */
    dragstart(config) {
      event.dataTransfer.setData("shape", JSON.stringify(config));
    },
    listField() {
      listField({
        pageSize: -1,
      }).then((res) => {
        res.rows.forEach((filed) => {
          var text = `{{${filed.fieldName}}}`;
          var item = {
            src: require("../image/text.svg"),
            text: filed.fieldName,
            config: {
              ...baseConfig,
              ...textConfig.config,
              /* 默认字体 */
              text: text,
              fieldCode: filed.fieldCode,
              width: text.length * 12,
              dynamicTextConfig: {
                ...filed,
              },
            },
          };

          this.dynamicList.push(item);
        });
      });
    },
    /* addShape */
    addShape(config) {
      this.$bus.$emit("addShape", config);
    },
  },
  mounted() {
    this.listField();
  },
  components: {
    vBtn,
  },
  computed: {
    comIconList() {
      var reduce = this.iconList.reduce((acc, item) => {
        var obj = {
          config: {
            ...iconConfig,
            ...iconConfig.config,
            icon: "",
          },
          icon: "",
        };
        obj.icon = item;
        obj.config.icon = item;
        acc.push(obj);
        return acc;
      }, []);
      return reduce;
    },
  },
};
</script>

<style lang="scss" scoped>
%display-grid {
  display: grid;
  row-gap: 20px;
  column-gap: 10px;
  text-align: center;
}

.icon-list {
  ul {
    max-height: 430px;
    overflow-y: scroll;
    @extend %display-grid;
    grid-template-columns: repeat(4, 1fr);

    i {
      font-size: 24px;
      color: var(--gray);
    }

    li {
      cursor: grab;

      &:active {
        cursor: grabbing;
      }
    }
  }
}

.dynamic-list {
  @extend %display-grid;
  grid-template-columns: repeat(2, 1fr);
  white-space: nowrap;
}

.text-truncate {
  max-width: 50px;
}

.static-image-list {
  @extend %display-grid;
  grid-template-columns: repeat(2, 1fr);
}

.item {
  font-size: 12px;
  width: 100px;
  box-shadow: 0px 2px 2px rgba(0, 0, 0, 0.04);
  color: #4d4d4d;

  &:hover {
    cursor: grab;
  }

  &:active {
    cursor: grabbing;
  }
}

.tabbar {
  display: flex;
  justify-content: space-around;
  box-shadow: 0px 4px 4px #74747414;
  padding-bottom: 10px;
}

.x-pictrue {
  height: 100%;
  padding: 15px 0;
  background-color: white;
  border-radius: var(--border-radius);
  min-width: 250px;
}

.tab-content {
  font-size: 12px;
  padding-top: var(--content-padding);
}
</style>
