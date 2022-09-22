<template>
  <div class="device text-12 p-2" v-hotkey="keymap">
    <base-container>
      <div class="text-bold text-24">价签设备管理</div>

      <div class="flex mt-4 justify-between">
        <div>
          <el-button type="primary" size="mini">
            <i class="el-icon-plus"></i>
            <span>添加价签</span>
          </el-button>
        </div>

        <div class="flex align-center">
          <div class="text-nowrap mr-4 text-gray">
            <el-button type="text" size="mini">
              <span class="text-gray mr-1">筛选</span>
              <i class="el-icon-sort"></i>
            </el-button>
          </div>
          <el-input
            v-model="keyword"
            size="mini"
            class="mr-2"
            placeholder="根据价签ID进行搜索"
          ></el-input>
          <el-button type="primary" size="mini">搜索</el-button>
        </div>
      </div>
    </base-container>

    <!--分割线 -->
    <el-divider class="my-1"></el-divider>

    <!-- 卡片列表 -->

    <base-container class="p-2">
      <div class="card-list">
        <ul v-if="devicedList.length > 0">
          <li
            class="p-2 relative flex-1"
            v-for="(v, k) in devicedList"
            :key="k"
            :class="[{ active: v.checked }]"
            @contextmenu="itemContextmenu(v)"
            @click="selectDevice(v)"
          >
            <div class="flex justify-between tag-photo">
              <div class="text-center flex-1">
                <div class="text-gray text-8 tag-size">680x380</div>
              </div>
            </div>
            <!-- 商品名 -->
            <div class="mt-2 flex align-center">
              <div class="text-bold text-14 mr-2">{{ v.goodsName }}</div>
              <div class="flex">
                <el-tag size="mini" type="info" class="flex align-center">
                  <span class="online mr-1"></span>
                  <span class="text-8">在线</span>
                </el-tag>
              </div>
            </div>
            <!-- 底部信息 -->
            <div class="mt-3 flex align-center">
              <x-text :text="v.tagId" class="text-gray" :w="60"></x-text>
              <el-divider direction="vertical"></el-divider>
              <div class="flex align-bottom text-gray">
                <img
                  src="../../../assets/images/battery.svg"
                  alt="battery"
                  class="mr-1"
                />
                <span>60%</span>
              </div>
              <el-divider direction="vertical"></el-divider>
              <div>模板名称</div>
            </div>
          </li>
        </ul>
        <div v-else class="w-50 m-auto">
          <empty :desc="'暂时没有商品'"></empty>
        </div>
      </div>
    </base-container>

    <!-- 菜单 -->
    <drag :x="menu.x" :y="menu.y" v-show="menu.show">
      <div class="menu p-2">
        <ul>
          <li class="flex px-3 py-2 cursor-pointer">
            <i class="el-icon-delete"></i>
            <div class="text">删除</div>
          </li>
        </ul>
      </div>
    </drag>
  </div>
</template>

<script>
import BaseContainer from "@/views/core/components/base-container.vue";
import { listPriceTag } from "@/api/priceTag/priceTag";
import Empty from "@/views/core/components/empty.vue";
import XText from "@/views/core/components/x-text.vue";
import Drag from "@/views/core/components/drag.vue";
export default {
  mounted() {
    this.listPriceTag();
  },
  components: {
    BaseContainer,
    Empty,
    XText,
    Drag,
  },
  data() {
    return {
      keyword: "",
      /* 设备列表,核心 */
      devicedList: [],
      /* 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 60,
        status: undefined,
        totalPage: 0,
      },
      /* 鼠标右键 */
      menu: {
        x: 0,
        y: 0,
        show: false,
      },
    };
  },
  methods: {
    /* 上一页 */
    prePage() {
      var { pageNum } = this.queryParams;
      if (pageNum > 0) {
        this.queryParams.pageNum--;
        this.listPriceTag();
      }
    },
    /* 下一页 */
    nextPage() {
      var { pageNum, totalPage } = this.queryParams;
      if (pageNum < totalPage) {
        this.queryParams.pageNum++;
        this.listPriceTag();
      }
    },
    /* 选择某一个列表元素 */
    selectDevice(item) {
      item.checked = !item.checked;
    },
    /* 查询列表信息 */
    listPriceTag() {
      listPriceTag(this.queryParams).then((res) => {
        this.devicedList = [];
        for (let index = 0; index < res.rows.length; index++) {
          res.rows[index].checked = false;
          this.devicedList.push(res.rows[index]);
        }
        // this.devicedList = res.rows;
        this.queryParams.totalPage = Math.ceil(
          res.total / this.queryParams.pageSize
        );
      });
    },
    /* 鼠标右键 */
    itemContextmenu(item) {
      this.selectDevice(item);
      const { x, y } = window.event;
      window.event.preventDefault();
      this.menu.x = x;
      this.menu.y = y;
      this.menu.show = true;
    },
    /* 全选所有 */
    selectAll() {
      this.devicedList.forEach((item) => {
        item.checked = true;
      });
    },
    /* 反选所有 */
    unSelectAll() {
      this.devicedList.forEach((item) => {
        item.checked = false;
      });
    },
    /* 删除选中的元素 */
    deleteCheckedItems() {
      this.devicedList.forEach((item) => {
        if (item.checked) {
          console.log("删除", item.tagId);
        }
      });
    },
  },
  computed: {
    /*  */
    keymap() {
      return {
        delete: () => {
          console.log("delete");
          this.deleteCheckedItems();
        },
        "ctrl+a": () => {
          this.selectAll();
        },
        ESC: () => {
          this.unSelectAll();
        },
      };
    },
  },
};
</script>
<style lang="scss" scoped>
$green: #13ce66;
$primary: #1890ff;
.menu {
  box-shadow: 0 0 5px #38383854;
  background-color: #fff;
  border-radius: 5px;
  li {
    min-width: 150px;
    border-radius: 5px;
    &:hover {
      background-color: #eeeeeed3;
    }
  }
  .text {
    flex: 1;
    text-align: center;
  }
}
/* 分页 */
.pages {
  position: fixed;
  left: 50%;
  bottom: 5px;
}
.tag-preview {
  position: absolute;
  left: 0;
  top: 0%;
}
.card-list {
  user-select: none;
  ul {
    $gap: 40px;
    column-gap: $gap;
    row-gap: $gap / 2;
    display: grid;
    grid-template-columns: repeat(auto-fit, 240px);
    place-items: center;
    justify-content: space-between;
  }
  li {
    width: 240px;
    height: 170px;
    border: 1px solid #eee;
    border-radius: 5px;
    position: relative;
  }
  li.active {
    border: 1px solid $primary;
  }
}
.edit {
  button {
    padding: 0;
  }
}

div.dot {
  $wh: 4px;
  width: $wh;
  height: $wh;
  border-radius: 50%;
}
div.progress {
  width: 60px;
  background-color: white;
  border: 1px solid $green;
  border-radius: 5px;
  height: 10px;
  padding: 1px;
  div.percent {
    width: 100%;
    height: 100%;
    border-radius: 5px;
    background-color: $green;
  }
}
.text-desc {
  width: 35px;
  display: inline-block;
}
.device {
  height: 100%;
}
.text-gray {
  color: #999;
}
.mini-button ::v-deep button {
  padding: 0;
}
.m-auto {
  margin: auto;
}
.tag-photo {
  background-color: #f8f8f8;
  min-height: 90px;
  border-radius: 5px;
  position: relative;
  .tag-size {
    position: absolute;
    bottom: 5px;
    left: 5px;
  }
}

%status {
  $wh: 8px;
  width: $wh;
  height: $wh;
  border-radius: 50%;
  display: inline-block;
}
.online {
  @extend %status;
  background-color: $green;
}

.offline {
  @extend %status;
  background-color: gray;
}
</style>