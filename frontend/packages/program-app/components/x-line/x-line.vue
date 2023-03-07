<template>
	<view class="x-line" :class="[h?'h':'v']">
		
	</view>
</template>

<script>
	export default {
		name:"x-line",
		props:{
			h:{
				type:Boolean,
				default:false
			}
		},
		data() {
			return {
				
			};
		}
	}
</script>

<style scoped lang="scss">
	.x-line{
		background-color: gray;
	}
	.h{
		width: 100%;
		height: 2rpx;
	}
	.v{
		height: 30rpx;
		width: 2rpx;
	}
</style>