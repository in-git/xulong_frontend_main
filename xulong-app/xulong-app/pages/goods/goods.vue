<template>
	<view class="x-goods">
		<x-nav title="商品管理"></x-nav>

		<x-input placeholder="输入商品ID或名称" class="my-10"></x-input>

		<!-- 商品列表 -->

		<view class="x-title">
			商品列表
		</view>
		<view class="goods-list">
			<view class="card" v-for="n in 10">
				<image src="../../static/shose.svg" mode="aspectFill"></image>
				<view class="info">
					<view class="info-header">
						<view>
							商品信息
						</view>
						<view class="action">
							<view>
								闪灯
							</view>
							<view>
								改价
							</view>
						</view>
					</view>
					<view class="text-gray">
						绑定价签5个
					</view>

					<!-- 价格 -->
					<view class="price">
						<view v-for="n in 3">
							<view>
								$12.5
							</view>
							<view>
								促销价
							</view>
						</view>
					</view>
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

<style lang="scss">
	.goods-list {}

	.card {
		display: flex;
		margin-bottom: 30rpx;
		image {
			flex: 1;
			height: 170rpx;
			margin-right: 20rpx;
			border-radius: 20rpx;
		}

		.info {
			flex: 2;
			font-size: 24rpx;
			display: flex;
			justify-content: space-between;
			flex-direction: column;
		}

		.price {
			display: flex;
			justify-content: space-between;
		}

		.info-header {
			display: flex;
			justify-content: space-between;

			.action {
				display: flex;
			}
		}
	}

	.x-goods {
		padding: 0 48rpx;
		height: 100vh;
		background-color: #f5f5f5;

		.x-title {
			font-size: 24rpx;
			color: gray;
			margin-bottom: 20rpx;
		}
	}

	.my-10 {
		margin: 60rpx 0;
	}

	.text-gray {
		color: gray;
	}

	.flex {
		display: flex;
	}
</style>
