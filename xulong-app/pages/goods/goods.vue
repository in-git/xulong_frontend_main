<template>
	<x-container title="商品管理">
		<x-input placeholder="输入商品ID或名称" class="my-10"></x-input>
		<!-- 商品列表 -->
		<view class="x-title">
			商品列表
		</view>
		<view class="goods-list">
			<view class="card" v-for="item in list">
				<image src="../../static/shose.svg" mode="aspectFill"></image>
				<view class="info">
					<view>
						<view class="info-header">
							<view v-text="item.goodsName" class="text-bold" v-if="item.goodsName"></view>
							<view v-else class="text-bold">没有商品名</view>
							<view class="action">
								<view class="light x-btn" @click="goto('goods-light',item)"> 闪灯 </view>
								<view class="x-btn change-price" @click="goto('goods-price',item)"> 改价 </view>
							</view>
						</view>
						<view class="text-gray"> 绑定价签5个 </view>
					</view>

					<!-- 价格 -->
					<view class="price">
						<view>
							<view v-text="item.memberPrice" v-if="item.memberPrice" class=" text-bold"></view>
							<view v-else>空</view>
							<view class="text-gray text-small">会员价</view>
						</view>
						<view>
							<view v-text="item.salePrice" v-if="item.salePrice" class=" text-bold"></view>
							<view v-else>空</view>
							<view class="text-gray text-small">零售价</view>
						</view>
					</view>

				</view>
			</view>
		</view>
	</x-container>
</template>

<script>
	import {
		goodsList
	} from '../../http/api'
	export default {
		data() {
			return {
				list: []
			}
		},
		mounted() {
			this.getGoodsList()
		},
		methods: {
			goto(path, goodsInfo) {
				uni.navigateTo({
					// url: "/pages/" + path + "/" + path
					url: "/pages/goods-price/goods-price?data=" + encodeURIComponent(JSON.stringify(goodsInfo))
				})
			},
			getGoodsList() {
				goodsList({pageSize:10}).then(res => {
					this.list = res.rows
				})
			}
		}
	}
</script>

<style lang="scss">
	.goods-list {
		background-color: #f5f5f5;
	}

	.card {
		display: flex;
		margin-bottom: 30rpx;
		background-color: white;
		align-items: center;

		image {
			flex: 1;
			height: 140rpx;
			margin-right: 20rpx;
			border-radius: 10rpx;
		}

		.info {
			padding: 10rpx;
			flex: 2;
			font-size: 24rpx;
			display: flex;
			justify-content: space-between;
			flex-direction: column;
		}

		.price {
			display: flex;
			justify-content: space-between;
			text-align: center;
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


	}

	.x-title {
		font-size: 24rpx;
		color: gray;
		margin-bottom: 20rpx;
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

	.x-btn {
		color: white;
		padding: 5rpx 10rpx;
		border-radius: 5rpx;
	}

	.light {
		background-color: #fee440;

	}

	.change-price {
		background-color: #00A3E4;
		margin-left: 20rpx;
	}

	.text-small {
		font-size: 16rpx;
	}

	.text-bold {
		font-weight: bold;
	}
</style>
