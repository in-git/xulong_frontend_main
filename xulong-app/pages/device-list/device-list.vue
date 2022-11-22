<template>
	<x-container title="价签列表">
		<view class="search">
			<x-input placeholder="输入价签ID进行搜索"></x-input>
		</view>


		<view class="condition">
			<view>
				<uni-data-select v-model="selected.netId" :localdata="netArea"></uni-data-select>
			</view>

			<view>
				<uni-data-select v-model="selected.isOnline" :localdata="onLineOption"></uni-data-select>
			</view>

			<view>
				<uni-data-select v-model="selected.sizeId" :localdata="sizeOptions"></uni-data-select>
			</view>

		</view>

		<view class="action-title">
			<view>
				价签列表
			</view>
		</view>



		<view class="card-list">
			<view class="card flex justify-between align-center gc-3" v-for="(item,k) in list" :key="k">
				<image mode="aspectFit" :src="item.imgSrc"></image>
				<view class="flex-1">
					<view class="flex">
						<text class="text-bold info-item">价签ID</text>
						<text class="text-gray">{{item.tagCode}}</text>
					</view>
					<view>
						<text class="info-item ">商品名</text>
						<text class="text-gray">{{item.goodsName}}</text>
					</view>
					<view>
						<text class="info-item text-bold">价签颜色</text>
						<text class="text-gray">{{item.tagColor}}</text>
					</view>
					<view>
						<text class="info-item text-bold">价签尺寸</text>
						<text class="text-gray">{{item.resolutionDesc}}</text>
					</view>
					<view>
						<text class="info-item text-bold">在线状态</text>
						<text class="text-gray">{{item.status === "0" ? '在线':'离线'}}</text>
					</view>

					<view class="flex mt-2 gc-2">
						<view class="button" @click="selectItem(item)">
							编辑
						</view>
						<view class="button">
							改价
						</view>
					</view>
				</view>

			</view>

		</view>
	</x-container>
</template>


<script>
	import {
		listPriceTag
	} from '../../http/api';
	export default {
		data() {
			return {
				list: [],
				// 选择框
				selected: {
					isOnline: false,
					netId: 0,
					sizeId: 0
				},
				query: {
					pageNum: 1,
					pageSize: 40,
					status: undefined,
					/* 总页数,本地计算所得 */
					totalPage: 0,
					/* 总条数 */
					total: -0,
				},
				// 扫描到的结果
				qrcode: "",
				// 网关区域
				netArea: [{
						value: 1,
						text: "篮球"
					},
					{
						value: 2,
						text: "足球"
					},
					{
						value: 3,
						text: "游泳"
					},
				],
				onLineOption: [{
						value: 1,
						text: "在线"
					},
					{
						value: 2,
						text: "离线"
					},
				],
				sizeOptions: [{
						value: 1,
						text: "600*630"
					},
					{
						value: 2,
						text: "620*150"
					},
				]
			}
		},
		onLoad() {
			listPriceTag().then(res => {
				console.log(res);
				this.list = res.rows
			})
		},
		onReachBottom() {

		},
		methods: {
			scan() {

			},
			selectItem(item) {
				uni.$emit("device", item)
				uni.navigateTo({
					url: "/pages/device/device?id=" + item.tagId
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.search {
		padding: 40rpx 0;
	}

	.condition {
		display: flex;
		padding: 50rpx;
		padding-top: 0;
		justify-content: space-between;
		align-items: center;

	}

	.card-list {
		display: grid;
		grid-template-columns: 1fr;
		column-gap: 20rpx;
		row-gap: 20rpx;


		.card {
			height: 180rpx;
			border: #eee solid 2rpx;
			min-height: 250rpx;
			padding: 0 20rpx;

			image {
				border: 1px solid #eee;
				width: 200rpx;
				height: fit-content;
				filter: brightness(90%);
				height: 200rpx;
			}

			.card-info {
				display: flex;
				justify-content: space-between;
				padding: 0 20rpx;
			}
		}
	}

	.card {
		.tag-id {
			max-width: 100rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			text-align: center;
			white-space: nowrap;
			width: 200rpx;
			font-weight: bold;
		}
	}

	.button {
		text-align: center;
		padding: 10rpx 20rpx;
		height: fit-content;
		margin: 0;
		background-color: #eeeeee;
	}

	.text-gray {
		color: #999;
	}

	.info-item {
		width: 150rpx;
		display: inline-block;
	}
</style>
