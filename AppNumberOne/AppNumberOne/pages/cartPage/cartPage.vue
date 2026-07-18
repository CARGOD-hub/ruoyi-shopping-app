<template>
	<view class="page-wrap">
		<view class="header">
			<view class="header-left" @click="goBack">
				<text class="back-icon">‹</text>
			</view>
			<view class="header-title">购物车</view>
			<view class="header-right">
				<text @click="clearCart">清空</text>
			</view>
		</view>

		<scroll-view scroll-y class="cart-list">
			<view v-if="cartList.length === 0" class="empty-cart">
				<image src="/static/image/cartEmpty.png" mode="aspectFit" class="empty-img"></image>
				<text class="empty-text">购物车空空如也</text>
				<text class="empty-btn" @click="goHome">去逛逛</text>
			</view>

			<view v-else class="cart-item" v-for="item in cartList" :key="item.cartId">
				<view class="check-box-wrap" @click="toggleCheck(item)">
					<view class="check-box" :class="{ checked: item.isChecked === '1' }">
						<text v-if="item.isChecked === '1'" class="check-icon">✓</text>
					</view>
				</view>
				<image :src="item.productImage || '/static/image/p1.png'" mode="aspectFill" class="product-img" @click="goDetail(item.productId)"></image>
				<view class="product-info">
					<view class="tags-row">
						<text class="tag flag">旗舰店</text>
						<text class="tag brand">品牌</text>
					</view>
					<text class="product-name">{{ item.productName }}</text>
					<text class="product-sku">{{ item.sku || '默认规格' }}</text>
					<view class="sales-row">
						<text class="sales-text">多人说"物流很快"</text>
					</view>
					<view class="product-bottom">
						<text class="current-price">¥{{ item.productPrice }}</text>
						<view class="right-area">
							<view class="quantity-control">
								<view class="qty-btn" @click="decreaseQty(item)">
									<text>-</text>
								</view>
								<text class="qty-num">{{ item.cartNum }}</text>
								<view class="qty-btn" @click="increaseQty(item)">
									<text>+</text>
								</view>
							</view>
							<view class="delete-btn" @click="deleteCart(item)">
								<text>删除</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>

		<view v-if="cartList.length > 0" class="bottom-bar">
				<view class="select-all" @click="toggleSelectAll">
					<view class="check-box" :class="{ checked: isAllSelected }">
						<text v-if="isAllSelected" class="check-icon">✓</text>
					</view>
					<text>全选</text>
				</view>
				<view class="total-info">
					<text class="selected-text">已选{{ checkedCount }}件</text>
					<text class="total-label">合计：</text>
					<text class="total-price">¥{{ totalPrice.toFixed(2) }}</text>
				</view>
				<view class="submit-btn" :class="{ disabled: checkedCount === 0 }" @click="submitOrder">
					<text>立即订购</text>
				</view>
			</view>

			<view v-if="showAddressModal" class="address-modal" @click="closeAddressModal">
				<view class="address-modal-content" @click.stop>
					<view class="address-modal-header">
						<text class="modal-title">选择收货地址</text>
						<text class="modal-close" @click="closeAddressModal">✕</text>
					</view>
					<scroll-view scroll-y class="address-modal-list">
						<view v-if="addressList.length === 0" class="address-empty-tip">
							<text>暂无收货地址，请先添加</text>
							<view class="address-add-btn" @click="goAddAddress">+ 添加地址</view>
						</view>
						<view 
							v-for="item in addressList" 
							:key="item.id" 
							class="address-modal-card"
							:class="{ selected: selectedAddress && selectedAddress.id === item.id }"
							@click="selectAddress(item)"
						>
							<view class="address-modal-radio">
								<view class="radio-inner" v-if="selectedAddress && selectedAddress.id === item.id"></view>
							</view>
							<view class="address-modal-info">
								<view class="address-modal-user">
									<text class="address-modal-name">{{ item.realName }}</text>
									<text class="address-modal-phone">{{ item.phone }}</text>
								</view>
								<text class="address-modal-detail">{{ formatAddress(item) }}</text>
							</view>
						</view>
					</scroll-view>
					<view class="address-modal-footer">
						<view class="modal-cancel" @click="closeAddressModal">取消</view>
						<view class="modal-confirm" @click="confirmOrder">确定</view>
					</view>
				</view>
			</view>
		</view>
</template>

<script>
import { getCartList, updateCartNum, deleteCart, clearCart, updateChecked, checkAll, getInfo, createOrder } from '../../denglu/authApi.js'
import { api } from '@/utils/config.js'
import { getList } from '@/utils/request.js'
import auth from '../../denglu/auth.js'

export default {
	data() {
		return {
			cartList: [],
			userId: null,
			addressList: [],
			selectedAddress: null,
			showAddressModal: false
		}
	},
	onLoad() {
		this.resolveUserId()
	},
	onShow() {
		this.resolveUserId()
		if (this.userId) {
			this.loadCartList()
		}
		if (this.showAddressModal) {
			this.loadAddressList()
		}
	},
	computed: {
		isAllSelected() {
			if (this.cartList.length === 0) return false
			return this.cartList.every(item => item.isChecked === '1')
		},
		checkedCount() {
			return this.cartList.filter(item => item.isChecked === '1').reduce((sum, item) => sum + item.cartNum, 0)
		},
		totalPrice() {
			return this.cartList.filter(item => item.isChecked === '1').reduce((sum, item) => {
				return sum + parseFloat(item.productPrice) * item.cartNum
			}, 0)
		}
	},
	methods: {
		resolveUserId() {
			if (!auth.isLoggedIn()) {
				this.userId = null
				this.cartList = []
				return
			}
			const localUser = auth.getUserInfo()
			if (localUser && localUser.userId) {
				this.userId = localUser.userId
				return
			}
			const token = auth.getToken()
			if (!token) {
				this.userId = null
				return
			}
			getInfo(token).then(res => {
				const user = (res && res.data) || {}
				if (user && user.userId) {
					auth.setUserInfo({
						userId: user.userId,
						nickname: user.nickname,
						phone: user.phone,
						avatar: user.avatar,
						integral: user.integral
					})
					this.userId = user.userId
					this.loadCartList()
				}
			}).catch(err => {
				console.error('获取用户信息失败', err)
			})
		},
		loadCartList() {
			if (!this.userId) {
				this.cartList = []
				return
			}
			getCartList(this.userId).then(res => {
				if (res.code === 200) {
					this.cartList = res.list || (res.data && res.data.list) || []
				}
			}).catch(err => {
				console.error('加载购物车失败', err)
				this.cartList = []
			})
		},
		toggleCheck(item) {
			const isChecked = item.isChecked === '1' ? '0' : '1'
			updateChecked(item.cartId, isChecked).then(res => {
				if (res.code === 200) {
					item.isChecked = isChecked
				}
			})
		},
		toggleSelectAll() {
			const isChecked = this.isAllSelected ? '0' : '1'
			checkAll(this.userId, isChecked).then(res => {
				if (res.code === 200) {
					this.cartList.forEach(item => {
						item.isChecked = isChecked
					})
				}
			})
		},
		increaseQty(item) {
			if (item.cartNum >= 99) return
			const newNum = item.cartNum + 1
			updateCartNum(item.cartId, newNum).then(res => {
				if (res.code === 200) {
					item.cartNum = newNum
				}
			}).catch(err => {
				console.error('更新数量失败', err)
			})
		},
		decreaseQty(item) {
			if (item.cartNum <= 1) return
			const newNum = item.cartNum - 1
			updateCartNum(item.cartId, newNum).then(res => {
				if (res.code === 200) {
					item.cartNum = newNum
				}
			}).catch(err => {
				console.error('更新数量失败', err)
			})
		},
		deleteCart(item) {
			uni.showModal({
				title: '提示',
				content: '确定删除该商品吗？',
				success: (res) => {
					if (res.confirm) {
						deleteCart(item.cartId).then(res => {
							if (res.code === 200) {
								this.loadCartList()
								uni.showToast({ title: '删除成功', icon: 'success' })
							}
						})
					}
				}
			})
		},
		clearCart() {
			uni.showModal({
				title: '提示',
				content: '确定清空购物车吗？',
				success: (res) => {
					if (res.confirm) {
						clearCart(this.userId).then(res => {
							if (res.code === 200) {
								this.loadCartList()
								uni.showToast({ title: '清空成功', icon: 'success' })
							}
						})
					}
				}
			})
		},
		submitOrder() {
			if (!auth.isLoggedIn()) {
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/denglu/index' })
				}, 800)
				return
			}
			if (this.checkedCount === 0) {
				uni.showToast({ title: '请选择商品', icon: 'none' })
				return
			}
			this.loadAddressList().then(() => {
				if (this.addressList.length > 0) {
					this.selectedAddress = this.addressList[0]
					this.doCreateOrder()
				} else {
					this.showAddressModal = true
				}
			})
		},
		loadAddressList() {
			if (!auth.isLoggedIn()) {
				return Promise.resolve()
			}
			return getList(api.addressList, {
				pageNum: 1,
				pageSize: 20
			}).then(rows => {
				this.addressList = rows || []
				if (this.addressList.length > 0 && !this.selectedAddress) {
					this.selectedAddress = this.addressList[0]
				}
			}).catch(err => {
				this.addressList = []
				uni.showToast({ title: err.msg || '加载地址失败', icon: 'none' })
			})
		},
		formatAddress(item) {
			return [item.province, item.city, item.district, item.detail].filter(Boolean).join('')
		},
		selectAddress(item) {
			this.selectedAddress = item
		},
		closeAddressModal() {
			this.showAddressModal = false
			this.selectedAddress = null
		},
		confirmOrder() {
			if (!this.selectedAddress) {
				uni.showToast({ title: '请选择收货地址', icon: 'none' })
				return
			}
			this.doCreateOrder()
		},
		doCreateOrder() {
			const checkedItems = this.cartList.filter(item => item.isChecked === '1')
			if (checkedItems.length === 0) {
				uni.showToast({ title: '请选择商品', icon: 'none' })
				return
			}
			if (!this.selectedAddress) {
				uni.showToast({ title: '请选择收货地址', icon: 'none' })
				return
			}
			const cartIds = checkedItems.map(item => item.cartId)
			uni.showLoading({ title: '提交中...' })
			createOrder(this.userId, cartIds, this.selectedAddress.realName, this.selectedAddress.phone, this.formatAddress(this.selectedAddress)).then(res => {
				uni.hideLoading()
				if (res.code === 200) {
					uni.showToast({ title: '下单成功', icon: 'success' })
					this.closeAddressModal()
					this.loadCartList()
					setTimeout(() => {
						uni.navigateTo({ url: '/pages/orderPage/orderPage?tab=0' })
					}, 1500)
				} else {
					uni.showToast({ title: res.msg || '下单失败', icon: 'none' })
				}
			}).catch(err => {
				uni.hideLoading()
				uni.showToast({ title: err.message || '下单失败', icon: 'none' })
			})
		},
		goBack() {
			uni.navigateBack()
		},
		goHome() {
			uni.switchTab({ url: '/pages/MainPage/MainPage' })
		},
		goDetail(productId) {
			uni.navigateTo({ url: '/pages/productDetail/productDetail?productId=' + productId })
		},
		goAddAddress() {
			uni.navigateTo({ url: '/pages/addressPage/addressEdit' })
		}
	}
}
</script>

<style scoped>
.page-wrap {
	min-height: 100vh;
	background-color: #f5f5f5;
	display: flex;
	flex-direction: column;
}

.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	height: 88rpx;
	background-color: #ffffff;
	padding: 0 30rpx;
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.header-left, .header-right {
	width: 80rpx;
}

.back-icon {
	font-size: 56rpx;
	color: #333;
	line-height: 88rpx;
}

.header-title {
	font-size: 34rpx;
	font-weight: 600;
	color: #333;
}

.header-right text {
	font-size: 28rpx;
	color: #666;
	line-height: 88rpx;
}

.cart-list {
	flex: 1;
	padding-top: 88rpx;
	padding-bottom: calc(200rpx + var(--window-bottom));
}

.empty-cart {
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
	margin-bottom: 40rpx;
}

.empty-btn {
	padding: 20rpx 60rpx;
	background-color: #0bbbef;
	color: #ffffff;
	font-size: 28rpx;
	border-radius: 40rpx;
}

.cart-item {
	display: flex;
	background-color: #ffffff;
	padding: 24rpx 30rpx;
	margin-bottom: 10rpx;
}

.check-box-wrap {
	display: flex;
	align-items: flex-start;
	padding-top: 60rpx;
	padding-right: 20rpx;
	flex-shrink: 0;
}

.check-box {
	width: 44rpx;
	height: 44rpx;
	border: 2rpx solid #ccc;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #ffffff;
	transition: all 0.2s;
}

.check-box.checked {
	background-color: #ff4444;
	border-color: #ff4444;
}

.check-icon {
	font-size: 24rpx;
	color: #ffffff;
	font-weight: bold;
}

.product-img {
	width: 180rpx;
	height: 180rpx;
	border-radius: 8rpx;
	margin-right: 20rpx;
	flex-shrink: 0;
	background-color: #f8f8f8;
}

.product-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	min-width: 0;
}

.tags-row {
	display: flex;
	margin-bottom: 8rpx;
}

.tag {
	font-size: 20rpx;
	padding: 4rpx 10rpx;
	border-radius: 4rpx;
	margin-right: 10rpx;
}

.tag.flag {
	background-color: #ff4444;
	color: #ffffff;
}

.tag.brand {
	background-color: #fff0f0;
	color: #ff4444;
	border: 1rpx solid #ffccc7;
}

.product-name {
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
	overflow: hidden;
	text-overflow: ellipsis;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	line-height: 1.4;
	margin-bottom: 8rpx;
}

.product-sku {
	font-size: 24rpx;
	color: #999;
	margin-bottom: 8rpx;
}

.sales-row {
	margin-bottom: 10rpx;
}

.sales-text {
	font-size: 22rpx;
	color: #999;
}

.product-bottom {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-top: auto;
}

.current-price {
	font-size: 32rpx;
	color: #ff4444;
	font-weight: 600;
}

.right-area {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
}

.quantity-control {
	display: flex;
	align-items: center;
	background-color: #f5f5f5;
	border-radius: 6rpx;
	margin-bottom: 10rpx;
}

.qty-btn {
	width: 60rpx;
	height: 52rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 32rpx;
	color: #333;
	background-color: transparent;
}

.qty-num {
	width: 80rpx;
	height: 52rpx;
	line-height: 52rpx;
	text-align: center;
	font-size: 28rpx;
	background-color: #ffffff;
	border-left: 1rpx solid #eee;
	border-right: 1rpx solid #eee;
}

.delete-btn {
	font-size: 26rpx;
	color: #999;
	padding: 8rpx 16rpx;
}

.bottom-bar {
	position: fixed;
	bottom: var(--window-bottom);
	left: 0;
	right: 0;
	display: flex;
	align-items: center;
	height: 100rpx;
	background-color: #ffffff;
	padding: 0 30rpx;
	box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
	z-index: 100;
}

.select-all {
	display: flex;
	align-items: center;
	margin-right: 30rpx;
}

.select-all text {
	font-size: 28rpx;
	color: #333;
	margin-left: 10rpx;
}

.total-info {
	flex: 1;
	display: flex;
	align-items: center;
}

.selected-text {
	font-size: 24rpx;
	color: #666;
	margin-right: 15rpx;
}

.total-label {
	font-size: 26rpx;
	color: #666;
}

.total-price {
	font-size: 36rpx;
	color: #ff4444;
	font-weight: 600;
}

.submit-btn {
	background-color: #ff4444;
	color: #ffffff;
	font-size: 30rpx;
	font-weight: 500;
	padding: 24rpx 50rpx;
	border-radius: 50rpx;
}

.submit-btn.disabled {
	background-color: #ccc;
}

.address-modal {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: flex-end;
	z-index: 200;
}

.address-modal-content {
	width: 100%;
	background-color: #fff;
	border-radius: 20rpx 20rpx 0 0;
	max-height: 70vh;
	display: flex;
	flex-direction: column;
}

.address-modal-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #eee;
}

.modal-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.modal-close {
	font-size: 36rpx;
	color: #999;
}

.address-modal-list {
	flex: 1;
	max-height: 50vh;
	padding: 20rpx;
}

.address-empty-tip {
	text-align: center;
	padding: 60rpx 30rpx;
	color: #999;
	font-size: 28rpx;
}

.address-add-btn {
	margin-top: 30rpx;
	color: #ff4444;
	font-size: 30rpx;
}

.address-modal-card {
	display: flex;
	align-items: flex-start;
	padding: 24rpx;
	background: #f9f9f9;
	border-radius: 12rpx;
	border: 2rpx solid transparent;
	margin-bottom: 20rpx;
}

.address-modal-card.selected {
	background: #fff;
	border-color: #ff4444;
}

.address-modal-radio {
	width: 40rpx;
	height: 40rpx;
	border: 2rpx solid #ddd;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.address-modal-card.selected .address-modal-radio {
	border-color: #ff4444;
}

.radio-inner {
	width: 24rpx;
	height: 24rpx;
	background: #ff4444;
	border-radius: 50%;
}

.address-modal-info {
	flex: 1;
}

.address-modal-user {
	display: flex;
	align-items: center;
	margin-bottom: 12rpx;
}

.address-modal-name {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
	margin-right: 24rpx;
}

.address-modal-phone {
	font-size: 28rpx;
	color: #666;
}

.address-modal-detail {
	font-size: 28rpx;
	color: #666;
	line-height: 1.5;
}

.address-modal-footer {
	display: flex;
	padding: 24rpx 30rpx;
	border-top: 1rpx solid #eee;
	padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
}

.modal-cancel {
	flex: 1;
	text-align: center;
	padding: 24rpx;
	background: #f5f5f5;
	color: #666;
	font-size: 30rpx;
	border-radius: 10rpx;
	margin-right: 20rpx;
}

.modal-confirm {
	flex: 1;
	text-align: center;
	padding: 24rpx;
	background: #ff4444;
	color: #fff;
	font-size: 30rpx;
	font-weight: 500;
	border-radius: 10rpx;
}
</style>