<template>
  <div class="app-container home">
    <el-row :gutter="20">
      <el-col :span="8">
        <div id="pull-list" style="width: 100%; height: 400px"></div>
      </el-col>
      <el-col :span="8">
        <div id="price-tag-status" style="width: 100%; height: 400px"></div>
      </el-col>
      <el-col :span="8">
        <div id="station-status" style="width: 100%; height: 400px"></div>
      </el-col>
    </el-row>
    <el-divider></el-divider>
    <el-row :gutter="20">
      <el-col :span="24">
        <div id="price-tag-change" style="width: 100%; height: 300px"></div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import {
  getPriceTagChange,
  getPullList,
  getPriceTagStatus,
  getStationStatus,
} from "@/api/index";

import * as echarts from "echarts";
import { get } from "axios";
export default {
  name: "index",
  data() {
    return {
      t: undefined,
    };
  },
  mounted() {
    this.initPriceTagChange();
    this.initPullList();
    this.initPriceTagStatus();
    this.initStationStatus();
    this.t = this.$t("homePage");
  },
  watch: {
    $i18n: {
      handler() {
        console.log("change");
      },
    },
  },
  methods: {
    initPriceTagChange() {
      let chartDom = document.getElementById("price-tag-change");
      let myChart = echarts.init(chartDom);
      getPriceTagChange().then((res) => {
        let times = res.data.times;
        let datas = res.data.datas;
        let option = this.getPriceTagChangeOption(times, datas);
        myChart.setOption(option);
      });
    },
    initPullList() {
      let chartDom = document.getElementById("pull-list");
      let myChart = echarts.init(chartDom);
      getPullList().then((res) => {
        let data = res.data;
        let datas = [
          { value: data.v1, name: this.t["待更新"] },
          { value: data.v2, name: this.t["已更新"] },
          { value: data.v3, name: this.t["已过期"] },
        ];
        //     <span>{{ $t("home.sendQueue") }}</span>
        let option = this.getPullListOption(this.t["下发队列"], datas, [
          "#ff0000",
          "#28AEB0",
          "#9F8EC2",
        ]);
        myChart.setOption(option);
        this.listenClick(myChart);
      });
    },
    initPriceTagStatus() {
      let chartDom = document.getElementById("price-tag-status");
      let myChart = echarts.init(chartDom);
      getPriceTagStatus().then((res) => {
        let data = res.data;
        let datas = [
          { value: data.v1, name: this.t["在线"] },
          { value: data.v2, name: this.t["离线"] },
        ];
        let option = this.getPullListOption(this.t["价签状态"], datas, [
          "#28AEB0",
          "#ff0000",
        ]);
        myChart.setOption(option);
        this.listenClick(myChart);
      });
    },
    initStationStatus() {
      let chartDom = document.getElementById("station-status");
      let myChart = echarts.init(chartDom);
      getStationStatus().then((res) => {
        let data = res.data;
        let datas = [
          { value: data.v1, name: this.t["在线"] },
          { value: data.v2, name: this.t["离线"] },
        ];
        let option = this.getPullListOption(this.t["基站状态"], datas, [
          "#28AEB0",
          "#ff0000",
        ]);
        myChart.setOption(option);
        this.listenClick(myChart);
      });
    },
    listenClick(chart) {
      chart.on("click", (event) => {
        let pie = event.seriesName;
        let index = event.dataIndex;
        if (pie == "下发队列") {
          const datas = [1, 3, 4];
          this.$router.push({
            path: "/sendqueue",
            query: { status: datas[index] },
          });
        } else if (pie == "价签状态") {
          this.$router.push({
            path: "/price-template/priceTag",
            query: { status: index },
          });
        } else if (pie == "基站状态") {
          this.$router.push({ path: "/station", query: { status: index } });
        }
      });
    },
    getPriceTagChangeOption(times, datas) {
      return {
        title: {
          text: this.t["价签跳频"],
        },
        tooltip: {
          trigger: "axis",
        },
        legend: {
          data: [this.t["价签跳频"]],
        },
        color: ["#00d9ff"],
        grid: {
          left: "3%",
          right: "4%",
          bottom: "3%",
          containLabel: true,
        },
        toolbox: {
          feature: {
            saveAsImage: {},
          },
        },
        xAxis: {
          type: "category",
          boundaryGap: false,
          data: times,
        },
        yAxis: {
          type: "value",
        },
        series: [
          {
            name: "价签跳频",
            type: "line",
            stack: "总量",
            data: datas,
          },
        ],
      };
    },
    getPullListOption(title, datas, colors) {
      return {
        title: {
          text: title,
          subtext: "",
          left: "center",
        },
        tooltip: {
          trigger: "item",
        },
        legend: {
          orient: "vertical",
          left: "left",
        },
        color: colors,
        series: [
          {
            name: title,
            type: "pie",
            radius: "50%",
            data: datas,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: "rgba(0, 0, 0, 0.5)",
              },
            },
          },
        ],
      };
    },
  },
};
</script>

<style scoped lang="scss">
.home {
  padding: 10px;
}
</style>
