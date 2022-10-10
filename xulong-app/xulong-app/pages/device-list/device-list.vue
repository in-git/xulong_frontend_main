<template>
	<x-container title="价签列表">
		<view class="search">
			<x-input placeholder="输入价签ID进行搜索"></x-input>
		</view>


		<view class="condition">
			<view class="title">
				条件筛选
			</view>
			<view>
				<select>
					<option>A区域</option>
					<option>B区域</option>
					<option>C区域</option>
				</select>
			</view>

			<view>
				<select>
					<option>在线</option>
					<option>离线</option>
				</select>
			</view>

			<view>
				<select>
					<option>尺寸A</option>
					<option>尺寸B</option>
				</select>
			</view>


		</view>

		<view class="action-title">
			<view>
				价签列表
			</view>
			<view @click="scan">
				扫描价签
			</view>
		</view>



		<view class="card-list">
			<view class="card">

			</view>
		</view>
	</x-container>
</template>


<script>
	export default {
		data() {
			return {

			}
		},
		methods: {
			scan() {
				console.log("scan");
				uni.scanCode({
					success: (res) => {
						this.msg = res.result
						uni.showToast({
							title:res.toString()
						})
					},
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.search {
		padding: 40rpx 0;
	}

	.action-title {
		display: flex;
		justify-content: space-between;
	}

	.condition {
		display: flex;
		padding: 50rpx;
		padding-top: 0;
		justify-content: space-between;
		align-items: center;

		select {
			border-radius: 15rpx;
			border-color: #eee;
			padding: 5rpx 10rpx;
			color: #666;
			font-size: 24rpx;
			background-color: #f5F5F5;
		}

		.title {
			color: #666;
		}
	}
</style>
