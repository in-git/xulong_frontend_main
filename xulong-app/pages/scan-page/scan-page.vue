<template>
	<view>
		<x-container title="快速绑定">
			<uni-card title="绑定价签" margin="10px 0px">
				<view class="photo-container">
					<view class="flex flex-s h-100" @click="scanDeviceCode" v-if="!current.tagCode">
						<uni-icons type="plus-filled" size="48"></uni-icons>
					</view>
					<view class="flex flex-s h-100" v-else>

						<view class="">
							<view class="inline-block">
								{{current.tagCode}}
							</view>
							<view>
								<button size="mini" @click="scanDeviceCode">重新扫描</button>
							</view>
						</view>
					</view>
				</view>
			</uni-card>

			<uni-card title="绑定商品" margin="10px 0px">
				<view class="photo-container">
					<view class="flex flex-s h-100" @click="scanGoodsCode" v-if="!current.goodsId">
						<uni-icons type="plus-filled" size="48"></uni-icons>
					</view>
					<view class="flex flex-s h-100" v-else>
						<view class="">
							<view class="inline-block">
								{{current.goodsId}}
							</view>
							<view>
								<button size="mini" @click="scanGoodsCode">重新扫描</button>
							</view>
						</view>
					</view>
				</view>
			</uni-card>
			<view>
				<uni-data-select label="选择模板" clear v-model="current.templateId" :localdata="templateOptions"
					@change="selectItem">
				</uni-data-select>
			</view>
			<uni-card margin="10px 0px" class="text-center preview-card " title="预览图">
				<view class="flex flex-s">
					<uni-icons type="image-filled" size="60"></uni-icons>
				</view>
			</uni-card>

			<button class="save flex flex-s" @click="save">保存</button>
		</x-container>
	</view>
</template>

<script>
	import {
		getPriceTag,
		listTemplate,
		updatePriceTag
	} from '../../http/api';
	var globalEvent = uni.requireNativePlugin('globalEvent');

	var barcodeModel = uni.requireNativePlugin("iData-BarcodePlugin-BarcodeModule")
	// const modal = uni.requireNativePlugin('modal');

	// var globalEvent = uni.requireNativePlugin('globalEvent');
	export default {
		data() {
			return {
				// 扫描到设备的码
				templateOptions: [],
				current: {
					templateId: "",
					goodsId: "",
					tagCode: ""
				}
			};
		},
		mounted() {
			this.getlistTemplate()
			globalEvent.addEventListener('iDataBarcodeEvent', function(e) {
				modal.toast({
					//条码结果示例：{"barcode","条码数据"}
					message: "收到条码：" + JSON.stringify(e),
					duration: 1.5
				});
			});

		},
		methods: {
			getlistTemplate() {
				listTemplate().then(res => {
					var templateList = res.rows
					templateList.forEach(templateItem => {
						this.templateOptions.push({
							value: templateItem.templateId,
							text: templateItem.templateName
						})
					})
				})
			},

			save() {
				console.log(this.current);
				updatePriceTag(this.current).then(res => {
					console.log(res);
				})
			},
			selectItem(item) {
				console.log(item);
				// this.current.templateId = item.templateId
			},
			clickLeft() {
				uni.navigateBack({
					delta: 1
				});
			},
			// 扫描到价签后,获取当下价签的数据
			scanDeviceCode() {
				barcodeModel.initScan((ret) => {
					uni.showToast({
						title: "any"
					})
				});
				getPriceTag("1587016260073844738").then(tagInfo => {
					console.log(tagInfo);
				})
			},
			scanGoodsCode() {
				barcodeModel.initScan((ret) => {
					uni.showToast({
						title: "any"
					})
				});
			}
		},
	}
</script>

<style lang="scss">
	.photo-container {
		height: 100rpx;
	}

	.preview-card {
		min-height: 300rpx;
	}

	.save {
		height: 80rpx;
	}
</style>
