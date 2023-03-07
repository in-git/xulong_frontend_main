<template>
	<view>
		<uni-nav-bar title="现场盘库"></uni-nav-bar>
		<uni-card margin="8px">

			<uni-forms :modelValue="formData">
				<uni-forms-item label="所属区域" name="area">
					<uni-data-select v-model="formData.areaId" :localdata="areaList"></uni-data-select>
				</uni-forms-item>
				<uni-forms-item label="商品条形码" name="name">
					<uni-easyinput type="text" v-model="formData.barcode" placeholder="商品条形码" />
				</uni-forms-item>
				<uni-forms-item label="现场数量" name="name">
					<uni-easyinput type="text" v-model="formData.count" placeholder="现场数量" />
				</uni-forms-item>
				<uni-forms-item label="盘点时间" name="name">
					<uni-datetime-picker type="date" :clear-icon="false" v-model="formData.stockTime" />
				</uni-forms-item>

			</uni-forms>
			
			<button>确定</button>
		</uni-card>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				formData: {
					areaId: "",
					barcode: "",
					count: 0,
					stockTime: ""
				},
				areaList: []
			};
		}
	}
</script>

<style lang="scss">

</style>
