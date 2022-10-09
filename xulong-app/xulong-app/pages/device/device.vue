<template>
	<view class="x-device">
		<x-nav title="价签管理"></x-nav>
		<view class="card">
			<image src="../../static/pic.svg" mode="aspectFill"></image>
			<view class="info">
				<view class="title">
					西红柿
				</view>
				<view class="size">
					145*456
				</view>
				<view class="desc">
					7.5寸
				</view>
			</view>

			<view class="status">
				<view>
					50%电量
				</view>
				<view>
					48度
				</view>
				<view>
					在线
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {

			}
		},
		methods: {

		}
	}
</script>

<style scoped lang="scss">
	.x-device {
		background-color: #f5f5f5;
		padding: 0 48rpx;
		min-height: 100vh;
	}

	.card {
		border-radius: 20rpx;
		overflow: hidden;
		margin-top: 50rpx;
		background-color: white;

		image {
			height: 300rpx;
		}

		.info {
			padding: 0 40rpx;
			font-size: 32rpx;
			display: flex;
			margin-top: 20rpx;
			align-items: center;

			.title {
				font-weight: bold;
			}

			.size,
			.desc {
				color: #00A3E4;
				font-size: 24rpx;
				margin-left: 20rpx;
			}
		}

		.status {
			padding: 0 40rpx;
			display: flex;
			justify-content: space-between;
			font-size: 24rpx;
			margin: 20rpx 0;
			color: gray;
		}
	}
</style>
