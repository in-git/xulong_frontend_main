<template>
	<x-container title="价签列表">
		<view class="card">
			<image :src="data.imgSrc" mode="aspectFill"></image>
			<view class="info">
				<view class="title" v-text="data.goodsName"></view>
				<view class="size">
					<view class="size">
						145*456
					</view>
					<view class="desc">
						7.5寸
					</view>
				</view>
			</view>

			<view class="status">
				<view>
					<view>
						50%
					</view>
					<view>
						电量
					</view>
				</view>
				<x-line></x-line>
				<view>
					<view>
						48
					</view>
					<view>
						温度
					</view>
				</view>
				<x-line></x-line>

				<view>

					<view>
						<view v-if="data.status===1">在线</view>
						<view v-else>离线</view>
					</view>
					<view>
						状态
					</view>

				</view>
			</view>
		</view>

		<view class="title-tips">
			操作
		</view>

		<view class="actions">
			<view class="item">
				<view class="item-title">
					闪灯次数
				</view>
				<select>
					<option value="值">值</option>
				</select>
			</view>


			<view class="item">
				<view class="item-title">
					灯光颜色
				</view>
				<select>
					<option value="红">红</option>
					<option value="绿">绿</option>
				</select>
			</view>

			<view class="item save">
				保存
			</view>

		</view>
	</x-container>

</template>

<script>
	import {
		getPriceTag
	} from '../../http/api';
	export default {

		data() {
			return {
				data: {
					goodsName: "",
					imgSrc: "",
					status: "",
					tagId: ""
				}
			}
		},
		onLoad(option) {
			getPriceTag(option.id).then(res => {
				console.log(res);
				this.data = res.data
			})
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
</style>
