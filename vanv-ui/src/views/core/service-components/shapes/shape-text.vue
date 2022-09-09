<template>
  <div>
    <div class="text-bold">基础配置</div>
    <ul class="flex justify-between font-style my-4 py-2 px-4">
      <li
        class="flex align-center cursor-pointer"
        v-for="(v, k) in fontStyle"
        :key="k"
        @click="v.actions(v)"
        :class="{ active: v.active }"
      >
        <img :src="v.img" width="24px" alt="img" />
      </li>
    </ul>
    {{ id }}
    <config-panel title="字体大小" align="bottom">
      <el-select v-model="fontSize" placeholder="请选择">
        <el-option
          v-for="item in fontSzieList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </config-panel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import configPanel from "../../components/config-panel.vue";
import { bold, setDecoration, setFontStyle } from "../../mixin/font.store";
import { getById } from "../../mixin/store";
export default {
  components: { configPanel },
  data() {
    return {
      /* 激活字体样式选择 */
      fontStyle: [
        {
          img: require("../../image/font/b.svg"),
          desc: "加粗",
          active: false,
          actions: (item) => {
            bold.call(this);
            item.active = !item.active;
          },
          keyword: "bold",
        },
        {
          img: require("../../image/font/u.svg"),
          desc: "下划线",
          active: false,
          actions: (item) => {
            item.active = !item.active;
            var item = getById.call(this, this.id);
            console.log(item.decoration);
            if (item.decoration === "line-through" || !item.decoration) {
              setDecoration.call(this, "underline");
            } else if (item.decoration === "underline") {
              setDecoration.call(this, null);
            }
            this.fontStyle[2].active = false;
          },
        },
        {
          img: require("../../image/font/s.svg"),
          desc: "删除线",
          active: false,
          actions: (item) => {
            item.active = !item.active;
            var item = getById.call(this, this.id);
            console.log(item.decoration);
            if (item.decoration === "underline" || !item.decoration) {
              setDecoration.call(this, "line-through ");
            } else if (item.decoration === "line-through ") {
              setDecoration.call(this, null);
            }
            this.fontStyle[1].active = false;
          },
        },
        {
          img: require("../../image/font/i.svg"),
          desc: "倾斜",
          active: false,
          actions: (item) => {
            item.active = !item.active;
            setFontStyle.call(this);
          },
          keyword: "fontStyle",
        },
      ],
      fontSize: 12,
      fontSzieList: [],
    };
  },
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
  },
  mounted() {
    Array.from({ length: 12 }, (v, i) => i + 1).forEach((item) => {
      this.fontSzieList.push({
        value: 11 + item,
        label: 11 + item + "px",
      });
    });
  },
  watch: {
    id: {
      handler(id) {
        console.log("run");
        var item = getById.call(this, id);
        for (const key in this.fontStyle) {
          var index = this.fontStyle[key].keyword;
          this.fontStyle[key].active = item[index];
        }
      },
      immediate: true,
    },
  },
};
</script>

<style lang="scss" scoped>
.font-style {
  background-color: #333;
  border-radius: 5px;
}
li {
  border-radius: 3px;
}
li.active {
  background-color: #999;
}

::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
}
</style>