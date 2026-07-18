<template>
	<view class="page">
		<view class="header">
			<text class="title">商品评价</text>
			<text class="count">{{ replyData.length }}条</text>
		</view>
		
		<view class="filter-bar">
			<view class="filter-item" :class="{ active: currentFilter === 'all' }" @click="setFilter('all')">全部</view>
			<view class="filter-item" :class="{ active: currentFilter === 'good' }" @click="setFilter('good')">好评</view>
			<view class="filter-item" :class="{ active: currentFilter === 'bad' }" @click="setFilter('bad')">差评</view>
		</view>
		
		<view class="reply-list">
			<view class="reply-card" v-for="(item, index) in filteredReplyData" :key="item.id">
				<view class="reply-header">
					<view class="user-info">
						<view class="avatar">
							<text class="avatar-text">用</text>
						</view>
						<view class="user-detail">
							<text class="user-name">用户{{ item.userId || '1' }}</text>
							<text class="reply-time">{{ item.createTime }}</text>
						</view>
					</view>
					<view class="sku-info" v-if="item.sku">
						{{ item.sku }}
					</view>
				</view>
				
				<view class="score-section">
					<view class="score-row" v-if="item.productScore">
						<text class="score-label">商品评价：</text>
						<text v-for="i in 5" :key="'p'+i" class="star" :class="{ active: i <= item.productScore }">★</text>
						<text class="score-text">{{ getScoreText(item.productScore) }}</text>
					</view>
					<view class="score-row" v-if="item.conformityScore">
						<text class="score-label">商品符合度：</text>
						<text v-for="i in 5" :key="'c'+i" class="star" :class="{ active: i <= item.conformityScore }">★</text>
						<text class="score-text">{{ getScoreText(item.conformityScore) }}</text>
					</view>
					<view class="score-row" v-if="item.serviceAttitudeScore">
						<text class="score-label">店家服务态度：</text>
						<text v-for="i in 5" :key="'s'+i" class="star" :class="{ active: i <= item.serviceAttitudeScore }">★</text>
						<text class="score-text">{{ getScoreText(item.serviceAttitudeScore) }}</text>
					</view>
					<view class="score-row" v-if="item.deliverySpeedScore">
						<text class="score-label">快递配送速度：</text>
						<text v-for="i in 5" :key="'d'+i" class="star" :class="{ active: i <= item.deliverySpeedScore }">★</text>
						<text class="score-text">{{ getScoreText(item.deliverySpeedScore) }}</text>
					</view>
				</view>
				
				<view class="content-section">
					<text class="content">{{ item.comment || '暂无评价内容' }}</text>
				</view>
				
				<view class="image-section" v-if="item.images && item.images.length > 0">
					<image 
						v-for="(img, imgIndex) in getImageList(item.images)" 
						:key="imgIndex" 
						:src="formatImg(img)" 
						class="reply-image" 
						mode="aspectFill"
						@click="previewImage(imgIndex, getImageList(item.images))"
					/>
				</view>
				
				<view class="reply-footer">
					<view class="useful-btn" @click="toggleUseful(item)">
						<text class="useful-icon">👍</text>
						<text class="useful-text">{{ item.usefulCount || 0 }}有用</text>
					</view>
				</view>
			</view>
		</view>
		
		<view class="empty-state" v-if="filteredReplyData.length === 0">
			<text class="empty-icon">📝</text>
			<text class="empty-text">暂无评价</text>
		</view>
		
		<view class="add-reply-btn" @click="goAddReply">
			<text class="btn-text">写评价</text>
		</view>
	</view>
</template>

<script>
import { baseUrl, api, formatImage } from '../../utils/config.js'
import { get } from '../../utils/request.js'

export default {
	data() {
		return {
			replyData: [],
			currentFilter: 'all',
			productId: null,
			productName: ''
		}
	},
	onLoad(options) {
		this.productId = options.productId || null
		this.productName = options.productName ? decodeURIComponent(options.productName) : ''
		this.getData()
	},
	onShow() {
		this.getData()
	},
	computed: {
		filteredReplyData() {
			if (this.currentFilter === 'all') {
				return this.replyData
			} else if (this.currentFilter === 'good') {
				return this.replyData.filter(item => item.productScore >= 4)
			} else if (this.currentFilter === 'bad') {
				return this.replyData.filter(item => item.productScore <= 2)
			}
			return this.replyData
		}
	},
	methods: {
		getScoreText(score) {
			if (!score) return ''
			if (score >= 5) return '非常好'
			if (score >= 4) return '很好'
			if (score >= 3) return '一般'
			if (score >= 2) return '较差'
			return '很差'
		},
		getImageList(images) {
			if (!images) return []
			return images.split(',').filter(img => img.trim())
		},
		formatImg(url) {
			return formatImage(url)
		},
		setFilter(filter) {
			this.currentFilter = filter
		},
		goAddReply() {
			let url = '/pages/reply/addreply'
			if (this.productId) {
				url += `?productId=${this.productId}`
				if (this.productName) {
					url += `&productName=${encodeURIComponent(this.productName)}`
				}
			}
			uni.navigateTo({ url })
		},
		toggleUseful(item) {
			item.usefulCount = (item.usefulCount || 0) + 1
			uni.showToast({ title: '感谢反馈', icon: 'success' })
		},
		previewImage(index, images) {
			const fullImages = images.map(img => formatImage(img))
			uni.previewImage({
				current: fullImages[index],
				urls: fullImages
			})
		},
		getData() {
			const params = { pageNum: 1, pageSize: 100 }
			if (this.productId) {
				params.productId = parseInt(this.productId, 10)
			}
			get(api.replyList, params).then(res => {
				this.replyData = res.rows || []
			}).catch(err => {
				console.error(err)
			})
		}
	}
}
</script>

<style>
.page {
	padding-bottom: 120rpx;
	background: #f5f5f5;
	min-height: 100vh;
}

.header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	background: #fff;
}

.title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.count {
	font-size: 28rpx;
	color: #999;
}

.filter-bar {
	display: flex;
	background: #fff;
	padding: 0 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.filter-item {
	flex: 1;
	text-align: center;
	padding: 24rpx 0;
	font-size: 28rpx;
	color: #666;
	position: relative;
}

.filter-item.active {
	color: #ff6b35;
	font-weight: bold;
}

.filter-item.active::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: 48rpx;
	height: 4rpx;
	background: #ff6b35;
	border-radius: 2rpx;
}

.reply-list {
	padding: 20rpx;
}

.reply-card {
	background: #fff;
	border-radius: 16rpx;
	padding: 30rpx;
	margin-bottom: 20rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.reply-header {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	margin-bottom: 20rpx;
}

.user-info {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.avatar {
	width: 72rpx;
	height: 72rpx;
	background: linear-gradient(135deg, #ff6b35, #ff8f68);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.avatar-text {
	color: #fff;
	font-size: 28rpx;
	font-weight: bold;
}

.user-detail {
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.user-name {
	font-size: 30rpx;
	color: #333;
	font-weight: bold;
}

.reply-time {
	font-size: 24rpx;
	color: #999;
}

.sku-info {
	font-size: 24rpx;
	color: #666;
	background: #f8f8f8;
	padding: 8rpx 16rpx;
	border-radius: 8rpx;
}

.score-section {
	margin-bottom: 20rpx;
}

.score-row {
	display: flex;
	align-items: center;
	gap: 8rpx;
	margin-bottom: 10rpx;
}

.score-label {
	font-size: 26rpx;
	color: #666;
	width: 200rpx;
}

.star {
	font-size: 32rpx;
	color: #ddd;
}

.star.active {
	color: #ffd700;
}

.score-text {
	font-size: 26rpx;
	color: #ff6b35;
	margin-left: 8rpx;
}

.content-section {
	margin-bottom: 20rpx;
}

.content {
	font-size: 28rpx;
	color: #333;
	line-height: 1.6;
}

.image-section {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
	margin-bottom: 20rpx;
}

.reply-image {
	width: 180rpx;
	height: 180rpx;
	border-radius: 8rpx;
}

.reply-footer {
	display: flex;
	justify-content: flex-end;
	padding-top: 16rpx;
	border-top: 1rpx solid #f5f5f5;
}

.useful-btn {
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 12rpx 24rpx;
	background: #f8f8f8;
	border-radius: 24rpx;
}

.useful-icon {
	font-size: 28rpx;
}

.useful-text {
	font-size: 24rpx;
	color: #666;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 120rpx 0;
}

.empty-icon {
	font-size: 80rpx;
	margin-bottom: 20rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

.add-reply-btn {
	position: fixed;
	bottom: 120rpx;
	left: 30rpx;
	right: 30rpx;
	background: linear-gradient(135deg, #ff6b35, #ff8f68);
	padding: 28rpx;
	border-radius: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(255,107,53,0.3);
}

.btn-text {
	font-size: 32rpx;
	color: #fff;
	font-weight: bold;
}
</style>