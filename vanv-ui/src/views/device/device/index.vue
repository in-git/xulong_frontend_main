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
        <div v-if="getChecked().length > 1" class="flex align-center">
          <div class="text-gray mr-4 text-10">
            共选中 <span class="text-blue">{{ getChecked().length }}</span> 项
          </div>
          <el-button plain type="info" size="mini">批量上线</el-button>
          <el-button plain type="info" size="mini">批量下线</el-button>
          <el-button plain type="info" size="mini">批量解绑商品</el-button>
          <el-button plain type="info" size="mini">批量解绑模板</el-button>
          <el-button plain type="danger" size="mini">批量删除</el-button>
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
            @click="toggleChecked(v)"
            @dblclick="openBindView(v)"
          >
            <div class="flex justify-between tag-photo">
              <div class="text-center flex-1">
                <div class="text-gray text-8 tag-size">680x380</div>
              </div>
            </div>
            <!-- 商品名 -->
            <div class="mt-2 flex justify-between align-center">
              <div class="flex">
                <div class="text-bold text-14 mr-2 flex align-center">
                  <div class="mr-2 goods-name text-nowrap">
                    <i class="el-icon-s-goods text-blue mr-2"></i>
                    <span v-if="v.goodsName" class="text-nowrap">{{
                      v.goodsName
                    }}</span>
                    <span v-else class="text-red">未绑定</span>
                  </div>
                </div>
              </div>
              <div v-if="v.templateId" class="binding-tag flex flex-s">
                <x-text :text="v.templateName" :w="40"></x-text>
              </div>
              <div v-else>
                <el-button
                  type="text"
                  size="mini"
                  @click.stop.prevent="() => false"
                  >绑定模板
                </el-button>
              </div>
            </div>
            <!-- 底部信息 -->
            <div class="mt-3 flex align-center justify-between">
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
              <!-- 在线状态 -->
              <div class="flex align-center flex-col" v-if="v.status === 1">
                <el-tooltip content="下线该价签" placement="top">
                  <div>
                    <span class="offline mr-1"></span>
                    <span class="text-8 text-gray">在线</span>
                  </div>
                </el-tooltip>
              </div>

              <!-- 离线状态 -->

              <!-- 在线状态 -->
              <div
                class="flex align-center flex-col cursor-pointer"
                v-else
                @click.stop="online"
              >
                <el-tooltip content="上线该价签" placement="top">
                  <div>
                    <span class="offline mr-1"></span>
                    <span class="text-8 text-gray">离线</span>
                  </div>
                </el-tooltip>
              </div>
              <el-divider direction="vertical"></el-divider>
              <div>
                <el-button
                  type="text"
                  size="mini"
                  @click.stop="itemContextmenu(v)"
                >
                  <i class="el-icon-d-arrow-right"></i>
                </el-button>
              </div>
            </div>
          </li>
        </ul>
        <div v-else class="w-50 m-auto text-center">
          <empty :desc="'暂时没有发现价签'"></empty>
          <el-button type="primary" size="mini" class="mt-4">
            <span>添加一个</span>
          </el-button>
        </div>
      </div>
    </base-container>

    <!-- 绑定 -->
    <div class="banding" v-if="banding.show">
      <div class="inner flex flex-col">
        <div class="flex justify-between nav py-4 px-4 align-center">
          <div class="text-16 text-bold">
            <i class="el-icon-aim mr-2"></i>
            <span>绑定商品</span>
          </div>
          <div class="flex align-center">
            <div class="flex align-center">
              <span class="px-4">已绑定商品</span>
              <span
                class="banding-tag px-6 py-1"
                v-if="banding.data.goodsName"
                v-text="banding.data.goodsName"
              ></span>
              <div v-else class="text-gray flex align-center">
                <span class="text-gray mr-2">暂未绑定</span>
                <el-button type="text" icon="el-icon-plus"></el-button>
              </div>
            </div>
            <div class="flex align-center">
              <span class="px-4">价签ID</span>
              <x-text
                :text="banding.data.tagId"
                class="banding-tag px-6 py-1"
                :w="140"
              ></x-text>
            </div>
            <div>
              <span class="px-4">分辨率</span>
              <span class="banding-tag px-6 py-1">26*45</span>
            </div>
            <div>
              <span class="px-4">颜色</span>
              <span class="banding-tag px-6 py-1">黑白</span>
            </div>
          </div>
        </div>
        <!-- 绑定模块 -->
        <div class="flex-1 flex banding-view">
          <div class="flex-2 p-4 bg-white">
            <div class="text-bold">模板列表</div>
            <ul class="template-list" v-loading="template.list.length === 0">
              <li
                class="template-item mb-4 relative"
                v-for="(v, k) in template.list"
                :key="k"
              >
                <div
                  class="template-name px-2 text-gray"
                  v-text="v.templateName"
                ></div>
              </li>
            </ul>
          </div>
          <!-- 绑定商品模式-->
          <!-- 预览模式 ,-->
          <div class="flex-5 p-4 bg-white flex flex-col">
            <div class="flex-1 preview">
              <div
                class="empty flex flex-s flex-col h-100"
                v-if="!showGoodsTable"
              >
                <img src="@/assets/images/empty-cat.svg" alt="empty-cat" />
                <div class="my-4">目前没有绑定商品</div>
                <el-button
                  type="primary"
                  class="px-4"
                  size="mini"
                  @click="listGoods"
                >
                  立即绑定
                </el-button>
              </div>

              <!-- 商品列表 -->
              <div v-else>
                <ul>
                  <el-table :data="goodsList" style="width: 100%">
                    <el-table-column
                      prop="goodsName"
                      label="商品名字"
                      width="180"
                    >
                    </el-table-column>
                    <el-table-column prop="salePrice" label="售价" width="180">
                    </el-table-column>
                    <el-table-column prop="createTime" label="创建时间">
                    </el-table-column>
                    <el-table-column prop="memberPrice" label="会员价">
                    </el-table-column>
                    <el-table-column label="操作">
                      <template slot-scope="scope">
                        <el-button
                          size="mini"
                          @click="selectGoods(scope.row, scope.$index)"
                          >选择商品
                        </el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </ul>
              </div>
            </div>

            <!-- 绑定 -->
            <div class="banding-action flex justify-right">
              <el-button type="text" size="mini" icon="el-icon-goods">
                更换绑定商品
              </el-button>
              <el-button
                type="primary"
                circle
                size="mini"
                icon="el-icon-edit"
              ></el-button>

              <el-button type="primary" size="mini" @click="closeBindingView">
                保存
              </el-button>
            </div>
          </div>
        </div>

        <!-- end -->
      </div>
    </div>

    <!-- 菜单 -->
    <drag :x="menu.x" :y="menu.y" v-show="menu.show" v-close>
      <div class="menu py-2">
        <ul>
          <li
            class="flex px-3 mb-1 cursor-pointer"
            v-for="(v, k) in menu.list"
            :key="k"
            @click="menuAction(v)"
          >
            <div class="text" v-text="v.text"></div>
          </li>
        </ul>
      </div>
    </drag>
  </div>
</template>

<script>
import BaseContainer from "@/views/core/components/base-container.vue";
import { delPriceTag, listPriceTag } from "@/api/priceTag/priceTag";
import Empty from "@/views/core/components/empty.vue";
import XText from "@/views/core/components/x-text.vue";
import Drag from "@/views/core/components/drag.vue";
import { listTemplate } from "@/api/template/template";
import { listGoods } from "@/api/goods/goods";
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
        list: [
          /* 打开绑定 */
          {
            text: "更多",
            action: () => {
              var item = this.devicedList.find((item) => {
                if (item.checked) return item;
              });
              this.openBindView(item);
            },
          },
          /* 删除某项 */
          {
            text: "删除",
            action: () => {
              this.deleteCheckedItems();
            },
          },
        ],
      },
      /* 绑定界面 */
      banding: {
        show: false,
        /* 双击赋予数据 */
        data: null,
      },
      /* 模板相关配置 */
      template: {
        loading: true,
        list: [],
      },
      /* 商品数据列表 */
      goodsList: [],
      /* 显示商品列表 */
      showGoodsTable: false,
      /* 已经选好的商品 */
      selectedGoods: "",
    };
  },
  methods: {
    /* 选择商品,绑定商品 */
    selectGoods(row, index) {
      this.selectedGoods = row;
      this.showGoodsTable = false;
    },
    /* 上线 */
    online() {},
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
    /* 菜单的一些操作 */
    menuAction(item) {
      this.menu.show = false;
      item.action(item);
    },
    /* 选择某一个列表元素 */
    selectDevice(item) {
      item.checked = true;
    },
    /* 获取已经选中的元素 */
    getChecked() {
      return this.devicedList.filter((item) => {
        if (item.checked) {
          return item;
        }
      });
    },
    /* 查询商品列表 */
    listGoods() {
      this.showGoodsTable = true;
      listGoods().then((res) => {
        console.log(res.rows);
        this.goodsList = res.rows;
      });
    },
    /* 选择&反选 */
    toggleChecked(item) {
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
    /* 获取所有模板 */
    getTemplate() {
      listTemplate().then((res) => {
        this.template.list = res.rows;
      });
    },
    /* 鼠标右键 */
    itemContextmenu(item) {
      console.log(item);
      this.unSelectAll();
      item.checked = true;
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
      var checkedList = this.getChecked();
      this.$confirm(`将永久删除选中的${checkedList.length}项内容?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          let count = 0;
          checkedList.forEach((item) => {
            delPriceTag(item.tagId).then((res) => {
              if (res.code === 200) {
                count++;
              }
            });
            if (checkedList.length === count) {
              this.$message({
                type: "success",
                message: `成功删除${count}`,
              });
            }
          });

          this.listPriceTag();
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "已取消删除",
          });
        });
    },
    /*  关闭绑定页面*/
    closeBindingView() {
      this.banding.show = false;
      this.template.list = [];
    },
    /*  */
    openBindView(item) {
      this.getTemplate();
      this.banding.show = true;
      this.banding.data = item;
    },
  },
  computed: {
    /*  */
    keymap() {
      return {
        delete: () => {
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
.banch-actions {
  $w: 600px;
  bottom: 0;
  width: $w;
  left: calc(50% - 300px);
  border-top-right-radius: 10px;
  border-top-left-radius: 10px;
  background-color: white;
  box-shadow: 0 0 10px rgba(128, 128, 128, 0.411);
}
/* 绑定界面 */
.banding {
  position: fixed;
  width: 100vw;
  height: 100vh;
  padding: 20px;
  background-color: #5f5f5f9c;
  top: 0;
  left: 0;
  z-index: 10000;
  .banding-view {
    column-gap: 16px;
    margin-top: 16px;
    .preview {
      border: 1px solid #eee;
    }
    .template-name {
      position: absolute;
      bottom: 0;
      left: 0;
      width: 100%;
      line-height: 25px;
      background: linear-gradient(top, #f5f5f5, #8080803b);
    }
  }
  .template-list {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    column-gap: 20px;
    margin-top: 16px;
    min-height: 580px;
  }
  .template-item {
    min-height: 100px;
    background-color: #f5f5f5;
    border-radius: 5px;
  }
  .nav {
    background-color: white;
  }
  .banding-tag {
    background-color: #188fffb7;
    border: 1px solid $primary;
    color: white;
    border-radius: 2px;
  }
  .bg-white {
    background-color: white;
  }
  /* 内部结构 */
  .inner {
    background-color: #f5f5f5;
    position: absolute;
    width: 80vw;
    height: 80vh;
    left: 10vw;
    top: 10vh;
    border-radius: 5px;
    overflow: hidden;
    min-width: 1200px;
  }
  .banding-action {
    flex-basis: 40px;
    margin-top: 16px;
    background-color: white;
    display: flex;
    align-items: center;
  }
}
/* 菜单 */
.menu {
  box-shadow: 0 0 5px #38383854;
  background-color: black;
  border-radius: 2px;
  user-select: none;
  color: white;
  line-height: 25px;
  li {
    min-width: 150px;
    border-radius: 2px;
    &:last-child {
      margin-bottom: 0 !important;
    }
    &:hover {
      background-color: $primary;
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
    $gap: 20px;
    column-gap: $gap;
    row-gap: $gap / 2;
    display: grid;
    grid-template-columns: repeat(auto-fill, 230px);
    place-items: center;
    justify-content: space-between;
  }
  li {
    width: 230px;
    border: 1px solid #eee;
    border-radius: 2px;
    position: relative;
    min-height: 180px;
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

.goods-name {
  width: 64px;
  text-align: center;
}
::v-deep table {
  table-layout: fixed !important;
  .cell {
    white-space: nowrap;
  }
}
</style>