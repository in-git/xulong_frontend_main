<template>
	<view class="x-home">
		<x-nav title="旭龙物联"></x-nav>
		<view class="user-info">
			<view class="text-center">
				<view class="avatar">
					<img src="../../static/header.svg" alt="">
				</view>
			</view>
			<view class="info-list text-center">
				<view v-for="n in 3">
					<view class="text-gray">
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
			<view class="card" v-for="(item,index) in 6">
				<img src="../../static/goods.svg" alt="">
				<view>
					商品管理
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import xNav from '../../components/x-nav/x-nav.vue'
	import {
		getInfo
	} from '../../http/test'

	export default {
		data() {
			return {

			}
		},
		methods: {
			look() {
				getInfo().then(res => {
					console.log(res);
				})
			}
		},
		components: {
			xNav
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
		margin-top: 100rpx;
		padding: 60rpx 20rpx;
		border-radius: 10rpx;
		display: flex;
		justify-content: space-around;
		flex-direction: column;
	}

	.x-home {
		background-color: #f5f5f5;
		height: 100vh;
		font-size: 24rpx;
		padding: 0 48rpx;
	}

	.text-center {
		text-align: center;
	}

	.info-list {
		margin-top: 60rpx;
		display: flex;
		justify-content: space-between;
	}

	.text-gray {
		color: #999;
	}

	.divider-line {
		margin: 100rpx 0;
	}
</style>
