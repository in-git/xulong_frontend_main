<template>
  <div class="x-area fixed">
    <div class="header bg-white py-4 px-6">
      <div class="flex justify-between align-center">
        <div>
          <span class="title text-16">区域管理</span>
          <div class="line"></div>
        </div>
        <el-button
          icon="el-icon-close"
          size="mini"
          @click="close"
          circle
        ></el-button>
      </div>
    </div>
    <div class="px-2 mt-4">
      <el-card shadow="never">
        <div slot="header">已选择的价签</div>
        <div class="tag-list p-4 bg-white">
          <ul v-if="tagList.length > 0">
            <li class="flex gc-2 flex-wrap gr-2">
              <el-button v-for="(item, k) in tagList" :key="k" size="mini">
                <span v-text="item.tagCode" class="mr-1"></span>
                <el-tag v-text="item.resolutionDesc" size="mini"></el-tag>
              </el-button>
            </li>
          </ul>
          <div v-else class="text-center">
            <img src="@/assets/images/empty-cat.svg" width="100" alt="empty" />
            <div class="text-orange mt-4">未选择价签</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-card class="mt-4 mx-2" shadow="never">
      <div slot="header" class="clearfix">
        <span>选择基站</span>
      </div>
      <el-table
        highlight-current-row
        :data="tableData"
        style="width: 100%"
        @current-change="selectStation"
        :header-cell-style="{ 'text-align': 'center' }"
        :cell-style="{ 'text-align': 'center' }"
      >
        <el-table-column prop="stationName" label="基站名"> </el-table-column>
        <el-table-column prop="stationIp" label="基站IP"> </el-table-column>
      </el-table>
      <div class="text-12 mt-4 text-orange">
        <i class="el-icon-info"></i>
        <span>点击表单即可选择</span>
      </div>
    </el-card>
    <div class="mx-2">
      <el-button type="primary" class="w-100 mt-4">绑定</el-button>
    </div>
  </div>
</template>

<script>
import { listStation } from "@/api/station/station";
export default {
  props: {
    tagList: {
      type: Array,
    },
  },
  methods: {
    /* 关闭当前窗口，调用父组件执行方式 */
    close() {
      this.$parent.closeAreaPage();
    },
    /* 选择基站 */
    selectStation(item) {
      console.log(item);
    },
    list() {
      listStation().then((res) => {
        this.tableData = res.rows;
      });
    },
  },
  data() {
    return {
      tableData: [
        {
          date: "2016-05-02",
          name: "王小虎",
          address: "上海市普陀区金沙江路 1518 弄",
        },
      ],
    };
  },
  mounted() {
    this.list();
    console.log(this.tagList);
  },
};
</script>

<style lang="scss" scoped>
.x-area {
  right: 0;
  width: 500px;
  min-height: 100vh;
  background-color: #f8f8f8;
  top: 0;
  position: fixed;
  z-index: 1000;
  box-shadow: -5px 0 5px #80808046;
  .line {
    width: 65px;
    background-color: #1890ff;
    margin-top: 10px;
    height: 4px;
  }
  .title {
    color: #1890ff;
  }
  .header {
    background-color: white;
    box-shadow: 0 0 5px #8080807e;
  }
}
.tag-list {
  min-height: 100px;
  max-height: 300px;
  overflow-y: auto;
  overscroll-behavior: none;
  ::v-deep .el-button {
    margin-left: 0;
    padding: 2px 4px;
  }
}
.w-100 {
  width: 100%;
}
.bg-white {
  background-color: #fff;
}
.el-table {
  table-layout: fixed;
}
</style>