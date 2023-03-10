<template>
  <div class="flex home-page flex-1 flex gc-2">
    <div class="home-left pl-2">
      <div class="p-2 card-container">
        <div class="card p-2">
          <div><i class="el-icon-menu"></i> 更新列表</div>
          <ul class="mt-4" v-for="item in 3" :key="item">
            <li class="flex justify-between p-4">
              <div class="flex align-center">
                <div class="dot dot-green mr-4"></div>
                <div>待更新</div>
              </div>
              <div>12312</div>
            </li>
          </ul>
        </div>
      </div>

      <div class="p-2 card-container">
        <div class="card p-2">
          <div><i class="el-icon-menu"></i> 价签状态</div>
          <ul class="mt-4" v-for="item in 2" :key="item">
            <li class="flex justify-between p-4">
              <div class="flex align-center">
                <div class="dot dot-green mr-4"></div>
                <div>待更新</div>
              </div>
              <div>12312</div>
            </li>
          </ul>
        </div>
      </div>

      <div class="p-2 card-container">
        <div class="card p-2">
          <div><i class="el-icon-menu"></i> 基站状态</div>
          <ul class="mt-4" v-for="item in 2" :key="item">
            <li class="flex justify-between p-4">
              <div class="flex align-center">
                <div class="dot dot-green mr-4"></div>
                <div>待更新</div>
              </div>
              <div>12312</div>
            </li>
          </ul>
        </div>
      </div>
    </div>
    <div class="home-right flex pr-2 flex-1 p-2 gc-2">
      <div class="flex-1 dispatch-list p-2">
        <div class="mb-4">
          <i class="el-icon-menu"></i>
          <span class="ml-2">下发列表</span>
        </div>
        <div>
          <el-table :data="tableData" style="width: 100%">
            <el-table-column prop="date" label="日期" width="180">
            </el-table-column>
            <el-table-column prop="name" label="姓名" width="180">
            </el-table-column>
            <el-table-column prop="address" label="地址"> </el-table-column>
          </el-table>
        </div>
      </div>
      <div class="flex-2 p-2 goods-list bg-white">
        <div class="flex gc-4">
          <div class="nav-info-card p-4 flex flex-col bg-light-blue">
            <div>
              <div class="text-white">设备变动频次</div>
              <div class="text-12 mt-4 text-ddd">描述设备变动频次的文字</div>
            </div>
            <div class="flex-1 flex flex-s text-white text-48">154</div>

            <div class="text-eee text-12">
              <hr />
              Lorem ipsum dolor sit, amet consectetur adipisicing elit. Nostrum
              provident dolorem commodi cor
            </div>
          </div>

          <div class="nav-info-card p-4 flex flex-col bg-light-gray">
            <div>
              <div class="text-white">在线绘图</div>
              <div class="text-12 mt-4 text-ddd">
                一些描述绘制模板模块的文字
              </div>
            </div>
            <div class="flex-1 flex flex-s">
              <div class="home-button">
                <span>立即前往</span> <i class="el-icon-arrow-right"></i>
              </div>
            </div>

            <div class="text-eee text-12">
              <hr />
              Lorem ipsum dolor sit, amet consectetur adipisicing elit. Nostrum
              provident dolorem commodi cor
            </div>
          </div>
        </div>
        <div>
          <div class="mb-4 mt-4">
            <i class="el-icon-menu"></i>
            <span class="ml-2">商品列表</span>
          </div>
          <el-table :data="tableData" style="width: 100%">
            <el-table-column prop="date" label="日期" width="180">
            </el-table-column>
            <el-table-column prop="name" label="姓名" width="180">
            </el-table-column>
            <el-table-column prop="address" label="地址"> </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tableData: [
        {
          date: "2016-05-02",
          name: "王小虎",
          address: "上海市普陀区金沙江路 1518 弄",
        },
        {
          date: "2016-05-04",
          name: "王小虎",
          address: "上海市普陀区金沙江路 1517 弄",
        },
        {
          date: "2016-05-01",
          name: "王小虎",
          address: "上海市普陀区金沙江路 1519 弄",
        },
        {
          date: "2016-05-03",
          name: "王小虎",
          address: "上海市普陀区金沙江路 1516 弄",
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
.home-page {
  height: 100%;
  .dispatch-list {
    background-color: #fff;
    width: 400px;
  }
  .home-left {
    width: 350px;
    background-color: #f8f8f8;
    height: calc(100vh - 90px);
  }
  .home-right {
    background-color: #f8f8f8;
  }
  .dot {
    $wh: 15px;
    width: $wh;
    height: $wh;
    border-radius: 50%;
  }
  .dot-green {
    background-color: green;
  }
  .dot-red {
    background-color: red;
  }
  .dot-yellow {
    background-color: yellow;
  }
  .card-container {
    .card {
      background-color: white;
    }
    li {
      border: 1px solid #eee;
      border-radius: 4px;
    }
  }
}
.bg-white {
  background-color: white;
}
.bg-light-blue {
  background-color: #5da0df;
}
.bg-light-gray {
  background-color: #86919c;
}
.nav-info-card {
  height: 300px;
  border-radius: 4px;
}
.home-button {
  background-color: white;
  width: 140px;
  text-align: center;
  border-radius: 4px;
  padding: 8px 0;
  cursor: pointer;
  user-select: none;
}
.text-white {
  color: white;
}
</style>
