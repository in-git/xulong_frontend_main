<template>
	<view class="x-nav">
		<view @click="goHome">
			<img src="../../static/home.svg" alt="home.svg" width="24">
		</view>
		<view>
			{{title}}
		</view>
		<view></view>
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
		methods:{
			goHome(){
				uni.navigateTo({
					url:"/pages/home/home"
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
.x-nav{
	padding-top: 40rpx;
	text-align: center;
	font-weight: bold;
	font-size: 36rpx;
	display: flex;
	justify-content: space-between;
	align-content: center;
	position: sticky;
	top: 0;
	background-color: #f5f5f5;
	z-index: 100;
}
</style>