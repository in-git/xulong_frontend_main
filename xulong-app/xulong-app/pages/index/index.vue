<template>
	<view class="content">
		<view class="up">

		</view>
		<view class="down">
			<view class="title">旭龙价签</view>
			<view class="desc">
				广东旭龙物联科技股份有限公成立于2006年，是一家从事自动
				识别技术和设备研发、生产、销售、服务为一体的高新科技企业
			</view>
			<view class="enter" @click="enter">
				立即进入
			</view>
		</view>

	</view>
</template>

<script>
	import Request from "../../http/http.js"
	export default {
		data() {
			return {
				title: 'Hello'
			}
		},
		onLoad() {},
		methods: {

			enter() {
				uni.navigateTo({
					url: '/pages/login/login'
				});
			}
		}
	}
</script>

<style scoped lang="scss">
	.content {
		height: 100vh;
		display: flex;
		flex-direction: column;

		.up {
			color: red;
			height: 60vh;
			background-image: url("../../static/view.svg");
			background-repeat: no-repeat;
			background-size: cover;
		}

		.down {
			flex-basis: 50%;
			padding: 0 30px;
			display: flex;
			flex-direction: column;
		}
	}

	.title {
		font-weight: bold;
		text-align: center;
		margin-top: 50rpx;
		color: #333;
		font-size: 32rpx;
	}

	.desc {
		color: #999;
		margin-top: 60rpx;
		font-size: 24rpx;
	}

	.enter {
		margin-top: 150rpx;
		text-align: center;
		background-color: #00A3E4;
		color: white;
		border-radius: 5rpx;
		cursor: pointer;
		font-size: 24rpx;
		padding: 24rpx;
	}
</style>
