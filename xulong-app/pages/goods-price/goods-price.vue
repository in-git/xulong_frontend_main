<template>
	<view>
		<uni-nav-bar title="商品改价"></uni-nav-bar>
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


		<uni-card title="商品价格" class="unicard" margin="8px">

			<uni-forms :modelValue="formData">
				<uni-forms-item label="零售价" name="name">
					<uni-easyinput type="text" v-model="formData.count" placeholder="零售价" />
				</uni-forms-item>
				<uni-forms-item label="会员价" name="name">
					<uni-easyinput type="text" v-model="formData.count" placeholder="会员价" />
				</uni-forms-item>
				<uni-forms-item label="促销价" name="name">
					<uni-easyinput type="text" v-model="formData.count" placeholder="促销价" />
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
			};
		},
		onLoad() {
			uni.$on('goodsInfo',this.getGoodsInfo)
		},
		onUnload() {
			console.log("rim");
			uni.$off('goodsInfo',this.getGoodsInfo)
		},
		methods:{
			getGoodsInfo(data){
				console.log(data);
			}
		},
	}
</script>

<style lang="scss">

</style>
