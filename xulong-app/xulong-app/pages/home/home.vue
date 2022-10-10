<template>
	<x-container title="旭龙物联">
		<view class="user-info">
			<view class="text-center">
				<view class="avatar">
					<img src="../../static/header.svg" alt="">
				</view>
			</view>
			<view class="info-list text-center">
				<view v-for="n in 3">
					<view class="text-gray desc">
						职位
					</view>
					<view>
						产品经理
					</view>
				</view>

			</view>
		</view>

		<view class="divider-line text-gray">
			核心功能
		</view>

		<view class="card-list">
			<view class="card" v-for="(item,index) in navList" @click="goto(item.router)">
				<img :src="item.src">
				<view v-text="item.text"></view>
			</view>
		</view>
	</x-container>
</template>

<script>
	import goods from "../../static/goods.svg"
	import station from "../../static/station.svg"
	import rocket from "../../static/rocket.svg"
	import house from "../../static/house.svg"
	import device1 from "../../static/device1.svg"
	export default {
		data() {
			return {
				// 导航列表
				navList: [{
						text: "商品管理",
						src: goods,
						router: "/pages/goods/goods"
					},

					{
						text: "基站管理",
						src: station,
						router: ""
					},
					{
						text: "商品管理",
						src: goods,
						router: ""
					},
					{
						text: "下发列表",
						src: rocket,
						router: ""
					},
					{
						text: "现场盘库",
						src: house,
						router: ""
					},
					{
						text: "价签管理",
						src: device1,
						router: "/pages/device-list/device-list"
					},
				]
			}
		},
		methods: {
			goto(url) {
				uni.navigateTo({
					url
				})
			}
		},
		onLoad(){
			var pages = getCurrentPages(); //获取所有页面的数组对象
			var currPage = pages[pages.length - 1]; //当前页面
			uni.reLaunch({
							url: currPage.$page.fullPath
						})
		}
	}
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
</style>
