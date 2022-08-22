<template>
  <div>
    <div>
      <!-- 调用组件  -->
      <ul
        class="position-relative px-3 layer-container"
        v-if="templateJSON.length > 0"
      >
        <!-- -->
        <draggable
          v-model="comTemplateJSON"
          :options="{ animation: 500 }"
          @change="change"
        >
          <transition-group>
            <li
              v-for="(v, k) in templateJSON"
              :key="v.id"
              class="py-2 d-flex justify-content-between w-100"
              @mouseenter="mouseenter(v)"
            >
              <div class="text-small text-muted">{{ v.id }}{{ v.desc }}</div>
              <div>
                <i
                  class="text-red el-icon-delete"
                  @click="deleteItem(v, k)"
                ></i>
              </div>
            </li>
          </transition-group>
        </draggable>
      </ul>
      <div v-else>
        <div class="text-center text-muted text-small">没有图片显示</div>
        <div class="text-center">
          <img
            src="@/assets/images/undraw_fitting_piece_re_pxay.svg"
            class="w-50"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
// 引入拖拽组件
import draggable from "vuedraggable";
import { mapGetters } from "vuex";
import { removeShape, resetTemplateJSON } from "../mixin/store.utils";
export default {
  name: "demo",
  components: {
    //调用组件
    draggable,
  },
  data() {
    return {
      list: {},
      current: undefined,
    };
  },
  computed: {
    ...mapGetters(["templateJSON"]),
    comTemplateJSON: {
      get() {
        return this.templateJSON;
      },
      set(value) {
        resetTemplateJSON.call(this, value);
      },
    },
  },
  methods: {
    mouseenter(v) {
      this.current = v;
    },
    /* 删除元素 */
    deleteItem(v, k) {
      removeShape.call(this, k);
      this.$message.success("删除成功");
    },
    change(value, older) {
      var sourseData = this.templateJSON
        .reduce((acc, item) => {
          acc.push(item.z);
          return acc;
        }, [])
        .sort((a, b) => {
          return b - a;
        });
      var maxZ = sourseData[0];
      var minZ = sourseData[this.templateJSON.length - 1];
      if (value.oldIndex < value.newIndex) {
        value.moved.element.z = maxZ + 1;
      } else {
        // value.moved.element.z = minZ;
      }
    },
  },
};
</script>
<style lang="scss" scoped>
ul {
  transition: 0.2s;

  li {
    background-color: #f8f8f8;
    padding: 0 10px;
    border-radius: var(--border-radius);
    cursor: move;
    margin-bottom: 10px;
    transition: 0.2s;

    &:last-child {
      margin-bottom: 0;
    }

    &:hover {
      background-color: #ececec;
    }

    i:hover {
      cursor: pointer;
    }
  }
}

.layer-container {
  overflow-y: auto;
  max-height: 740px;
}
</style>
