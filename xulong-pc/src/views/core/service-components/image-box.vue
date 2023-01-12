<template>
  <div class="image-box flex flex-s">
    <div class="inner p-4 border-2 flex flex-col gr-4">
      <div class="nav-head flex justify-between">
        <span>{{ t["选择图片"] }}</span>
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
              :class="{ active: key === active }"
              class="cursor-pointer"
              @click="selectType(item, key)"
            >
              {{ item.text }}
            </li>
          </ul>
        </div>

        <div class="flex-1 bgcolor">
          <ul class="p-2 flex flex-wrap gr-2 image-list">
            <li
              class="overflow-hidden flex flex-s p-2 border-1 cursor-pointer"
              v-for="(item, n) in currentItem"
              :key="n"
              @click="selectImage(item)"
            >
              <img class="border-1 image" width="100" :src="origin + item" />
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

const getType = (requireContext) => {
  const typeNameList = [
    {
      type: "fruit",
      text: "水果",
    },
    {
      type: "brand",
      text: "品牌",
    },
  ];
  return requireContext.keys().map((item) => {
    item = item.replace(/\.\//, "").split("/");
    var type = item[0];
    typeNameList.find((e) => {
      if (e.type === type) {
        if (
          typeList.findIndex((el) => {
            if (el.type === e.type) {
              return true;
            }
          }) < 0
        )
          typeList.push(e);
      }
    });

    return typeList;
  });
};
var navList = getType(images);
let getImageBytype = (currentType) => {
  let list = [];
  images.keys().filter((item) => {
    var res = item.replace(/\.\//, "").split("/");
    var type = res[0];
    if (type === currentType) {
      list.push(res.join("/"));
    }
  });
  return list;
};
typeList = typeList.filter((item) => {
  navList.forEach((e) => {
    if (e.type === item.type) {
      item.items.push(e);
    }
  });
  return item;
});
export default {
  created(){
    this.t=this.$t("模板模块")
    this.tc=this.$tc("公共模块")
  },
  data() {
    return {
      origin: window.location.origin + "//static/",
      active: 1,
      typeList,
      currentItem: getImageBytype("fruit"),
      nav: {
        list: navList,
        type: "fruit",
      },
      t:null,
      tc:null,
    };
  },
  methods: {
    closeImageBox() {
      closeImageBox.call(this);
    },
    selectType(item, key) {
      this.active = key;
      this.currentItem = getImageBytype(item.type);
      console.log(this.currentItem);
    },
    selectImage(item) {
      var img = new Image();
      img.src = this.origin + item;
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
        this.$bus.$emit("upload", true);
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
  padding-top: 0 !important;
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
    flex-basis: 80px;
    height: 80px;
    border: 2px solid #fff;
  }
}
hr {
  border-bottom: 1px solid #000 !important;
  width: 100%;
}
</style>
