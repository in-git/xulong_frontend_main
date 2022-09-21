<template>
  <div class="device text-12 p-2">
    <base-container>
      <div class="text-bold text-24">价签设备管理</div>

      <div class="flex mt-4 justify-between">
        <div>
          <el-button type="primary" size="mini">
            <i class="el-icon-plus"></i>
            <span>添加价签</span>
          </el-button>
          <el-button type="success" size="mini" disabled>
            <span>批量上线</span>
          </el-button>
          <el-button type="warning" size="mini" disabled>
            <i class="el-icon-warning-outline"></i>
            <span>批量下线</span>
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
          <el-button type="success" size="mini">搜索</el-button>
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
            @contextmenu="contextmenu(v)"
          >
            <div class="flex justify-between tag-photo">
              <div class="text-center flex-1">
                <div class="text-gray text-8 tag-size">680x380</div>
              </div>
              <div class="flex justify-right">
                <el-checkbox v-model="v.checked"></el-checkbox>
              </div>
            </div>
            <!--  -->
            <div class="mt-2 flex justify-between align-center">
              <div>
                <span class="text-gray text-desc">ID</span>
              </div>
              <div class="flex-1">
                <el-tag size="mini" type="info" class="text-center tag-id">
                  <x-text :text="v.tagId" :w="85"></x-text>
                </el-tag>
              </div>
            </div>
            <!-- 状态 -->
            <div class="mt-2 flex justify-between align-center">
              <div>
                <span class="text-gray text-desc">商品</span>
              </div>
              <div
                class="flex-1 text-center text-bold"
                v-text="v.goodsName"
              ></div>
            </div>
            <!-- 模板 -->
            <div class="mt-2 flex justify-between align-center">
              <div>
                <span class="text-gray text-desc">模板</span>
              </div>
              <div class="flex-1 text-center mini-button">
                <el-button type="text" size="small" class="">
                  <span class="text-gray flex">
                    <span>天地壹号</span>
                    <i class="el-icon-d-arrow-right"></i>
                  </span>
                </el-button>
              </div>
            </div>
            <!-- 电量 -->
            <div class="mt-2">
              <div class="flex align-center justify-between">
                <span class="text-desc text-gray">电量</span>
                <div class="progress flex-1">
                  <div class="percent"></div>
                </div>
              </div>
            </div>

            <!-- 操作 -->
            <div class="action flex justify-between mt-4 px-2">
              <div class="flex">
                <el-button type="text" size="mini">
                  <i class="el-icon-info text-16"></i>
                </el-button>
                <el-button type="text" size="mini">
                  <i class="el-icon-magic-stick text-warning text-16"></i>
                </el-button>
                <el-button type="text" size="mini">
                  <i class="el-icon-download text-16 text-gray"></i>
                </el-button>
                <el-button type="text" size="mini">
                  <i class="el-icon-upload2 text-16 text-gray"></i>
                </el-button>
              </div>
              <el-button type="text" size="mini">
                <i class="el-icon-more text-gray text-14"></i>
              </el-button>
            </div>
          </li>
        </ul>
        <div v-else class="w-50 m-auto">
          <empty :desc="'暂时没有商品'"></empty>
        </div>
      </div>
    </base-container>
    <!-- 下一页/上一页 -->
    <base-container>
      <div class="flex justify-center">
        <div class="mr-2">
          <el-button
            type="success"
            size="mini"
            :disabled="queryParams.pageNum === 1"
            @click="prePage"
          >
            <i class="el-icon-arrow-left"></i>
            <span>上一页</span>
          </el-button>
        </div>
        <div class="ml-2">
          <el-button
            type="success"
            size="mini"
            :disabled="queryParams.pageNum === queryParams.totalPage"
            @click="nextPage"
          >
            <span>下一页</span>
            <i class="el-icon-arrow-right"></i>
          </el-button>
        </div>
      </div>
    </base-container>
  </div>
</template>

<script>
import BaseContainer from "@/views/core/components/base-container.vue";
import { listPriceTag } from "@/api/priceTag/priceTag";
import Empty from "@/views/core/components/empty.vue";
import XText from "@/views/core/components/x-text.vue";
export default {
  mounted() {
    this.listPriceTag();
  },
  components: {
    BaseContainer,
    Empty,
    XText,
  },
  data() {
    return {
      keyword: "",
      /* 设备列表,核心 */
      devicedList: [],
      /* 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 30,
        status: undefined,
        totalPage: 0,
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
      console.log("下一页");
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
        this.devicedList = res.rows;
        this.queryParams.totalPage = Math.ceil(
          res.total / this.queryParams.pageSize
        );
      });
    },
    /* 鼠标右键 */
    contextmenu(item) {
      this.selectDevice(item);
      window.event.preventDefault();
    },
  },
};
</script>
<style lang="scss" scoped>
$green: #13ce66;
.card-list {
  user-select: none;
  ul {
    $gap: 40px;
    column-gap: $gap;
    row-gap: $gap / 2;
    display: grid;
    grid-template-columns: repeat(auto-fit, 140px);
    place-items: center;
    justify-content: center;
  }
  li {
    width: 150px;
    height: 200px;
    max-width: 150px;
    border: 1px solid #eee;
    border-radius: 5px;
  }
  li.active {
    border: 1px solid $green;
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
.action {
  background-color: #f8f8f8;
  position: absolute;
  width: 100%;
  bottom: 0;
  left: 0;
  border-radius: 5px;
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
  min-height: 50px;
  position: relative;
  .tag-size {
    position: absolute;
    bottom: 5px;
    left: 5px;
  }
}
</style>