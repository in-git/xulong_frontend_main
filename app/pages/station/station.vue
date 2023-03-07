<template>
  <x-container title="旭龙物联">
    <div class="info-list">
      <table class="mt-2">
        <thead>
          <th>基站ID</th>
          <th>基站名称</th>
          <th>价签个数</th>
          <th>下发数据</th>
          <th>操作</th>
        </thead>
        <tbody>
          <tr v-for="item in data">
            <td>{{ item.stationNum }}</td>
            <td>{{ item.stationName }}</td>
            <td>{{ item.rangeTag }}</td>
            <td>{{ item.sendTimes }}</td>
            <td class="relative">
              <uni-icons
                type="more"
                @click="item.action = !item.action"
              ></uni-icons>
              <ul class="dropdown px-4" v-if="item.action">
                <li class="mb-2" @click="deleteData(item)">清除数据</li>
                <li @click="clearData(item)">删除</li>
              </ul>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </x-container>
</template>

<script>
import { listStation, cleanSendQueue, delStation } from "../../http/api";
export default {
  data() {
    return {
      query: {
        pageNum: 1,
        pageSize: 40,
        status: undefined,
        /* 总页数,本地计算所得 */
        totalPage: 0,
        /* 总条数 */
        total: -0,
      },
      list: [],
    };
  },
  methods: {
    listStation() {
      listStation(this.query).then((res) => {
        this.list = res.rows;
      });
    },
    deleteData(item) {
      item.action = false;
      console.log();
      delStation(item.stationId).then((res) => {
        uni.showToast({
          title: "成功删除",
        });
      });
    },
    clearData(item) {
      item.action = false;
      cleanSendQueue(item.stationId).then((res) => {
        uni.showToast({
          title: "成功清空数据",
        });
      });
    },
  },
  mounted() {
    this.listStation();
  },
  computed: {
    data() {
      return this.list.map((item) => {
        item.action = false;
        return item;
      });
    },
  },
};
</script>

<style lang="scss" scoped>
table {
  table-layout: fixed;
  width: 100%;
  border-collapse: collapse;
  .dropdown {
    position: absolute;
    background-color: white;
    right: 0;
    top: 100%;
    width: 140px;
    text-align: left;
    padding: 4px;
    border: 1px solid #c9c9c9a9;
  }
  thead {
    background-color: rgb(235, 235, 235);
    border-bottom: 1px solid #d3d3d3;
  }
  th,
  td {
    text-align: center;
    padding: 8px 0;
    line-height: 24px;
    border-bottom: 1px solid #eee;
  }
  td {
    color: #999;
  }
}
.info-list {
  height: calc(100vh - 50px);
  overflow-y: scroll;
}
</style>
