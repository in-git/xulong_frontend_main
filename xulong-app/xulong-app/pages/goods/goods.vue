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
					<view class="info-header">
						<view v-text="item.goodsName" v-if="item.goodsName"></view>
						<view v-else>空</view>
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
						
						<view>
							<view v-text="item.memberPrice"></view>
							<view class="text-gray">会员价</view>
						</view>
							<view>
							<view v-text="item.salePrice"></view>
							<view class="text-gray">零售价</view>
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
list:[]
			}
		},
		mounted(){
			this.getGoodsList()
		},
		methods: {
			getGoodsList() {
				goodsList().then(res => {
					console.log(res);
					this.list= res.rows
				})
			}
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
</style>
