<template>
	<view class="x-input">
		<input type="text" :placeholder="placeholder">
	</view>
</template>

<script>
	export default {
		name:"x-input",
		props:{
			/* placeholder */
			placeholder:{
				type:String
			}
		},
		data() {
			return {
				
			};
		}
	}
</script>

<style lang="scss" scoped>
	input{
		background-color: white;
		border-radius: 40rpx;
		height: 72rpx;
		padding: 0 20rpx;
		font-size: 24rpx;
		text-align: center;
	}
</style>