<template>
	<view class="title">
		{{title}}
	</view>
</template>

<script>
	export default {
		name:"x-nav",
		props:{
			title:{
				type:String
			}
		},
	}
</script>

<style lang="scss" scoped>
.title{
	padding-top: 40rpx;
	text-align: center;
	font-weight: bold;
	font-size: 36rpx;
}
</style>