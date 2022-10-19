<template>
	<view>
		<x-container title="旭龙物联">
			<view class="x-input">
				<x-input placeholder="输入价签ID"></x-input>
			</view>
			<uni-section title="下发队列" type="line">
				<uni-card :is-shadow="false" is-full v-for="(item,k) in list" :key="k">
					<view class="card">
						<view class="card-info">
							<view class="card-id">
								ID:{{item.tagCode}}
							</view>
							<view class="card-time">
								{{item.sendTime}}
							</view>
						</view>
						<view>{{status[item.status-1]}}</view>
					</view>
				</uni-card>
			</uni-section>

		</x-container>
	</view>
</template>

<script>
	import {
		listSendqueue
	} from '../../http/api';
	export default {
		data() {
			return {
				list: [],
				status: ["待更新", "更新中", "已更新", "已过期"],
				query: {
					pageNum: 1,
					pageSize: 40,
					status: undefined,
					/* 总页数,本地计算所得 */
					totalPage: 0,
					/* 总条数 */
					total: -0,
					tagCode: "",
				}
			};
		},
		mounted() {
			this.listSendqueue()
		},
		methods: {
			listSendqueue() {
				console.log(this.query);
				listSendqueue(this.query).then(res => {
					for (let key in res.rows) {
						this.list.push(res.rows[key])
					}
				})
			}
		},
		onReachBottom() {
			console.log("riun");
			this.query.pageNum++
			this.listSendqueue()
		}
	}
</script>

<style lang="scss">
	.x-input {
		margin: 30rpx 0;
	}

	.card {
		display: flex;
		justify-content: space-between;
		padding: 10rpx 0;
	}

	.card-success {
		color: rgb(66, 185, 131);
	}

	.card-failure {
		color: #f90093;
	}

	.card-time {
		color: #aaa;
		font-size: 14rpx;
	}
</style>
