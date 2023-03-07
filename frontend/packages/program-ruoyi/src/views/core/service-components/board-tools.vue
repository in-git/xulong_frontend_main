<template>
  <div class="board-tools absolute bg-white py-3 px-4 border-2">
    <ul class="flex justify-between align-center">
      <li>
        <div class="image-container" @click="dragCanvas">
          <el-tooltip
            class="item"
            effect="dark"
            :content="dragCavnas.desc"
            placement="top-start"
          >
            <img :src="dragCavnas.src" width="30" />
          </el-tooltip>
        </div>
      </li>
      <li
        v-for="(item, k) in list"
        :key="k"
        class="cursor-pointer flex flex-s"
        :class="[{ disabled: item.disabled }]"
        @click="item.action"
      >
        <div class="image-container">
          <el-tooltip
            class="item"
            effect="dark"
            :content="t[item.desc]"
            placement="top-start"
          >
            <i :class="[item.icon, `text-${item.color}`]" class="text-22"></i>
          </el-tooltip>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { clearStage, setRedo, setStage, setUndo, zoom } from "../mixin/store";
export default {
  data() {
    return {
      t: undefined,
      tc: undefined,
      dragCavnas: {
        desc: "拖拽画布",
        src: require("../image/hand.svg"),
        active: require("../image/hand-active.svg"),
        unActive: require("../image/hand.svg"),
        canDrag: false,
      },
      list: [
        // {
        //   icon: "el-icon-refresh-left",
        //   desc: "撤销",
        //   color: "gray",
        //   disabled: true,
        //   action: () => {
        //     setUndo.call(this);
        //   },
        // },
        // {
        //   icon: "el-icon-refresh-right",
        //   desc: "反撤销",
        //   color: "gray",
        //   disabled: true,
        //   action: () => {
        //     setRedo.call(this);
        //   },
        // },
        {
          icon: "el-icon-zoom-in",
          desc: "放大",
          color: "gray",
          disabled: false,
          action: () => {
            zoom.call(this, this.stage.scale + 0.1);
          },
        },
        {
          icon: "el-icon-zoom-out",
          desc: "缩小",
          color: "gray",
          disabled: false,
          action: () => {
            zoom.call(this, this.stage.scale - 0.1);
          },
        },
        {
          icon: "el-icon-delete",
          desc: "清空画布",
          color: "red",
          disabled: false,
          action: () => {
            clearStage.call(this);
          },
        },
        // {
        //   icon: "el-icon-s-tools",
        //   desc: "设置",
        //   color: "blue",
        //   disabled: false,
        //   action: function () {},
        // },
      ],
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  computed: {
    ...mapGetters(["stage", "status", "templateList"]),
  },
  methods: {
    /* 允许拖拽canvas */
    dragCanvas() {
      setStage.call(this, { draggable: !this.stage.draggable });
      this.dragCavnas.src = this.stage.draggable
        ? this.dragCavnas.active
        : this.dragCavnas.unActive;
    },
  },
  watch: {
    "stage.draggable"(value) {
      this.dragCavnas.src = value
        ? this.dragCavnas.active
        : this.dragCavnas.unActive;
    },
    "status.redo": {
      handler(status) {
        this.list[1].disabled = !status;
      },
      deep: true,
    },
    "status.undo"(status) {
      this.list[0].disabled = !status;
    },
  },
};
</script>

<style lang="scss" scoped>
.board-tools {
  $w: 300px;
  bottom: 40px;
  background-color: white !important;
  width: $w;
  left: calc(50% - 150px);
}
.image-container {
  display: inline-block;
}
li {
  width: 30px;
  height: 30px;
  cursor: pointer;
}
.disabled {
  pointer-events: none;
  i {
    color: #ddd;
  }
}
</style>
