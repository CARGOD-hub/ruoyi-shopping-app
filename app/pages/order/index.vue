<template>
	<view class="container">
		<!-- 订单列表循环 -->
		<view class="order-item" v-for="item in orderList" :key="item.orderId">
			<view class="order-no">订单编号：{{ item.orderNo }}</view>
			<view class="row">订单ID：{{ item.orderId }} | 用户ID：{{ item.userId }}</view>
			<view class="row">商品：{{ item.productName }} | 数量：{{ item.quantity }} | 总价：{{ item.totalPrice }}元</view>
			<view class="row">收货人：{{ item.receiverName }} | 电话：{{ item.receiverPhone }}</view>
			<view class="row">收货地址：{{ item.receiverAddress }}</view>
			<view class="row">订单状态：{{ item.status }} | 创建时间：{{ item.createTime }}</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			orderList: [],
			apiUrl: "http://localhost/dev-api/app/ruoyi-mall_order/order/list?pageNum=1&pageSize=10"
		}
	},
	onLoad() {
		this.getOrderData()
	},
	methods: {
		getOrderData() {
			uni.request({
				url: this.apiUrl,
				method: "GET",
				success: (res) => {
					console.log("接口返回", res)
					this.orderList = res.data.rows || []
					console.log("订单数据", JSON.stringify(this.orderList))
				},
				fail: (err) => {
					uni.showToast({ title: "订单加载失败", icon: "none" })
					console.error(err)
				}
			})
		}
	}
}
</script>

<style>
.container {
	padding: 20rpx;
	font-size: 26rpx;
}
.order-item {
	background: #fff;
	padding: 20rpx;
	margin-bottom: 30rpx;
	border-radius: 12rpx;
	box-shadow: 0 0 8rpx #eee;
}
.order-no {
	font-size: 30rpx;
	font-weight: bold;
	color: #f56c6c;
	margin-bottom: 10rpx;
}
.row {
	line-height: 2;
	color: #333;
	font-size: 24rpx;
}
</style>