<template>
	<x-container title="价签列表">
		<view class="search">
			<x-input placeholder="输入价签ID进行搜索"></x-input>
		</view>


		<view class="condition">
			<view class="title">
				条件筛选
			</view>
			<view>
				<select>
					<option>A区域</option>
					<option>B区域</option>
					<option>C区域</option>
				</select>
			</view>

			<view>
				<select>
					<option>在线</option>
					<option>离线</option>
				</select>
			</view>

			<view>
				<select>
					<option>尺寸A</option>
					<option>尺寸B</option>
				</select>
			</view>

		</view>

		<view class="action-title">
			<view>
				价签列表
			</view>
			<view @click="scan">
				<image src="../../static/scan.svg" mode="aspectFill"></image>
			</view>
		</view>



		<view class="card-list">
			<view class="card" v-for="(item,k) in list" :key="k" @click="selectItem(item)">
				<image mode="aspectFill" :src="item.imgSrc"></image>
				<view class="actions">

				</view>
				<view class="card-info">
					<view v-text="item.tagCode" class="tag-id"></view>
					<view v-text="item.goodsName" class="text-gray"></view>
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
				query: {
					pageNum: 1,
					pageSize: 40,
					status: undefined,
					/* 总页数,本地计算所得 */
					totalPage: 0,
					/* 总条数 */
					total: -0,
					tagCode: "",
				}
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
				uni.scanCode({
					success: (res) => {
						this.msg = res.result
						uni.showToast({
							title: res.toString()
						})
					},
				})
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

	.action-title {
		display: flex;
		justify-content: space-between;
		margin-bottom: 10rpx;
		color: #666;

		image {
			width: 42rpx;
			height: 32rpx;
		}
	}

	.condition {
		display: flex;
		padding: 50rpx;
		padding-top: 0;
		justify-content: space-between;
		align-items: center;

		select {
			border-radius: 15rpx;
			border-color: #eee;
			padding: 5rpx 10rpx;
			color: #666;
			font-size: 24rpx;
			background-color: #f5F5F5;
		}
	}

	.card-list {
		display: grid;
		grid-template-columns: 1fr 1fr;
		column-gap: 20rpx;
		row-gap: 20rpx;

		.card {

			height: 180rpx;
			border: #eee solid 2rpx;

			image {
				background-color: #eee;
				width: 100%;
				height: 120rpx;
				filter: brightness(90%);
			}

			.card-info {
				display: flex;
				justify-content: space-between;
				padding: 0 20rpx;
				height: calc(180rpx - 120rpx);
				line-height: calc(180rpx - 120rpx);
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
</style>
