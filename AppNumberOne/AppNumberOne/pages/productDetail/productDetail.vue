<template>
	<view class="product-detail-page">
		<!-- 顶部轮播图 -->
		<view class="swiper-box">
			<swiper class="swiper" :indicator-dots="true" :autoplay="true" :interval="3000" :duration="500" indicator-color="rgba(255,255,255,0.6)" indicator-active-color="#fff">
				<swiper-item v-for="(item, index) in bannerList" :key="index">
					<image :src="item" mode="aspectFill" class="banner-image"></image>
				</swiper-item>
			</swiper>
		</view>

		<!-- 价格区域 -->
		<view class="price-section">
			<view class="price-row">
				<text class="current-price">￥{{product.productPrice}}</text>
				<text class="original-price">￥{{product.originalPrice || product.productPrice}}</text>
			</view>
			<view class="sales-row">
				<text class="sales-text">销量 {{product.sales || 0}}</text>
				<text class="stock-text">库存 {{product.productStock || 0}}</text>
			</view>
		</view>

		<!-- 商品信息卡片 -->
		<view class="info-card">
			<view class="product-name">{{product.productName}}</view>
			<view class="product-desc" v-if="product.productDesc">{{product.productDesc}}</view>
			<view class="tag-list">
				<view class="tag">正品保证</view>
				<view class="tag">极速发货</view>
				<view class="tag">售后无忧</view>
			</view>
		</view>

		<!-- 规格参数 -->
		<view class="spec-card">
			<view class="spec-title">规格参数</view>
			<view class="spec-list">
				<view class="spec-item">
					<text class="spec-label">商品编码</text>
					<text class="spec-value">{{product.productId || '--'}}</text>
				</view>
				<view class="spec-item">
					<text class="spec-label">商品分类</text>
					<text class="spec-value">{{product.categoryName || '默认分类'}}</text>
				</view>
				<view class="spec-item">
					<text class="spec-label">包装</text>
					<text class="spec-value">标准包装</text>
				</view>
				<view class="spec-item">
					<text class="spec-label">重量</text>
					<text class="spec-value">约500g</text>
				</view>
			</view>
		</view>

		<!-- 用户评价 -->
		<view class="review-card">
			<view class="review-header">
				<text class="review-title">用户评价</text>
				<text class="review-count" @click="goReplyList">共{{ replyList.length }}条 ›</text>
			</view>
			<view class="review-list" v-if="replyList.length > 0">
				<view class="review-item" v-for="(item, index) in replyList" :key="index">
					<view class="review-user">
						<view class="avatar">
							<text class="avatar-text">{{ getAvatarText(item.userId) }}</text>
						</view>
						<view class="user-info">
							<text class="user-name">用户{{ item.userId }}</text>
							<text class="review-time">{{ formatTime(item.createTime) }}</text>
						</view>
					</view>
					<view class="review-score">
						<text 
							v-for="i in 5" 
							:key="'s'+i" 
							class="star" 
							:class="{ active: i <= (item.productScore || 0) }"
						>★</text>
					</view>
					<text class="review-content">{{ item.comment }}</text>
					<view class="review-images" v-if="item.images">
						<image 
							v-for="(img, idx) in formatImages(item.images)" 
							:key="idx" 
							:src="formatImage(img)" 
							mode="aspectFill" 
							class="review-image"
							@click="previewImage(formatImages(item.images), idx)"
						/>
					</view>
					<view class="review-tags" v-if="item.conformityScore || item.serviceAttitudeScore || item.deliverySpeedScore">
						<view class="review-tag" v-if="item.conformityScore">
							<text>符合度 {{ getScoreText(item.conformityScore) }}</text>
						</view>
						<view class="review-tag" v-if="item.serviceAttitudeScore">
							<text>服务态度 {{ getScoreText(item.serviceAttitudeScore) }}</text>
						</view>
						<view class="review-tag" v-if="item.deliverySpeedScore">
							<text>配送速度 {{ getScoreText(item.deliverySpeedScore) }}</text>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-review" v-else>
				<text>暂无评价</text>
			</view>
		</view>

		<!-- 商品详情 -->
		<view class="detail-card">
			<view class="detail-title">商品详情</view>
			<view class="detail-content">
				<image v-if="product.productImage" :src="product.productImage" mode="widthFix" class="detail-image"></image>
				<view class="detail-text" v-else>
					<text>暂无详情图片</text>
				</view>
			</view>
		</view>

		<!-- 底部操作栏 -->
		<view class="bottom-bar">
			<view class="icon-btns">
				<view class="icon-btn">
					<image src="/static/image/tabbar1.png" mode="aspectFit"></image>
					<text>首页</text>
				</view>
				<view class="icon-btn">
					<image src="/static/image/tabbar3.png" mode="aspectFit"></image>
					<text>购物车</text>
				</view>
			</view>
			<view class="action-btns">
				<view class="btn-cart" @click="addToCart">加入购物车</view>
				<view class="btn-buy" @click="buyNow">立即购买</view>
			</view>
		</view>

		<!-- 购买弹窗 -->
		<view class="buy-modal" v-if="showBuyModal" @click="showBuyModal = false">
			<view class="buy-content" @click.stop>
				<view class="buy-header">
					<text class="buy-title">确认订单</text>
					<text class="buy-close" @click="showBuyModal = false">×</text>
				</view>
				<view class="buy-body">
					<view class="buy-product">
						<image :src="product.productImage || '/static/image/p1.png'" mode="aspectFill" class="buy-product-img"></image>
						<view class="buy-product-info">
							<text class="buy-product-name">{{product.productName}}</text>
							<text class="buy-product-price">¥{{product.productPrice}}</text>
							<view class="buy-product-quantity">
								<text>数量：</text>
								<view class="quantity-control">
									<text class="quantity-btn" @click="cartNum > 1 && cartNum--">-</text>
									<text class="quantity-num">{{cartNum}}</text>
									<text class="quantity-btn" @click="cartNum++">+</text>
								</view>
							</view>
						</view>
					</view>
					<view class="buy-divider"></view>
					<view class="buy-address-section">
						<view class="section-header">
							<text class="section-title">收货地址</text>
							<text class="section-add" @click="goAddAddress">+ 添加地址</text>
						</view>
						<view v-if="selectedAddress" class="address-card selected">
							<view class="address-radio">
								<view class="radio-inner"></view>
							</view>
							<view class="address-info">
								<view class="address-user">
									<text class="address-name">{{ selectedAddress.realName }}</text>
									<text class="address-phone">{{ selectedAddress.phone }}</text>
								</view>
								<text class="address-detail">{{ formatAddress(selectedAddress) }}</text>
							</view>
						</view>
						<view v-else class="no-address-tip">
							<text>请选择收货地址</text>
						</view>
						<view class="address-list">
							<view 
								v-for="item in addressList" 
								:key="item.id" 
								class="address-card"
								:class="{ selected: selectedAddress && selectedAddress.id === item.id }"
								@click="selectAddress(item)"
							>
								<view class="address-radio">
									<view class="radio-inner" v-if="selectedAddress && selectedAddress.id === item.id"></view>
								</view>
								<view class="address-info">
									<view class="address-user">
										<text class="address-name">{{ item.realName }}</text>
										<text class="address-phone">{{ item.phone }}</text>
									</view>
									<text class="address-detail">{{ formatAddress(item) }}</text>
								</view>
							</view>
						</view>
					</view>
					<view class="buy-divider"></view>
					<view class="buy-total">
						<text class="total-label">合计：</text>
						<text class="total-price">¥{{(product.productPrice || 0) * cartNum}}</text>
					</view>
				</view>
				<view class="buy-footer">
					<view class="btn-submit" @click="submitBuy">提交订单</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { api } from '@/utils/config.js'
	import { get, formatImage, getList } from '@/utils/request.js'
	import { addToCart, buyNow } from '@/denglu/authApi.js'
	import auth from '@/denglu/auth.js'

	export default {
		data() {
			return {
				productId: null,
				product: {},
				bannerList: [],
				cartNum: 1,
				adding: false,
				showBuyModal: false,
				addressList: [],
				selectedAddress: null,
				replyList: []
			}
		},
		onLoad(options) {
			this.initProduct(options)
		},
		onShow() {
			const currentProductId = this.getCurrentProductId()
			if (currentProductId && String(currentProductId) !== String(this.productId)) {
				this.initProduct({ productId: currentProductId })
			} else if (this.productId) {
				this.loadReplyList()
			}
			if (this.showBuyModal) {
				this.loadAddressList()
			}
		},
		methods: {
			getCurrentProductId() {
				// #ifdef H5
				try {
					const hash = window.location.hash || ''
					const queryIndex = hash.indexOf('?')
					if (queryIndex !== -1) {
						const params = new URLSearchParams(hash.substring(queryIndex + 1))
						const id = params.get('productId')
						if (id) return id
					}
				} catch (e) {}
				// #endif
				const pages = getCurrentPages()
				if (pages.length > 0) {
					const options = pages[pages.length - 1].options || {}
					if (options.productId) return options.productId
				}
				return this.productId
			},
			initProduct(options) {
				const productId = options && options.productId
				if (!productId) return
				this.productId = productId
				this.product = {}
				this.replyList = []
				this.bannerList = []
				this.loadProductDetail()
				this.loadReplyList()
			},
			loadProductDetail() {
				get(`${api.productDetail}/${this.productId}`).then(res => {
					const data = res.data || {}
					this.product = data
					// 构建轮播图列表，主图放第一个
					const images = []
					if (data.productImage) {
						images.push(formatImage(data.productImage))
					}
					// 如果有更多图片可以在这里添加
					if (images.length === 0) {
						images.push('/static/image/p1.png')
					}
					this.bannerList = images
				}).catch(err => {
					console.error('获取商品详情失败', err)
					uni.showToast({ title: '加载失败', icon: 'none' })
				})
			},
			goReplyList() {
				if (!this.productId) return
				const name = this.product.productName ? encodeURIComponent(this.product.productName) : ''
				const url = name
					? `/pages/reply/reply?productId=${this.productId}&productName=${name}`
					: `/pages/reply/reply?productId=${this.productId}`
				uni.navigateTo({ url })
			},
			getCurrentUserId() {
				const localUser = auth.getUserInfo()
				return localUser && localUser.userId ? localUser.userId : null
			},
			async addToCartAction() {
				if (this.adding) return
				if (!auth.isLoggedIn()) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/denglu/index' })
					}, 800)
					return
				}
				const localUser = auth.getUserInfo()
				const userId = localUser && localUser.userId ? localUser.userId : null
				console.log('[加入购物车] 当前登录用户信息:', localUser)
				if (!userId) {
					uni.showToast({ title: '用户信息缺失，请重新登录', icon: 'none' })
					return
				}
				if (!this.product || !this.product.productId) {
					uni.showToast({ title: '商品信息异常', icon: 'none' })
					return
				}
				this.adding = true
				uni.showLoading({ title: '加入中...' })
				try {
					console.log('[加入购物车] 请求参数:', { userId, productId: this.product.productId, cartNum: this.cartNum })
					const res = await addToCart(userId, this.product.productId, this.cartNum, '')
					console.log('[加入购物车] 响应:', res)
					uni.hideLoading()
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch (err) {
					uni.hideLoading()
					console.error('[加入购物车] 失败:', err)
					uni.showToast({ title: (err && err.message) || '加入失败', icon: 'none' })
				} finally {
					this.adding = false
				}
			},
			addToCart() {
				this.addToCartAction()
			},
			buyNow() {
				if (!auth.isLoggedIn()) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/denglu/index' })
					}, 800)
					return
				}
				this.loadAddressList()
				this.showBuyModal = true
			},
			loadAddressList() {
				if (!auth.isLoggedIn()) {
					return
				}
				getList(api.addressList, {
					pageNum: 1,
					pageSize: 20
				}).then(rows => {
					console.log('loadAddressList rows:', rows)
					this.addressList = rows || []
					if (this.addressList.length > 0 && !this.selectedAddress) {
						this.selectedAddress = this.addressList[0]
					}
				}).catch(err => {
					console.error('loadAddressList error:', err)
					this.addressList = []
					uni.showToast({ title: err.msg || err.message || '加载地址失败', icon: 'none' })
				})
			},
			formatAddress(item) {
				return [item.province, item.city, item.district, item.detail].filter(Boolean).join('')
			},
			selectAddress(item) {
				this.selectedAddress = item
			},
			goAddAddress() {
				uni.navigateTo({ url: '/pages/addressPage/addressEdit' })
			},
			async submitBuy() {
				if (!auth.isLoggedIn()) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/denglu/index' })
					}, 800)
					return
				}
				if (!this.selectedAddress) {
					uni.showToast({ title: '请选择收货地址', icon: 'none' })
					return
				}
				if (!this.product || !this.product.productId) {
					uni.showToast({ title: '商品信息异常', icon: 'none' })
					return
				}
				const localUser = auth.getUserInfo()
				const userId = localUser && localUser.userId ? localUser.userId : null
				if (!userId) {
					uni.showToast({ title: '用户信息缺失', icon: 'none' })
					return
				}
				uni.showLoading({ title: '提交中...' })
				try {
					const res = await buyNow(
						userId,
						this.product.productId,
						this.product.productName,
						this.product.productPrice,
						this.product.productImage,
						this.cartNum,
						this.selectedAddress.realName,
						this.selectedAddress.phone,
						this.formatAddress(this.selectedAddress)
					)
					uni.hideLoading()
					if (res.code === 200) {
						uni.showToast({ title: '下单成功', icon: 'success' })
						this.showBuyModal = false
						this.selectedAddress = null
						setTimeout(() => {
							uni.navigateTo({ url: '/pages/orderPage/orderPage' })
						}, 1500)
					}
				} catch (err) {
					uni.hideLoading()
					uni.showToast({ title: (err && err.message) || '下单失败', icon: 'none' })
				}
			},
			loadReplyList() {
				if (!this.productId) return
				const pid = parseInt(this.productId, 10)
				if (!pid) return
				const requestProductId = this.productId
				getList(api.replyList, {
					productId: pid,
					pageNum: 1,
					pageSize: 20
				}).then(rows => {
					if (String(requestProductId) !== String(this.productId)) return
					this.replyList = (rows || []).filter(item => {
						if (item.productId == null || item.productId === '') return true
						return Number(item.productId) === pid
					})
				}).catch(err => {
					console.error('加载评价失败', err)
					this.replyList = []
				})
			},
			getAvatarText(userId) {
				return String(userId || 'U').slice(-1)
			},
			formatImages(images) {
				if (!images) return []
				return images.split(',').filter(Boolean)
			},
			previewImage(images, index) {
				const urls = images.map(img => this.formatImage(img))
				uni.previewImage({
					urls: urls,
					current: urls[index]
				})
			},
			getScoreText(score) {
				if (!score) return ''
				if (score >= 5) return '非常好'
				if (score >= 4) return '很好'
				if (score >= 3) return '一般'
				if (score >= 2) return '较差'
				return '很差'
			},
			formatTime(time) {
				if (!time) return ''
				return time.replace('T', ' ').substring(0, 19)
			}
		}
	}
</script>

<style>
	.product-detail-page {
		background: #f5f5f5;
		padding-bottom: 120rpx;
	}

	/* 轮播图 */
	.swiper-box {
		width: 100%;
		height: 750rpx;
		background: #fff;
	}

	.swiper {
		width: 100%;
		height: 750rpx;
	}

	.banner-image {
		width: 100%;
		height: 750rpx;
	}

	/* 价格区域 */
	.price-section {
		background: linear-gradient(135deg, #ff4d4f, #f5222d);
		padding: 30rpx;
		color: #fff;
	}

	.price-row {
		display: flex;
		align-items: baseline;
	}

	.current-price {
		font-size: 48rpx;
		font-weight: bold;
	}

	.original-price {
		font-size: 28rpx;
		text-decoration: line-through;
		margin-left: 20rpx;
		opacity: 0.8;
	}

	.sales-row {
		display: flex;
		margin-top: 15rpx;
		font-size: 24rpx;
		opacity: 0.9;
	}

	.sales-text {
		margin-right: 30rpx;
	}

	/* 信息卡片 */
	.info-card {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.product-name {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
		line-height: 1.5;
	}

	.product-desc {
		font-size: 26rpx;
		color: #666;
		margin-top: 15rpx;
		line-height: 1.5;
	}

	.tag-list {
		display: flex;
		margin-top: 20rpx;
		flex-wrap: wrap;
	}

	.tag {
		background: #fff2f0;
		color: #ff4d4f;
		font-size: 22rpx;
		padding: 6rpx 16rpx;
		border-radius: 8rpx;
		margin-right: 15rpx;
		margin-bottom: 10rpx;
	}

	/* 用户评价卡片 */
	.review-card {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.review-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		border-bottom: 1rpx solid #f0f0f0;
		padding-bottom: 15rpx;
	}

	.review-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
	}

	.review-count {
		font-size: 26rpx;
		color: #999;
	}

	.review-list {
		padding-top: 10rpx;
	}

	.review-item {
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f5f5f5;
	}

	.review-item:last-child {
		border-bottom: none;
	}

	.review-user {
		display: flex;
		align-items: center;
		margin-bottom: 15rpx;
	}

	.avatar {
		width: 60rpx;
		height: 60rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #ff6b35, #ff8c42);
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 15rpx;
	}

	.avatar-text {
		font-size: 28rpx;
		color: #fff;
		font-weight: bold;
	}

	.user-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.user-name {
		font-size: 28rpx;
		color: #333;
		font-weight: 500;
	}

	.review-time {
		font-size: 24rpx;
		color: #999;
		margin-top: 4rpx;
	}

	.review-score {
		display: flex;
		margin-bottom: 15rpx;
	}

	.review-score .star {
		font-size: 32rpx;
		color: #ddd;
		margin-right: 4rpx;
	}

	.review-score .star.active {
		color: #ffd700;
	}

	.review-content {
		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
		margin-bottom: 15rpx;
		display: block;
	}

	.review-images {
		display: flex;
		flex-wrap: wrap;
		gap: 15rpx;
		margin-bottom: 15rpx;
	}

	.review-image {
		width: 180rpx;
		height: 180rpx;
		border-radius: 8rpx;
	}

	.review-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 15rpx;
	}

	.review-tag {
		background: #fff2f0;
		padding: 8rpx 16rpx;
		border-radius: 6rpx;
	}

	.review-tag text {
		font-size: 22rpx;
		color: #ff6b35;
	}

	.empty-review {
		text-align: center;
		padding: 40rpx 0;
		color: #999;
		font-size: 28rpx;
	}

	/* 规格卡片 */
	.spec-card {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.spec-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 20rpx;
		border-left: 6rpx solid #ff4d4f;
		padding-left: 15rpx;
	}

	.spec-list {
		border-top: 1rpx solid #eee;
	}

	.spec-item {
		display: flex;
		justify-content: space-between;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
		font-size: 28rpx;
	}

	.spec-label {
		color: #999;
	}

	.spec-value {
		color: #333;
	}

	/* 详情卡片 */
	.detail-card {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.detail-title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 20rpx;
		border-left: 6rpx solid #ff4d4f;
		padding-left: 15rpx;
	}

	.detail-content {
		text-align: center;
	}

	.detail-image {
		width: 100%;
	}

	.detail-text {
		padding: 60rpx 0;
		color: #999;
		font-size: 28rpx;
	}

	/* 底部操作栏 */
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		width: 100%;
		height: 100rpx;
		background: #fff;
		border-top: 1rpx solid #eee;
		display: flex;
		align-items: center;
		padding-bottom: constant(safe-area-inset-bottom);
		padding-bottom: env(safe-area-inset-bottom);
	}

	.icon-btns {
		display: flex;
		width: 200rpx;
		justify-content: space-around;
	}

	.icon-btn {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.icon-btn image {
		width: 40rpx;
		height: 40rpx;
	}

	.icon-btn text {
		font-size: 20rpx;
		color: #666;
		margin-top: 4rpx;
	}

	.action-btns {
		flex: 1;
		display: flex;
		padding-right: 20rpx;
	}

	.btn-cart {
		flex: 1;
		background: #ffa940;
		color: #fff;
		text-align: center;
		line-height: 80rpx;
		border-radius: 40rpx 0 0 40rpx;
		font-size: 28rpx;
	}

	.btn-buy {
		flex: 1;
		background: #ff4d4f;
		color: #fff;
		text-align: center;
		line-height: 80rpx;
		border-radius: 0 40rpx 40rpx 0;
		font-size: 28rpx;
	}

	/* 购买弹窗 */
	.buy-modal {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.6);
		z-index: 1000;
		display: flex;
		align-items: flex-end;
	}

	.buy-content {
		width: 100%;
		background: #fff;
		border-radius: 20rpx 20rpx 0 0;
		max-height: 80vh;
		overflow-y: auto;
	}

	.buy-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 30rpx;
		border-bottom: 1rpx solid #eee;
	}

	.buy-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}

	.buy-close {
		font-size: 48rpx;
		color: #999;
		line-height: 1;
	}

	.buy-body {
		padding: 30rpx;
	}

	.buy-product {
		display: flex;
		margin-bottom: 20rpx;
	}

	.buy-product-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 10rpx;
		background: #f5f5f5;
		flex-shrink: 0;
	}

	.buy-product-info {
		flex: 1;
		margin-left: 20rpx;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.buy-product-name {
		font-size: 28rpx;
		color: #333;
		line-height: 1.4;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}

	.buy-product-price {
		font-size: 32rpx;
		color: #ff4d4f;
		font-weight: bold;
	}

	.buy-product-quantity {
		display: flex;
		align-items: center;
		font-size: 26rpx;
		color: #666;
	}

	.quantity-control {
		display: flex;
		align-items: center;
		margin-left: 10rpx;
		background: #f5f5f5;
		border-radius: 8rpx;
	}

	.quantity-btn {
		width: 60rpx;
		height: 48rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 32rpx;
		color: #333;
	}

	.quantity-num {
		min-width: 60rpx;
		text-align: center;
		font-size: 28rpx;
		color: #333;
	}

	.buy-divider {
		height: 20rpx;
		background: #f5f5f5;
		margin: 0 -30rpx;
	}

	.buy-form {
		padding: 20rpx 0;
	}

	.form-item {
		margin-bottom: 20rpx;
	}

	.form-label {
		font-size: 26rpx;
		color: #666;
		margin-bottom: 10rpx;
		display: block;
	}

	.form-input {
		width: 100%;
		height: 80rpx;
		background: #f9f9f9;
		border-radius: 8rpx;
		padding: 0 20rpx;
		font-size: 28rpx;
		color: #333;
		box-sizing: border-box;
	}

	.form-textarea {
		width: 100%;
		height: 160rpx;
		background: #f9f9f9;
		border-radius: 8rpx;
		padding: 20rpx;
		font-size: 28rpx;
		color: #333;
		box-sizing: border-box;
	}

	.buy-address-section {
		padding: 10rpx 0;
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: bold;
		color: #333;
	}

	.section-add {
		font-size: 26rpx;
		color: #ff4d4f;
	}

	.address-card {
		display: flex;
		align-items: flex-start;
		padding: 20rpx;
		background: #f9f9f9;
		border-radius: 10rpx;
		border: 2rpx solid transparent;
		margin-bottom: 15rpx;
		transition: all 0.3s;
	}

	.address-card.selected {
		background: #fff;
		border-color: #ff4d4f;
	}

	.address-radio {
		width: 36rpx;
		height: 36rpx;
		border: 2rpx solid #ddd;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 20rpx;
		flex-shrink: 0;
		margin-top: 2rpx;
	}

	.address-card.selected .address-radio {
		border-color: #ff4d4f;
	}

	.radio-inner {
		width: 20rpx;
		height: 20rpx;
		background: #ff4d4f;
		border-radius: 50%;
	}

	.address-info {
		flex: 1;
	}

	.address-user {
		display: flex;
		align-items: center;
		margin-bottom: 10rpx;
	}

	.address-name {
		font-size: 28rpx;
		font-weight: bold;
		color: #333;
		margin-right: 20rpx;
	}

	.address-phone {
		font-size: 26rpx;
		color: #666;
	}

	.address-detail {
		font-size: 26rpx;
		color: #666;
		line-height: 1.5;
	}

	.no-address-tip {
		text-align: center;
		padding: 40rpx;
		color: #999;
		font-size: 28rpx;
		background: #f9f9f9;
		border-radius: 10rpx;
		margin-bottom: 15rpx;
	}

	.address-list {
		max-height: 400rpx;
		overflow-y: auto;
	}

	.buy-total {
		display: flex;
		justify-content: flex-end;
		align-items: center;
		padding: 20rpx 0;
	}

	.total-label {
		font-size: 28rpx;
		color: #666;
	}

	.total-price {
		font-size: 36rpx;
		color: #ff4d4f;
		font-weight: bold;
		margin-left: 10rpx;
	}

	.buy-footer {
		padding: 20rpx 30rpx;
		padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
		border-top: 1rpx solid #eee;
	}

	.btn-submit {
		background: linear-gradient(135deg, #ff4d4f, #f5222d);
		color: #fff;
		text-align: center;
		line-height: 88rpx;
		border-radius: 44rpx;
		font-size: 32rpx;
		font-weight: bold;
	}
</style>