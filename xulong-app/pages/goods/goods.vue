<template>
	<x-container title="商品管理">
		<x-input placeholder="输入商品ID或名称" class="my-10"></x-input>
		<!-- 商品列表 -->
		<view class="x-title">
			商品列表
		</view>
		<view class="goods-list">


			<uni-section :title="item.goodsName" type="line" v-for="item in list">
				<uni-card :title="item.goodsName" :isFull="true" sub-title="绑定价签5个" extra="额外信息">
					<!-- 价格 -->
					<template #title>
						<!-- 		<view class="price flex justify-betwee">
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
						</view> -->

						<uni-row>
							<uni-col :span="12">
								<uni-card>
									<view class="flex justify-between w-100">
										<text>会员价</text>
										<uni-tag :text="item.memberPrice" type="primary" />
									</view>
								</uni-card>
							</uni-col>
							<uni-col :span="12">
								<uni-card>
									<view class="flex justify-between w-100">
										<text>零售价</text>
										<uni-tag :text="item.salePrice" type="primary" />
									</view>

								</uni-card>
							</uni-col>
						</uni-row>
					</template>

					<view slot="actions">
						<uni-list >
							<uni-list-item clickable title="闪灯" @click="goto('goods-light',item)" showArrow></uni-list-item>
							<uni-list-item clickable title="改价" @click="goto('goods-price',item)" showArrow></uni-list-item>
						</uni-list>
					</view>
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
</style>
