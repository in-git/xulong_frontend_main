<template>
	<view>
		<x-container title="快速绑定">
			<uni-card title="绑定价签" margin="10px 0px">
				<view class="photo-container">
					<view class="flex flex-s h-100" @click="scanDeviceCode" v-if="!deviceCode">
						<uni-icons type="image-filled" size="60"></uni-icons>
					</view>
					<view class="flex flex-s h-100">
						<view class="">
							{{deviceCode}}
						</view>
						<view class="block">
							<button size="mini">重新扫描</button>
						</view>
					</view>
				</view>
			</uni-card>

			<uni-card title="绑定商品" margin="10px 0px">
				<view class="photo-container">
					<view class="flex flex-s h-100" @click="scanGoodsCode" v-if="!goodsCode">
						<uni-icons type="image-filled" size="60"></uni-icons>
					</view>
					<view class="flex flex-s h-100">
						<view class="block">
							{{goodsCode}}
						</view>
						<button size="mini">重新扫描</button>
					</view>
				</view>
			</uni-card>

		</x-container>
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
					fail() {
						uni.showToast({
							title:"失败",
							
						})
					}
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
