<template>
  <div class="home-page p-6 flex flex-col gr-4" v-cloak>
    <div class="page-top flex gc-4">
      <div class="card p-2">
        <div class="card-title">
          <div class="card-line" />
          <div>{{t['标签状态']}}</div>
        </div>
        <div class="card-body text-white flex gc-4">
          <div class="flex-1 bg-purple p-4 card-content flex flex-col h-100">
            <div>{{t['标签在线状态']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="tagStatus.online"> </span>
                <span>个</span>
              </div>
            </div>
          </div>
          <div class="flex-1 bg-blue p-4 card-content flex flex-col h-100">
            <div>{{t['标签离线状态']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="tagStatus.offline"></span>
                <span>个</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="card p-2">
        <div class="card-title">
          <div class="card-line" />
          <div>{{t['基站状态']}}</div>
        </div>
        <div class="card-body text-white flex gc-4">
          <div class="flex-1 bg-orange p-4 card-content flex flex-col h-100">
            <div>{{t['基站在线状态']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="stationStatus.online"></span>
                <span>个</span>
              </div>
            </div>
          </div>
          <div
            class="flex-1 bg-light-blue p-4 card-content flex flex-col h-100"
          >
            <div>{{t['基站离线状态']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span
                  class="text-48 mr-4"
                  v-text="stationStatus.offline"
                ></span>
                <span>个</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="card p-2">
        <div class="card-title">
          <div class="card-line" />
          <div>{{t['下发队列']}}</div>
        </div>
        <div class="card-body text-white flex gc-4 text-center">
          <div
            class="flex-1 bg-red p-4 card-content text-nowrap flex flex-col h-100"
          >
            <div>{{t['更新中']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="queueStatus.updating"></span>
                <span>个</span>
              </div>
            </div>
          </div>
          <div class="flex-1 bg-green p-4 card-content flex flex-col h-100">
            <div>{{t['已完成']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="queueStatus.updated"></span>
                <span>个</span>
              </div>
            </div>
          </div>
          <div class="flex-1 bg-gray p-4 card-content flex flex-col h-100">
            <div>{{t['已过期']}}</div>
            <div class="flex-1 flex justify-center align-center">
              <div>
                <span class="text-48 mr-4" v-text="queueStatus.timeout"></span>
                <span>个</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="page-bottom flex-1 gc-4 flex">
      <div class="bottom-left w-100 p-2 flex flex-col">
        <div class="flex align-center text-18 py-4">
          <div class="card-line" />
          {{t['设备变动频次']}}
        </div>
        <div class="variation flex-1">
          <ul class="align-center h-100" v-show="loading">
            <li v-for="(item, key) in frequency" class="text-center" :key="key">
              <div class="data text-48 flex flex-s" v-text="item"></div>
              <div class="text-12" v-text="key"></div>
            </li>
          </ul>
        </div>
        <!-- <div class="flex justify-center gc-6 flex">
          <div v-for="item in 4" class="paging">{{ item }}</div>
        </div> -->
      </div>
      <div class="bottom-right p-2 flex flex-col">
        <div class="flex justify-between align-center">
          <div class="flex align-center text-18 py-4">
            <div class="card-line" />
            {{t['低电量提醒']}}
          </div>
        </div>
        <ul v-if="lowBatteryList.length > 0" class="low-battery flex-1">
          <li v-for="(item, key) in lowBatteryList" :key="key">
            <div class="flex justify-between align-center">
              <span>id</span>
              <span>
                <el-progress style="width: 100px" :percentage="50" />
              </span>
            </div>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import {
  getPriceTagChange,
  getHomePageState,
} from "@/api/index";
import { getPowerState } from "../api/priceTag/priceTag";
export default {
  data() {
    return {
      loading: false,
      frequency: [],
      lowBatteryList: [],
      t:null,
      tagStatus: {
        online: 0,
        offline: 0,
      },
      stationStatus: {
        online: 0,
        offline: 0,
      },
      queueStatus: {
        timeout: 0,
        updated: 0,
        updating: 2,
      },
    };
  },
  created(){
    this.t= this.$t("系统主页")
  },
  mounted() {
    this.getFrequency();
    // this.pullList();
    this.getHomePageState();
  },
  methods: {
    async getPowerState() {
      var result = await getPowerState();
      this.lowBatteryList = result.data;
    },
    async getFrequency() {
      /* 价签变动频率 */
      var price = await getPriceTagChange();
      var datas = price.data.datas;
      var times = price.data.times;
      datas.forEach((item, index) => {
        this.frequency.push({
          time: times[index],
          data: item,
        });
      });
    },
    async getHomePageState() {
      var info = await getHomePageState();
      console.log(info);
      var { hz, tag, station, queue } = info.data;
      this.frequency = hz;
      this.tagStatus = tag;
      this.stationStatus = station;
      this.queueStatus = queue;

      console.log(this.frequency);
      this.loading = true;
    },
  },
};
</script>

<style lang="scss" scoped>
.low-battery {
  padding: 0 24px;
  li {
    background-color: #f0fbfb;
    padding: 0 24px;
    line-height: 36px;
  }
}
.bottom-left {
  background-color: white;
  width: 67%;
  border-radius: 12px;

  .variation {
    overflow-x: auto;
    ul {
      column-gap: 42px;
      display: grid;
      flex-wrap: wrap;
      grid-template-columns: repeat(6, 126px);
      grid-template-rows: repeat(2, 1fr);
      justify-content: center;
      align-content: center;
    }
    li {
      color: #6f6f6f;
      .data {
        width: 126px;
        height: 126px;
        background-color: #eeeeee;
        border-radius: 12px;
      }
    }
  }
  .paging {
    width: 24px;
    height: 24px;
    border: 1px solid #6f6f6f;
    text-align: center;
    user-select: none;
    cursor: pointer;
  }
}
.home-page {
  height: calc(100vh - 82px);
  background-color: #dbf0ef;

  .bottom-right {
    background-color: white;
    width: 33%;
    border-radius: 12px;
  }
  .card {
    width: 600px;
    background-color: white;
    border-radius: 12px;
    height: 320px;

    .card-title {
      font-size: 18px;
      padding: 16px 0;
      display: flex;
      align-items: center;
      column-gap: 8px;
    }
    .card-body {
      width: 100%;
      column-gap: 16px;
      height: calc(100% - 72px);

      overflow: hidden;
    }
    .card-content {
      border-radius: 16px;
    }
  }

  .bg-purple {
    background: linear-gradient(137.26deg, #f382f3 3.65%, #cc83ed 100%);
  }
  .bg-blue {
    background: linear-gradient(137.26deg, #85a7ff 3.65%, #908eff 100%);
  }
  .bg-orange {
    background: linear-gradient(137.26deg, #fa8b55 3.65%, #f99a80 100%);
  }
  .bg-light-blue {
    background: linear-gradient(137.26deg, #72b5ff 3.65%, #95c9ff 100%);
  }
  .bg-red {
    background: linear-gradient(135deg, #ff0000 0%, #660000 100%);
  }
  .bg-green {
    background: linear-gradient(135deg, #00fc33 0%, #026221 100%);
  }
  .bg-gray {
    background: linear-gradient(135deg, #cccccc 0%, #b0a8b3 100%);
  }
  .card-line {
    width: 6px;
    background-color: #ff0000;
    height: 20px;
    display: inline-block;
    margin-right: 8px;
  }
}
</style>
