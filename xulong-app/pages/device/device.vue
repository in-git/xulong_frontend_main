<template>
	<x-container title="价签列表">
		<view class="card">
			<image :src="data.imgSrc" mode="aspectFill"></image>
		</view>
		<uni-list>
			<uni-list-item title="价签编码" :rightText="data.tagCode"></uni-list-item>
			<uni-list-item title="商品名" :rightText="data.goodsName">
			</uni-list-item>
			<uni-list-item title="电量" rightText="50%"></uni-list-item>
			<uni-list-item title="温度" rightText="50C"></uni-list-item>
			<uni-list-item title="状态" rightText="在线"></uni-list-item>
		</uni-list>

		<uni-card title="商品信息" padding="0" margin="20rpx 0 0 0 ">
			<uni-list>
				<uni-list-item>
					<template #header>
						<view class="flex justify-between w-100 align-center">
							<text>商品名</text>
							<input v-model="goodsInfo.goodsName" />
						</view>
					</template>
				</uni-list-item>

				<uni-list-item>
					<template #header>
						<view class="flex justify-between w-100 align-center">
							<text>零售价</text>
							<input v-model="goodsInfo.retailPrice" />
						</view>
					</template>
				</uni-list-item>

				<uni-list-item>
					<template #header>
						<view class="flex justify-between w-100 align-center">
							<text>零售价</text>
							<input v-model="goodsInfo.salePrice" />
						</view>
					</template>
				</uni-list-item>


				<uni-list-item>
					<template #header>
						<view class="flex justify-between w-100 align-center">
							<text>会员价</text>
							<input v-model="goodsInfo.memberPrice" />
						</view>
					</template>
				</uni-list-item>


			</uni-list>
		</uni-card>

		<view class="title-tips">
			操作
		</view>

		<view class="actions">
			<view class="item align-center">
				<view class="item-title">
					闪灯次数
				</view>
				<view>
					<uni-data-select v-model="temp.count" :localdata="colorList"></uni-data-select>
				</view>
			</view>


			<view class="item flex align-center">
				<view>
					灯光颜色
				</view>
				<view>
					<uni-data-select v-model="temp.color" :localdata="colorList"></uni-data-select>
				</view>
			</view>

			<view class="item save" @click="save">
				保存
			</view>

		</view>
	</x-container>

</template>

<script>
	import {
		findGoodsByBarcode,
		getGoods,
		getPriceTag,
		updateGoods
	} from '../../http/api';
	export default {

		data() {
			return {
				// 商品信息
				goodsInfo: {
					goodsName: "",
					retailPrice: "",
					memberPrice: "",
					salePrice: "",
				},
				data: {
					goodsName: "",
					imgSrc: "",
					status: "",
					tagId: ""
				},
				temp: {
					count: "",
					color: ""
				},
				colorList: [{
						value: "red",
						text: "红色"
					},
					{
						value: "black",
						text: "黑色"
					},
					{
						value: "white",
						text: "白色"
					},
				]
			}
		},
		onLoad(option) {
			getPriceTag(option.id).then(res => {
				this.data = res.data

				getGoods(this.data.goodsId).then(res => {
					console.log(res);
					this.goodsInfo = res.data
				})
			})
		},
		methods: {
			save() {
				updateGoods(this.goodsInfo).then(res => {
					console.log(res);
				})
			}
		}
	}
</script>

<style scoped lang="scss">
	.title-tips {
		padding: 0 40rpx;
		padding-top: 20rpx;
	}

	select {
		border: none !important;
		background-color: transparent;
		font-size: 20rpx;
		padding: 0 20rpx;
		border-radius: 0;
	}

	.actions {
		.item {
			display: flex;
			justify-content: space-between;
			background-color: white;
			padding: 20rpx 40rpx;
			border-radius: 5rpx;
			margin-bottom: 20rpx;
		}

		.item-title {
			color: gray;
		}

		.save {
			background-color: #00A3E4;
			color: white;
			justify-content: center;
			margin-top: 60rpx;
		}
	}

	.title-tips {
		color: gray;
		font-size: 24rpx;
		margin: 20rpx 0;
	}

	.x-device {
		background-color: #f5f5f5;
		padding: 0 48rpx;
		min-height: 100vh;
	}

	.card {
		border-radius: 10rpx;
		overflow: hidden;
		margin-top: 50rpx;
		background-color: white;

		image {
			height: 300rpx;
			background-color: #eee;
			width: 100%;
			filter: brightness(90%);
		}

		.info {
			padding: 0 40rpx;
			font-size: 32rpx;
			display: flex;
			margin-top: 20rpx;
			align-items: center;
			width: calc(100% - 80rpx);
			justify-content: space-between;

			.size {
				display: flex;
			}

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
			align-items: center;
			font-size: 24rpx;
			margin: 40rpx 0;
			color: gray;
		}
	}

	input {
		border: none;
		text-align: center;
		color: #666;
		width: 150rpx;
	}
</style>
