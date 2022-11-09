<template>
	<uni-nav-bar left-icon="left" right-icon="home" :title="title" @clickLeft="clickLeft" @clickTitle="goHome" />
</template>

<script>
	export default {
		name: "x-nav",
		props: {
			title: {
				type: String
			}
		},
		methods: {
			goHome() {
				uni.navigateTo({
					url: "/pages/home/home"
				})
			},
			clickLeft() {
				uni.navigateBack(1)
			}
		}
	}
</script>

<style lang="scss" scoped>
	.x-nav {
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
