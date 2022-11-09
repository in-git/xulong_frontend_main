<template>
	<view class="x-container">
		<x-nav :title="title"></x-nav>
		<slot></slot>
	</view>
</template>

<script>
	export default {
		name:"x-container",
		props:{
			title:{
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
.x-container{
	min-height: 100vh;
	background-color: #f8f8f8;
	font-size: 24rpx;
	padding: 0 16rpx;
	position: sticky;
	margin-top: 40rpx;
	top: 0;
	z-index: 100;
}
</style>