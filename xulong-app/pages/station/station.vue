<template>
	<view>
		<x-container title="旭龙物联">
			<view class="wrap">
				<uni-section title="基站列表" type="line"></uni-section>
			</view>

			<view>
				<view class="list-item" v-for="item in list" :key="item.stationId">
					<uni-section :title="item.stationNum" :sub-title="item.status === 1?'在线':'离线'" click="list-item">
						<template v-slot:right>
							操作
						</template>
						<view class="card-list">
							<uni-card :border="false">
								<view class="data">{{!!item.rangeTag?item.rangeTag:'空'}}</view>
								<view class="desc">价签个数</view>
							</uni-card>
							<view class="line"></view>
							<uni-card :border="false">
								<view class="data">{{!!item.sendTimes?item.sendTimes:'空'}}</view>
								<view class="desc">下发数据</view>
							</uni-card>
							<view class="line"></view>
							<uni-card :border="false">
								<view class="data">{{item.retainSend}}</view>
								<view class="desc">现存数据</view>
							</uni-card>
						</view>
					</uni-section>
				</view>

			</view>
		</x-container>

	</view>
</template>

<script>
	import {
		listStation
	} from '../../http/api';
	export default {
		data() {
			return {
				query: {
					pageNum: 1,
					pageSize: 40,
					status: undefined,
					/* 总页数,本地计算所得 */
					totalPage: 0,
					/* 总条数 */
					total: -0,
					tagCode: "",
				},
				list: []
			}
		},
		methods: {
			listStation() {
				listStation(this.query).then((res) => {
					this.list = res.rows
					console.log(res.rows);
				})
			}
		},
		mounted() {
			this.listStation()
		}
	}
</script>

<style lang="scss">
	.wrap {
		margin: 20rpx 0;
	}

	.card-list {
		display: flex;
		width: 100%;
		justify-content: space-between;
		text-align: center;
		align-items: center;

		.data,
		.desc {
			white-space: nowrap;
			width: fit-content;
		}

		.data {
			text-align: center;
			display: inline-block;
			font-size: 40rpx;
			color: #00A3E4;
		}

		.desc {
			font-size: 16rpx;
		}

		.line {
			width: 2rpx;
			height: 20rpx;
			background-color: gray;
		}
	}

	.list-item {
		margin-bottom: 20rpx;
	}
</style>
