<template>
  <div class="x-area fixed">
    <div class="header bg-white p-4">
      <div class="flex justify-between align-center">
        <div>
          <span class="title">区域管理</span>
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
    <el-divider>已选择的价签</el-divider>
    <div class="tag-list p-4 bg-white">
      <ul>
        <li>
          <el-tag closable>标签ID</el-tag>
        </li>
      </ul>
    </div>
    <el-divider>选择基站</el-divider>
    <div class="mx-4">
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
    </div>
    <div class="mx-4">
      <el-button type="primary" class="w-100 mt-4">绑定</el-button>
    </div>
  </div>
</template>

<script>
import { listStation } from "@/api/station/station";
export default {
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
        console.log(res.rows);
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
  },
};
</script>

<style lang="scss" scoped>
.x-area {
  right: 0;
  width: 400px;
  height: 100vh;
  background-color: #f8f8f8;
  top: 0;
  position: fixed;
  z-index: 1000;
  box-shadow: -5px 0 5px #80808046;
  .line {
    width: 50px;
    background-color: #1890ff;
    margin-top: 10px;
    height: 4px;
  }
  .title {
    color: #1890ff;
  }
  .header {
    background-color: white;
  }
}
.tag-list {
  min-height: 100px;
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