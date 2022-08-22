<template>
  <div class="d-flex side-attribute mt-3 px-3">
    <div class="common">
      <div class="title">
        <i class="el-icon-s-opportunity text-primary mr-2"></i>
        <span class="text-small">基本属性</span>
      </div>

      <div class="config-list pb-2">
        <ul>
          <li class="d-flex justify-content-between">
            <div>
              <span>x轴</span>
              <input v-model.lazy.number="x" max="60" />
            </div>
            <div>
              <span>y轴</span>
              <input v-model.lazy.number="y" />
            </div>
          </li>
          <li class="d-flex justify-content-between py-2 mt-2">
            <div>
              <span>宽</span>
              <input v-model.lazy.number="width" max="60" />
            </div>
            <div>
              <span>高</span>
              <input v-model.lazy.number="height" />
            </div>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { setShapeInfo } from "../mixin/store.utils";
export default {
  data() {
    return {
      currentObject: {
        title: "",
        list: [],
        x: 0,
        y: 0,
        width: 0,
        height: 0,
      },
    };
  },
  computed: {
    ...mapGetters(["templateJSON", "active"]),
    x: {
      get() {
        if (!this.templateJSON[this.active]) return 0;
        return this.templateJSON[this.active].x;
      },
      set(x) {
        setShapeInfo.call(this, "x", x);
      },
    },
    y: {
      get() {
        if (!this.templateJSON[this.active]) return 0;
        return this.templateJSON[this.active].y;
      },
      set(y) {
        setShapeInfo.call(this, "y", y);
      },
    },
    width: {
      get() {
        if (!this.templateJSON[this.active]) return 0;
        return this.templateJSON[this.active].width;
      },
      set(width) {
        setShapeInfo.call(this, "width", width);
      },
    },
    height: {
      get() {
        if (!this.templateJSON[this.active]) return 0;
        return this.templateJSON[this.active].height;
      },
      set(height) {
        setShapeInfo.call(this, "height", height);
      },
    },
  },
};
</script>

<style lang="scss" scoped>
.config-list {
  margin-top: var(--content-padding);
  font-size: 12px;
  letter-spacing: 2px;
  ul {
    li {
      background-color: white;
    }
    span {
      display: inline-block;
      width: 50px;
    }
    input {
      display: inline-block;
      width: 50px;
      outline: none;
      border: none;
      border-bottom: #d9d9d9 solid 1px;
      text-align: center;
      user-select: none !important;
      color: #999999;
    }
  }
}
.line {
  height: 10px;
  background-color: white;
}
.title {
  font-weight: bold;
}
.side-attribute {
  flex-direction: column;
  display: flex;
  height: 100%;
  .help-info,
  .common {
    flex: 1;
  }
}
.help-info {
  li {
    list-style: decimal;
  }
}
</style>