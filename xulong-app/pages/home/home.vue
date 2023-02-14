<template>
  <x-container title="旭龙物联" :showLeftIcon="false">
    <div class="user-info p-6 flex justify-center">
      <div class="text-center flex flex-col gr-4 align-center">
        <div class="avatar"></div>
        <div class="text-bold text-20">{{ userInfo.nickName }}</div>
        <div class="text-12">
          <uni-tag
            :text="item.roleName"
            v-for="item in userInfo.roles"
            size="small"
          ></uni-tag>
        </div>
        <div class="text-12 text-666">登陆IP:{{ userInfo.loginIp }}</div>
      </div>
    </div>
    <ul class=" px-1">
      <li
        v-for="item in navList"
        class="flex justify-between"
        @click="goto(item.router)"
      >
        {{ item.text }}
        <uni-icons type="right" />
      </li>
    </ul>
  </x-container>
</template>

<script>
import { getInfo } from "../../http/api";
export default {
  data() {
    return {
      // 导航列表
      navList: [
        {
          text: "商品管理",
          router: "/pages/goods/goods",
        },

        {
          text: "基站管理",
          router: "/pages/station/station",
        },
        {
          text: "快速绑定",
          router: "/pages/scan-page/scan-page",
        },
        {
          text: "下发列表",
          router: "/pages/sendqueue/sendqueue",
        },
        {
          text: "价签管理",
          router: "/pages/device-list/device-list",
        },
      ],
      userInfo: {},
    };
  },
  methods: {
    goto(url) {
      uni.navigateTo({
        url,
      });
    },
  },
  mounted() {
    getInfo().then((res) => {
      console.log(res.data.user);
      if (res.data) this.userInfo = res.data.user;
    });
  },
};
</script>

<style lang="scss" scoped>
ul {
  margin-top: 8px;
  li {
    background-color: white;
    padding:  12px 16px;
    font-size: 16px;
    margin-bottom: 8px;
	border-radius: 4px;
  }
}
.user-info {
  height: 160px;
  background-color: #f8f8f8;
  .avatar {
    width: 60px;
    height: 60px;
    display: inline-block;
    background-color: #eee;
    border-radius: 50%;
  }
  font-size: 16px;
}
</style>
