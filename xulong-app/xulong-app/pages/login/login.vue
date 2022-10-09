<template>
	<view class="container">
		<view class="title">
			旭龙物联
		</view>
		<view class="desc">
			<view>
				欢迎来到旭龙物联价签
			</view>
			<view>
				管理系统
			</view>
		</view>
		<view class="input input-account">
			<input type="text" placeholder="请输入账号" v-model="username">
			<input type="password" placeholder="请输入密码" v-model="password">
		</view>
		<view class="login" @click="login">
			登陆
		</view>
		<view class="setting">
			设置门店登陆地址
		</view>
	</view>
</template>

<script>
	import {
		login
	} from "../../http/api.js"
	export default {
		data() {
			return {
				username: "dev",
				password: "hellovanv#&%2017",
			}
		},
		methods: {
			login() {
					uni.setStorageSync('token', "")
					uni.getStorage({
						key:"token"
					}).then(res=>{
						console.log(res);
						login({
							username: this.username,
							password: this.password,
						}).then(res => {
							uni.setStorageSync('token', res.data.token);
							
							uni.redirectTo({
								url: '/pages/home/home'
							});
						}).catch(err=>{
							console.log(err);
						uni.showToast({
						    title: "登陆失败",
						    //将值设置为 success 或者直接不用写icon这个参数
						    icon: 'error',
						    //显示持续时间为 2秒
						    duration: 2000
						})
					})
					})
			},
		}
	}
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
		background-color: #00A3E4;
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
