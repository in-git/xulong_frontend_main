<template>
  <div>
    <div class="wrap px-3 py-2">
      <u class="d-flex justify-content-between align-items-center">
        <li
          v-for="(v, k) in actionList"
          :key="k"
          class="text-center"
          @click="v.click"
        >
          <div>
            <img :src="v.img" alt="img" width="24" />
          </div>
          <div>
            <span v-text="v.text"></span>
          </div>
        </li>
      </u>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { setShapeInfoByIndex } from "../../mixin/store.utils";

export default {
  name: "x-multipleSelect",
  computed: {
    ...mapGetters(["multipleSelect", "templateJSON"]),
  },
  data() {
    return {
      actionList: [
        {
          img: require("../../image/align/align-center.svg"),
          text: "居中",
          click: () => {
            this.center();
          },
        },
        {
          img: require("../../image/align/align-left.svg"),
          text: "靠左",
          click: () => {
            this.left();
          },
        },
        {
          img: require("../../image/align/align-right.svg"),
          text: "靠右",
          click: () => {
            this.right();
          },
        },
        {
          img: require("../../image/align/align-bottom.svg"),
          text: "靠下",
          click: () => {
            this.bottom();
          },
        },
      ],
      config:null
    };
  },
  methods: {
    center() {
      var canvasInfo = document.querySelector(".canvas").getBoundingClientRect();
      var { domList } = this.multipleSelect;
      var selectAreaInfo = document.querySelector(".select-area").getBoundingClientRect();
      let offsetLeft = selectAreaInfo.left - canvasInfo.left;
      var centerX = offsetLeft + selectAreaInfo.width / 2;
      domList.forEach((index) => {
        var width = this.templateJSON[JSON.parse(index)].width;
        setShapeInfoByIndex.call(this, index, "x", centerX - width / 2);
      });
    },
    left() {
      var canvas = document.querySelector(".canvas");
      var canvasInfo = canvas.getBoundingClientRect();

      var selectArea = document.querySelector(".select-area");
      var selectAreaInfo = selectArea.getBoundingClientRect();

      var { domList } = this.multipleSelect;
      domList.forEach((index) => {
        setShapeInfoByIndex.call(
          this,
          index,
          "x",
          selectAreaInfo.left - canvasInfo.left
        );
      });
    },
    right() {
      var canvas = document.querySelector(".canvas");
      var canvasInfo = canvas.getBoundingClientRect();

      var selectArea = document.querySelector(".select-area");
      var selectAreaInfo = selectArea.getBoundingClientRect();

      var { domList } = this.multipleSelect;
      domList.forEach((index) => {
        setShapeInfoByIndex.call(
          this,
          index,
          "x",
          selectAreaInfo.right -
            canvasInfo.left -
            this.templateJSON[index].width
        );
      });
    },
    bottom() {
      var canvas = document.querySelector(".canvas");
      var canvasInfo = canvas.getBoundingClientRect();

      var selectArea = document.querySelector(".select-area");
      var selectAreaInfo = selectArea.getBoundingClientRect();

      var { domList } = this.multipleSelect;
      domList.forEach((index) => {
        setShapeInfoByIndex.call(
          this,
          index,
          "y",
          selectAreaInfo.bottom -
            canvasInfo.top -
            this.templateJSON[index].height
        );
      });
    },
  },
};
</script>

<style lang="scss" scoped>
img {
  cursor: pointer;
}
ul,
li {
  cursor: pointer;
  list-style: none;
  font-size: 12px;
}
</style>