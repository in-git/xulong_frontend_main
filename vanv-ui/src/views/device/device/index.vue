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

    <base-container>
      <div class="card-list">
        <ul>
          <li
            class="px-4 py-2 relative"
            v-for="(v, k) in devicedList"
            :key="k"
            :class="[{ active: v.checked }]"
            @click.stop="selectDevice(v)"
          >
            <div class="flex justify-between">
              <div class="text-center">
                <img
                  src="@/assets/images/sign-light.svg"
                  alt="sign"
                  width="42"
                />
                <div class="text-gray text-8">680x380</div>
              </div>
              <el-checkbox v-model="v.checked"></el-checkbox>
            </div>
            <!--  -->
            <div class="mt-3 flex justify-between align-center">
              <div>
                <span class="text-gray text-desc">ID</span>
              </div>
              <div class="flex-1">
                <el-tag size="mini" type="info">123456789</el-tag>
              </div>
            </div>
            <!-- 状态 -->
            <div class="mt-3 flex justify-between align-center">
              <div>
                <span class="text-gray text-desc">状态</span>
              </div>
              <div class="flex-1">
                <el-tag type="success" size="mini">在线</el-tag>
              </div>
            </div>

            <!-- 电量 -->
            <div class="mt-3">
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
      </div>
    </base-container>
  </div>
</template>

<script>
import BaseContainer from "@/views/core/components/base-container.vue";
export default {
  components: {
    BaseContainer,
  },
  data() {
    return {
      keyword: "",
      devicedList: [
        {
          checked: false,
        },
      ],
    };
  },
  methods:{
    selectDevice(item){
      item.checked=!item.checked
    }
  }
};
</script>
<style lang="scss" scoped>
$green: #13ce66;
.card-list {
  user-select: none;
  li {
    width: 150px;
    height: 210px;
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
</style>