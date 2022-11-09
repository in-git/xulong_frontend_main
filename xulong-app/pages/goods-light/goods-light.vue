<template>
	<view>
			<uni-nav-bar left-icon="left" @clickLeft="clickLeft" title="价签闪灯"></uni-nav-bar>
		<uni-card title="基础卡片" extra="额外信息" margin="8px">
			<uni-row class="demo-uni-row">
				<uni-col :span="8">
					<view>价签图片</view>
				</uni-col>
				<uni-col :span="16">
					<view>
						<uni-row>
							<uni-col>
								<view class="flex justify-between">
									<view class="">
										商品名称
									</view>
									<view class="">
										bas
									</view>
								</view>
							</uni-col>
						</uni-row>
					</view>
				</uni-col>
			</uni-row>
		</uni-card>


		<uni-card title="价签控制" class="unicard" margin="8px">

			<uni-forms :modelValue="formData">
				<uni-forms-item label="颜色" name="color">
					<uni-data-select v-model="formData.color" :localdata="colorList"></uni-data-select>
				</uni-forms-item>
				<uni-forms-item label="闪灯" name="name">
					<uni-easyinput type="text" v-model="formData.count" placeholder="闪灯次数" />
				</uni-forms-item>

			</uni-forms>

			<template #actions>

				<div class="text-right">
					<button size="mini" type="primary">确定</button>
					<button size="mini">保存</button>
				</div>
			</template>
		</uni-card>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				formData: {
					count: 0,
					color: "red"
				},
				colorList: [{
						value: 0,
						text: "红色"
					},
					{
						value: 1,
						text: "白色"
					},
				]
			};
		},
		methods:{
			getGoodsInfo(data){
				console.log(data);
			},
			clickLeft(){
				uni.navigateBack({
					delta: 1
				});
			}
		},
		onLoad() {
			uni.$on('goodsInfo',this.getGoodsInfo)
		},
		onUnload() {
			console.log("rim");
			uni.$off('goodsInfo',this.getGoodsInfo)
		},
	}
</script>

<style lang="scss">
	.unicard {
		min-height: 300rpx;
	}
</style>
