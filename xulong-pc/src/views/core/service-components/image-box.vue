<template>
  <div class="image-box flex flex-s">
    <div class="inner p-4 border-2 flex flex-col gr-4">
      <div class="nav-head flex justify-between">
        <span>选择图片</span>
        <div>
          <el-button
            @click="closeImageBox"
            icon="el-icon-close"
            size="mini"
            circle
          ></el-button>
        </div>
      </div>

      <div class="flex flex-1 gc-2">
        <div class="nav-list bgcolor">
          <ul class="h-100">
            <li
              v-for="(item, key) in typeList"
              :key="key"
              :class="{ active: key === nav.active }"
              class="cursor-pointer"
            >
              {{ item.text }}
            </li>
          </ul>
        </div>

        <div class="flex-1 bgcolor">
          <ul class="p-2 flex flex-wrap gr-2 image-list justify-between">
            <li
              class="overflow-hidden flex flex-s p-2 border-1 cursor-pointer"
              v-for="(item, n) in nav.list"
              :key="n"
              @click="selectImage(item)"
            >
              <img class="border-1 image" width="100" :src="item.src" />
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { closeImageBox } from "../mixin/addon.store";
import { getById } from "../mixin/store.utils";

const images = require.context("../../../../public/static/", true, /\.*/);
let typeList = [];

const requireAll = (requireContext) => {
  const typeNameList = [
    {
      key: "fruit",
      text: "水果",
    },
  ];
  var path = requireContext.keys().map((item) => {
    item = item.replace(/\.\//, "").split("/");
    var type = item[0];
    var name = item[1];
    typeList.push(
      typeNameList.find((e) => {
        if (e.key === type) {
          return e;
        }
      })
    );
    console.log();
    let origin = window.location.origin + "/epts/static/";
    return {
      type,
      name,
      src: origin + type + "/" + name,
    };
  });
  return path;
};
var navList = requireAll(images);
export default {
  data() {
    return {
      typeList,
      nav: {
        list: navList,
        active: 0,
        type: "fruit",
      },
    };
  },
  methods: {
    closeImageBox() {
      closeImageBox.call(this);
    },
    selectImage(item) {
      var img = new Image();
      img.src = item.src;
      img.setAttribute("crossOrigin", "Anonymous");
      img.crossOrigin = "anonymous";
      img.onload = () => {
        var canvas = document.createElement("canvas");
        canvas.hidden = true;
        canvas.width = img.width;
        canvas.height = img.height;
        const ctx = canvas.getContext("2d");
        ctx.drawImage(img, 0, 0);
        var base64 = canvas.toDataURL("image/png");
        const obj = getById.call(this, this.id);
        obj.src = base64;
        this.closeImageBox();
      };
    },
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
};
</script>

<style lang="scss" scoped>
.image-box {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  background-color: #5e5e5e33;
  .inner {
    background-color: white;
    width: 600px;
    height: 400px;
    overflow: hidden;
  }
  .nav-head {
    $hh: 42px;
    height: $hh;
    line-height: $hh;
    border-bottom: 1px solid #eee;
  }
  .nav-list {
    width: 100px;
    height: 100%;
    li {
      line-height: 32px;
      background-color: #eee;
      padding: 0 16px;
      margin-bottom: 16px;
      text-align: center;
    }
    li.active {
      color: white;
      background-color: #1890ff;
    }
  }
}
.bgcolor {
  background-color: #f5f5f5;
}
.image-list {
  height: 100%;
  overflow-y: auto;
  max-height: 320px;
  .image {
    object-fit: contain;
    width: 100%;
    height: 100%;
  }
  li {
    flex-basis: 100px;
    height: 80px;
    border: 2px solid #fff;
  }
}
hr {
  border-bottom: 1px solid #000 !important;
  width: 100%;
}
</style>
