<template>
	<view>
		<uni-nav-bar left-icon="left" @clickLeft="clickLeft" title="扫描"></uni-nav-bar>

		<uni-card title="绑定价签">
			<view class="photo-container">
				<view class="flex flex-s h-100" @click="scanDeviceCode" v-if="!deviceCode">
					<uni-icons type="image-filled" size="60"></uni-icons>
				</view>
				<view class="flex flex-s h-100">
					{{deviceCode}}
				</view>
			</view>
		</uni-card>

		<uni-card title="绑定商品">
			<view class="photo-container">
				<view class="flex flex-s h-100" @click="scanGoodsCode" v-if="!goodsCode">
					<uni-icons type="image-filled" size="60"></uni-icons>
				</view>
				<view class="flex flex-s h-100">
					{{goodsCode}}
				</view>
			</view>
		</uni-card>


	</view>
</template>

<script>
	export default {
		data() {
			return {
				// 扫描到设备的码
				deviceCode: "",
				goodsCode: ""
			};
		},
		methods: {
			clickLeft() {
				uni.navigateBack({
					delta: 1
				});
			},
			scanDeviceCode() {
				uni.scanCode({
					success: (res) => {
						this.deviceCode = res.result
					},
				})
			},
			scanGoodsCode() {
				uni.scanCode({
					success: (res) => {
						this.goodsCode = res.result
					},
				})
			}
		},
	}
</script>

<style lang="scss">
	.photo-container {
		height: 200rpx;
	}
</style>
