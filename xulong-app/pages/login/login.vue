<template>
  <view class="container">
    <view class="title"> 旭龙物联 </view>
    <view class="desc">
      <view> 欢迎来到旭龙物联价签 </view>
      <view> 管理系统 </view>
    </view>
    <view class="input input-account">
      <input type="text" placeholder="请输入账号" v-model="username" />
      <input type="password" placeholder="请输入密码" v-model="password" />
    </view>
    <view class="login" @click="login"> 登陆 </view>
    <view class="setting"> 设置门店登陆地址 </view>
    <view @click="goHome">进入主页</view>
  </view>
</template>

<script>
import { login } from "../../http/api.js";
export default {
  data() {
    return {
      username: "gz001",
    //   password: "yQUukZiRveNrIvj",
      password: "yQUukZiRveNrIvjP",
    };
  },
  mounted() {},
  methods: {
    login() {
      const token = uni.getStorageSync("token");
      if (token) {
        uni.navigateTo({
          url: "/pages/home/home",
        });
        return;
      }
      login({
        username: this.username,
        password: this.password,
      })
        .then((res) => {
          if (res.code == "500") {
            uni.showToast({
              title: "用户名或者密码错误",
            });
            return;
          }
		  console.log(res.data);
          if (!res.data) {
            return;
          }

          uni.setStorageSync("token", res.data.token);
		  this.goHome()
        })
        .catch((err) => {
          console.log(err.data);
          uni.showToast({
            title: "错误",
          });
        });
    },
    goHome() {
      uni.navigateTo({
        url: "/pages/home/home",
        fail() {
          uni.showToast({
            title: "错误",
          });
        },
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.container {
  padding: 140rpx 40rpx;
  background-color: #f5f5f5;
  height: 100vh;
  overflow: hidden;
  box-sizing: border-box;
  font-size: 16rpx;
}

.title {
  font-weight: bold;
  text-align: center;
  color: #333;
  font-size: 32rpx;
}

.desc {
  margin-top: 60rpx;
  color: #666;
  text-align: center;
  font-size: 16rpx;
}

.input {
  input {
    background-color: white;
    font-size: 24rpx;
    line-height: 72rpx;
    height: 72rpx;
    margin-top: 40rpx;
    padding: 6rpx 24px;
  }
}

.login {
  margin-top: 50rpx;
  text-align: center;
  background-color: #00a3e4;
  color: white;
  border-radius: 5rpx;
  padding: 24rpx;
  cursor: pointer;
  font-size: 24rpx;
}

.setting {
  text-align: center;
  color: #666;
  margin-top: 40rpx;
}
</style>
