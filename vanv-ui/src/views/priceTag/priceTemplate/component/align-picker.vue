<template>
  <div>
    <ul class="d-flex justify-content-between">
      <li class="cursor-pointer x-btn" v-for="(v,k) in list" :key="k" @click="selectItem(v)">
        <el-tooltip effect="dark" :content="v.desc" placement="bottom">
          <img :src="v.src" :alt="v.desc" width="24" :style="{transform:`rotate(${v.rotate}deg)`}" />
        </el-tooltip>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  data() {
    return {
      list: [
        /* 
          class：直接影响效果的类名 
          type: 影响的类型，用于辨别唯一ID
          */
        {
          desc: "顶部对齐",
          src: require("../image/align/top-left.svg"),
          class: "justify-content-start",
          type: "top-left",
        },
        {
          desc: "水平居中",
          src: require("../image/align/top-center.svg"),
          class: "justify-content-center",
          type: "top-center",
        },
        {
          desc: "顶部右对齐",
          src: require("../image/align/top-right.svg"),
          class: "justify-content-end",
          type: "top-right",
          rotate: 0,
        },

       
        {
          desc: "水平垂直靠左",
          src: require("../image/align/left.svg"),
          class: "justify-content-start align-items-center",
          type: "bottom",
          rotate: 0,
        },
         /*  */
        {
          desc: "水平垂直居中",
          src: require("../image/align/middle.svg"),
          class: "align-items-center justify-content-center",
          type: "middle",
        },
        {
          desc: "水平垂直靠右",
          src: require("../image/align/middle-right.svg"),
          class: "justify-content-end align-items-center",
          type: "middle-right",
        },

        {
          desc: "底部靠左",
          src: require("../image/align/bottom-left.svg"),
          class: "justify-content-start align-items-end",
          type: "bottom-left",
        },
        {
          desc: "底部居中",
          src: require("../image/align/bottom-center.svg"),
          class: "justify-content-center align-items-end",
          type: "bottom-center",
        },
        {
          desc: "底部靠右",
          src: require("../image/align/bottom-right.svg"),
          class: "justify-content-end align-items-end",
          type: "bottom-right",
        },
      ],
      active: {},
    };
  },
  methods: {
    selectItem(v) {
      this.active = v;
      this.$emit("update:active", v);
    },
  },
};
</script>
<style lang="scss" scoped>
</style>