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
      >
        <div class="image-container">
          <el-tooltip
            class="item"
            effect="dark"
            :content="item.desc"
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
export default {
  data() {
    return {
      dragCavnas: {
        desc: "拖拽画布",
        src: require("../image/hand.svg"),
        active: require("../image/hand-active.svg"),
        unActive: require("../image/hand.svg"),
        canDrag: false,
      },
      list: [
        {
          icon: "el-icon-refresh-left",
          desc: "撤销",
          color: "gray",
          disabled: false,
        },
        {
          icon: "el-icon-refresh-right",
          desc: "反撤销",
          color: "gray",
          disabled: true,
        },
        {
          icon: "el-icon-zoom-out",
          desc: "放大",
          color: "gray",
          disabled: false,
        },
        {
          icon: "el-icon-zoom-in",
          desc: "缩小",
          color: "gray",
          disabled: false,
        },
        {
          icon: "el-icon-delete",
          desc: "删除",
          color: "red",
          disabled: false,
        },
      ],
    };
  },
  methods: {
    /* 允许拖拽canvas */
    dragCanvas() {
      this.canDrag = !this.canDrag;
      this.dragCavnas.src = this.canDrag
        ? this.dragCavnas.active
        : this.dragCavnas.unActive;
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