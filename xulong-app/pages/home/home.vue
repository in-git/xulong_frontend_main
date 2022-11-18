<template>
	<x-container title="旭龙物联" :showLeftIcon="false">
		<view class="user-info">
			<view class="text-center">
				<view class="avatar">
					<img src="../../static/header.svg" alt="" />
				</view>
			</view>
			<view class="info-list text-center">
				<view class="item">
					<view class="text-gray desc"> 昵称 </view>
					<view v-text="userInfo.nickName" class="text-bold"> </view>
				</view>

				<view class="item">
					<view class="text-gray desc"> 角色 </view>
					<view v-text="userInfo.position" class="text-bold"> </view>
				</view>

				<view class="item">
					<view class="text-gray desc"> 手机号码 </view>
					<view v-text="userInfo.phonenumber" v-if="userInfo.phonenumber" class="text-bold"></view>
					<view v-else>空</view>
				</view>
			</view>
		</view>

		<view class="divider-line text-gray"> 核心功能 </view>

		<view class="card-list">
			<view class="card" v-for="(item, index) in navList" @click="goto(item.router)" :key="index">
				<view v-text="item.text"></view>
			</view>
		</view>
	</x-container>
</template>

<script>
	import {
		getInfo,
	} from "../../http/api";
	import {
		loadImage
	} from "../../utils/utils";
	export default {
		data() {
			return {
				// 导航列表
				navList: [{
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
						text: "现场盘库",
						router: "",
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
				if (res.data)
					this.userInfo = res.data.user;
			});
		},
	};
</script>

<style lang="scss" scoped>
	.card-list {
		display: flex;
		flex-wrap: wrap;
		column-gap: 20rpx;
		row-gap: 20rpx;

		.card {
			text-align: center;
			width: 25%;
			background-color: white;
			padding: 20rpx;
			border-radius: 10rpx;
		}
	}

	.user-info {
		background-color: white;
		height: 20vh;
		padding: 30rpx 20rpx;
		border-radius: 10rpx;
		display: flex;
		justify-content: space-around;
		flex-direction: column;
		margin-top: 40rpx;
	}

	.text-center {
		text-align: center;
	}

	.info-list {
		display: flex;
		justify-content: space-between;

		.item {
			flex: 1;
		}

		.desc {
			margin-bottom: 25rpx;
		}
	}

	.text-gray {
		color: #999;
	}

	.divider-line {
		margin-top: 50rpx;
		margin-bottom: 20rpx;
	}

	.text-bold {
		font-weight: bold;
	}
</style>
