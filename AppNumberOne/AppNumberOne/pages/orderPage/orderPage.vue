<template>
	<view class="page-wrap">
		<view class="header">
			<view class="header-title">我的订单</view>
		</view>

		<view class="tabs-wrap">
			<view class="tabs">
				<view 
					v-for="tab in tabs" 
					:key="tab.value" 
					class="tab-item" 
					:class="{ active: activeTab === tab.value }"
					@click="switchTab(tab.value)"
				>
					<text>{{ tab.label }}</text>
				</view>
			</view>
		</view>

		<scroll-view scroll-y class="order-list">
			<view v-if="orderList.length === 0" class="empty-order">
				<image src="/static/image/orderEmpty.png" mode="aspectFit" class="empty-img"></image>
				<text class="empty-text">暂无订单</text>
			</view>

			<view class="pay-modal" v-if="payModal.show" @click="payModal.show = false">
				<view class="pay-content" @click.stop>
					<view class="pay-header">
						<text class="pay-title">选择支付方式</text>
						<text class="pay-close" @click="payModal.show = false">×</text>
					</view>
					<view class="pay-body">
						<view class="pay-total-info">
							<text class="pay-total-label">订单金额：</text>
							<text class="pay-total-amount">¥{{ payModal.order && payModal.order.totalPrice || 0 }}</text>
						</view>
						<view class="pay-type-list">
							<view 
								v-for="payType in payTypes" 
								:key="payType.value"
								class="pay-type-item"
								:class="{ active: payModal.selectedPayType === payType.value }"
								@click="payModal.selectedPayType = payType.value"
							>
								<view class="pay-type-radio">
									<view class="radio-inner" v-if="payModal.selectedPayType === payType.value"></view>
								</view>
								<text class="pay-type-name">{{ payType.label }}</text>
							</view>
						</view>
					</view>
					<view class="pay-footer">
						<view class="btn-cancel" @click="payModal.show = false">取消</view>
						<view class="btn-confirm" @click="confirmPay">确认支付</view>
					</view>
				</view>
			</view>

			<view v-else class="order-card" v-for="order in orderList" :key="order.orderId">
				<view class="order-header">
					<text class="order-no">订单编号：{{ order.orderNo }}</text>
					<text class="order-status" :class="getStatusClass(order.status)">{{ getStatusText(order.status) }}</text>
				</view>

				<view class="order-items">
					<view class="order-item" v-for="item in order.items" :key="item.orderItemId">
						<image :src="item.productImage || '/static/image/p1.png'" mode="aspectFill" class="item-img"></image>
						<view class="item-info">
							<text class="item-name">{{ item.productName }}</text>
							<text class="item-price">¥{{ item.productPrice }}</text>
							<text class="item-qty">x{{ item.quantity }}</text>
							<view v-if="order.status === '1'" class="evaluate-btn" @click="goEvaluate(item.productId, item.productName)">
								<text>去评价</text>
							</view>
						</view>
					</view>
				</view>

				<view class="order-footer">
					<view class="order-total">
						<text class="total-label">合计：</text>
						<text class="total-price">¥{{ order.totalPrice }}</text>
					</view>
					<view class="order-actions">
						<view v-if="order.status === '0'" class="action-btn pay" @click="payOrder(order)">
							<text>去付款</text>
						</view>
						<view v-if="order.status === '1'" class="action-btn send" @click="remindSend(order)">
							<text>催发货</text>
						</view>
						<view v-if="order.status === '2'" class="action-btn confirm" @click="confirmOrder(order)">
							<text>确认收货</text>
						</view>
						<view v-if="order.status === '3'" class="action-btn delete" @click="deleteOrder(order)">
							<text>删除订单</text>
						</view>
						<view v-if="order.status !== '3' && order.status !== '4'" class="action-btn cancel" @click="cancelOrder(order)">
							<text>取消订单</text>
						</view>
					</view>
				</view>

				<view class="order-time">
					<text>下单时间：{{ formatTime(order.createTime) }}</text>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { getOrderList, updateOrderStatus, deleteOrder } from '../../denglu/authApi.js'
import auth from '../../denglu/auth.js'
import { getList } from '../../utils/request.js'
import { api } from '../../utils/config.js'

export default {
	data() {
		return {
			orderList: [],
			userId: null,
			activeTab: 'all',
			tabs: [
				{ value: 'all', label: '全部' },
				{ value: '0', label: '待付款' },
				{ value: '1', label: '待发货' },
				{ value: '2', label: '待收货' },
				{ value: '3', label: '已完成' },
				{ value: '4', label: '已取消' }
			],
			payTypes: [
				{ value: '1', label: '微信支付' },
				{ value: '2', label: '支付宝支付' },
				{ value: '3', label: '银行卡支付' }
			],
			payModal: {
				show: false,
				order: null,
				selectedPayType: '1'
			}
		}
	},
	onLoad(options) {
		this.resolveUserId()
		if (options && options.tab) {
			this.activeTab = options.tab
		}
	},
	onShow() {
		this.resolveUserId()
		if (this.userId) {
			this.loadOrderList()
		}
	},
	methods: {
		resolveUserId() {
			if (!auth.isLoggedIn()) {
				this.userId = null
				this.orderList = []
				return
			}
			const localUser = auth.getUserInfo()
			if (localUser && localUser.userId) {
				this.userId = localUser.userId
				return
			}
			this.userId = null
		},
		switchTab(tab) {
			this.activeTab = tab
			this.loadOrderList()
		},
		loadOrderList() {
			if (!this.userId) {
				this.orderList = []
				return
			}
			getOrderList(this.userId).then(res => {
				if (res.code === 200) {
					let list = res.list || (res.data && res.data.list) || []
					if (this.activeTab !== 'all') {
						list = list.filter(order => order.status === this.activeTab)
					}
					this.orderList = list
				}
			}).catch(err => {
				console.error('加载订单失败', err)
				this.orderList = []
			})
		},
		getStatusText(status) {
			const statusMap = {
				'0': '待付款',
				'1': '已付款',
				'2': '已发货',
				'3': '已完成',
				'4': '已取消'
			}
			return statusMap[status] || '未知状态'
		},
		getStatusClass(status) {
			const classMap = {
				'0': 'status-pending',
				'1': 'status-paid',
				'2': 'status-shipped',
				'3': 'status-completed',
				'4': 'status-canceled'
			}
			return classMap[status] || ''
		},
		formatTime(time) {
			if (!time) return ''
			return time.replace('T', ' ').substring(0, 19)
		},
		cancelOrder(order) {
			let content = '确定取消该订单吗？'
			if (order.status === '1') {
				content = '该订单已付款，取消后将进行退款。确定取消吗？'
			} else if (order.status === '2') {
				content = '该订单已发货，确定取消吗？'
			}
			uni.showModal({
				title: '提示',
				content: content,
				success: (res) => {
					if (res.confirm) {
						updateOrderStatus(order.orderId, '4').then(res => {
							if (res.code === 200) {
								uni.showToast({ title: '取消成功', icon: 'success' })
								this.loadOrderList()
							}
						})
					}
				}
			})
		},
		payOrder(order) {
			this.payModal.order = order
			this.payModal.selectedPayType = '1'
			this.payModal.show = true
		},
		confirmPay() {
			if (!this.payModal.order) return
			updateOrderStatus(this.payModal.order.orderId, '1', this.payModal.selectedPayType).then(res => {
				if (res.code === 200) {
					uni.showToast({ title: '付款成功', icon: 'success' })
					this.payModal.show = false
					this.loadOrderList()
				}
			})
		},
		remindSend(order) {
			uni.showToast({ title: '已提醒商家发货', icon: 'none' })
		},
		confirmOrder(order) {
			uni.showModal({
				title: '提示',
				content: '确认已收到商品吗？',
				success: (res) => {
					if (res.confirm) {
						updateOrderStatus(order.orderId, '3').then(res => {
							if (res.code === 200) {
								uni.showToast({ title: '确认收货成功', icon: 'success' })
								this.loadOrderList()
							}
						})
					}
				}
			})
		},
		deleteOrder(order) {
			uni.showModal({
				title: '提示',
				content: '确定删除该订单吗？',
				success: (res) => {
					if (res.confirm) {
						deleteOrder(order.orderId).then(res => {
							if (res.code === 200) {
								uni.showToast({ title: '删除成功', icon: 'success' })
								this.loadOrderList()
							}
						})
					}
				}
			})
		},
		goEvaluate(productId, productName) {
			if (!auth.isLoggedIn()) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/denglu/index' })
				}, 800)
				return
			}
			const localUser = auth.getUserInfo()
			if (!localUser || !localUser.userId) {
				uni.showToast({ title: '用户信息缺失', icon: 'none' })
				return
			}
			uni.navigateTo({
				url: `/pages/reply/addreply?productId=${productId}&productName=${encodeURIComponent(productName)}&userId=${localUser.userId}`
			})
		}
	}
}
</script>

<style scoped>
.pay-modal {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.6);
	z-index: 1000;
	display: flex;
	align-items: center;
	justify-content: center;
}

.pay-content {
	width: 80%;
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;
}

.pay-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #eee;
}

.pay-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.pay-close {
	font-size: 48rpx;
	color: #999;
	line-height: 1;
}

.pay-body {
	padding: 30rpx;
}

.pay-total-info {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
	padding-bottom: 20rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.pay-total-label {
	font-size: 28rpx;
	color: #666;
}

.pay-total-amount {
	font-size: 36rpx;
	color: #ff4444;
	font-weight: bold;
}

.pay-type-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.pay-type-item {
	display: flex;
	align-items: center;
	padding: 25rpx;
	background: #f9f9f9;
	border-radius: 10rpx;
	border: 2rpx solid transparent;
	transition: all 0.3s;
}

.pay-type-item.active {
	background: #fff;
	border-color: #ff4444;
}

.pay-type-radio {
	width: 36rpx;
	height: 36rpx;
	border: 2rpx solid #ddd;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
}

.pay-type-item.active .pay-type-radio {
	border-color: #ff4444;
}

.radio-inner {
	width: 20rpx;
	height: 20rpx;
	background: #ff4444;
	border-radius: 50%;
}

.pay-type-name {
	font-size: 28rpx;
	color: #333;
}

.pay-footer {
	display: flex;
	border-top: 1rpx solid #eee;
}

.btn-cancel {
	flex: 1;
	text-align: center;
	line-height: 88rpx;
	font-size: 30rpx;
	color: #666;
	border-right: 1rpx solid #eee;
}

.btn-confirm {
	flex: 1;
	text-align: center;
	line-height: 88rpx;
	font-size: 30rpx;
	color: #fff;
	background: linear-gradient(135deg, #ff4d4f, #f5222d);
}

.page-wrap {
	min-height: 100vh;
	background-color: #f5f5f5;
	display: flex;
	flex-direction: column;
}

.header {
	height: 88rpx;
	background-color: #ffffff;
	display: flex;
	align-items: center;
	justify-content: center;
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.header-title {
	font-size: 34rpx;
	font-weight: 600;
	color: #333;
}

.tabs-wrap {
	position: fixed;
	top: 88rpx;
	left: 0;
	right: 0;
	background-color: #ffffff;
	z-index: 99;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.tabs {
	display: flex;
	justify-content: space-around;
	padding: 20rpx 0;
}

.tab-item {
	font-size: 28rpx;
	color: #666;
	padding: 10rpx 20rpx;
	position: relative;
}

.tab-item.active {
	color: #ff4444;
	font-weight: 500;
}

.tab-item.active::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: 40rpx;
	height: 4rpx;
	background-color: #ff4444;
	border-radius: 2rpx;
}

.order-list {
	flex: 1;
	padding-top: 180rpx;
	padding-bottom: 100rpx;
}

.empty-order {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 150rpx 0;
}

.empty-img {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 30rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

.order-card {
	background-color: #ffffff;
	margin: 20rpx;
	border-radius: 12rpx;
	padding: 24rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
	padding-bottom: 15rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.order-no {
	font-size: 24rpx;
	color: #999;
}

.order-status {
	font-size: 26rpx;
	font-weight: 500;
}

.status-pending {
	color: #ff6b35;
}

.status-paid {
	color: #10b981;
}

.status-shipped {
	color: #3b82f6;
}

.status-completed {
	color: #666;
}

.status-canceled {
	color: #999;
}

.order-items {
	margin-bottom: 20rpx;
}

.order-item {
	display: flex;
	margin-bottom: 15rpx;
}

.order-item:last-child {
	margin-bottom: 0;
}

.item-img {
	width: 120rpx;
	height: 120rpx;
	border-radius: 8rpx;
	flex-shrink: 0;
	background-color: #f8f8f8;
}

.item-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	margin-left: 15rpx;
	padding: 5rpx 0;
}

.item-name {
	font-size: 26rpx;
	color: #333;
	overflow: hidden;
	text-overflow: ellipsis;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	line-height: 1.4;
}

.item-price {
	font-size: 28rpx;
	color: #ff4444;
	font-weight: 500;
}

.item-qty {
		font-size: 24rpx;
		color: #999;
	}

	.evaluate-btn {
		align-self: flex-end;
		padding: 8rpx 20rpx;
		background: linear-gradient(135deg, #ff6b35, #ff8c42);
		border-radius: 20rpx;
		margin-top: 10rpx;
	}

	.evaluate-btn text {
		font-size: 22rpx;
		color: #fff;
		font-weight: 500;
	}

.order-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding-top: 15rpx;
	border-top: 1rpx solid #f0f0f0;
}

.order-total {
	display: flex;
	align-items: center;
}

.total-label {
	font-size: 26rpx;
	color: #666;
}

.total-price {
	font-size: 32rpx;
	color: #ff4444;
	font-weight: 600;
}

.order-actions {
	display: flex;
	gap: 15rpx;
}

.action-btn {
	padding: 12rpx 28rpx;
	border-radius: 6rpx;
	font-size: 24rpx;
	border: 1rpx solid;
}

.action-btn.cancel {
	color: #999;
	border-color: #ddd;
}

.action-btn.pay {
	color: #ffffff;
	background-color: #ff4444;
	border-color: #ff4444;
}

.action-btn.send {
	color: #3b82f6;
	border-color: #3b82f6;
}

.action-btn.confirm {
	color: #ff4444;
	border-color: #ff4444;
}

.action-btn.delete {
	color: #999;
	border-color: #ddd;
}

.order-time {
	margin-top: 15rpx;
	padding-top: 15rpx;
	border-top: 1rpx dashed #eee;
}

.order-time text {
	font-size: 22rpx;
	color: #bbb;
}
</style>