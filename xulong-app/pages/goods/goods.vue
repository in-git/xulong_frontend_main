<template>
	<x-container title="商品管理">
		<x-input placeholder="输入商品ID或名称" class="my-10"></x-input>
		<!-- 商品列表 -->
		<view class="x-title">
			商品列表
		</view>
		<view class="goods-list">


			<uni-section :title="item.goodsName" type="line" v-for="item in list" :key="item">
				<uni-card :isFull="true" sub-title="绑定价签5个" padding="10rpx">
					<uni-row :gutter="45">
						<uni-col :span="8">
							<view v-if="!item.goodsPhoto" class="no-goods-photo flex flex-s">
								没有图片
							</view>
							<view v-else>
								图片
							</view>
						</uni-col>
						<uni-col :span="16">
							
							<view class="flex flex-1 gc-2 justify-between">
								<view>
									<view class="flex flex-1">
										<text class=" text-nowrap">名称:</text>
										<text class=" text-nowrap">{{item.goodsName}}</text>
									</view>


									<view class="flex flex-1">
										<text class=" text-nowrap">条形码:</text>
										<text class=" text-nowrap">{{item.barCode}}</text>
									</view>

									<view class="flex flex-1">
										<text class=" text-nowrap">会员价:</text>
										<text class=" text-nowrap">{{item.memberPrice}}</text>
									</view>

									<view class="flex flex-1">
										<text class=" text-nowrap">零售价:</text>
										<text class=" text-nowrap">{{item.retailPrice}}</text>
									</view>


									<view class="flex flex-1">
										<text class=" text-nowrap">促销价:</text>
										<text class=" text-nowrap">{{item.salePrice}}</text>
									</view>
								</view>
								<view class="flex flex-col justify-between">
									<view class="button light" @click="goto('goods-light',goods-price)">改价</view>
									<view class="button light" @click="goto('goods-light',item)">闪灯</view>
								</view>
							</view>
							
						</uni-col>
					</uni-row>

				</uni-card>
			</uni-section>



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
					url: "/pages/" + path + "/" + path + "?data=" + encodeURIComponent(JSON.stringify(goodsInfo))
				})
			},
			getGoodsList() {
				goodsList({
					pageSize: 10
				}).then(res => {
					console.log(res.rows);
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


	.my-10 {
		margin: 60rpx 0;
	}

	.text-gray {
		color: gray;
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

	button {
		width: 50rpx;
		height: 35rpx;
		padding: 0 5 rpx;
	}

	.button {
		white-space: nowrap;
		padding: 5rpx 10rpx;
		border-radius: 5rpx;
		height: fit-content;
	}

	.light {
		background-color: #00A3E4;
		color: white;
	}


	.no-goods-photo {
		border: 2rpx solid #ececec;
		height: 100%;
		min-height: 200rpx;
	}
</style>
