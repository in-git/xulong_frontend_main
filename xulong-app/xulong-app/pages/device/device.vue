<template>
	<x-container title="价签列表">
		<view class="card">
			<image :src="data.imgSrc" mode="aspectFill"></image>
			<view class="info">
				<view class="title" v-text="data.goodsName"></view>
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
				<x-line></x-line>
				<view>
					48度
				</view>
				<x-line></x-line>
				<view v-if="data.status===1">在线</view>
				<view  v-else>离线</view>
			</view>
		</view>

		<view class="title-tips">
			操作
		</view>

		<view>

		</view>
	</x-container>

</template>

<script>
import { getPriceTag } from '../../http/api';
	export default {

		data() {
			return {
				data: {
					goodsName:"",
					imgSrc:"",
					status:"",
					tagId:""
				}
			}
		},
		onLoad(option) {
			getPriceTag(option.id).then(res=>{
				console.log(res);
				this.data = res.data
			})
		}

	}
</script>

<style scoped lang="scss">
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
		border-radius: 20rpx;
		overflow: hidden;
		margin-top: 50rpx;
		background-color: white;

		image {
			height: 300rpx;
			background-color: #eee;
			width: 100%;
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
			align-items: center;
			font-size: 24rpx;
			margin: 40rpx 0;
			color: gray;
		}
	}
</style>
