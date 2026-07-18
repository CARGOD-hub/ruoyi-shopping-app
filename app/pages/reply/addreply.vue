<template>
	<view class="page">
		<view class="header">
			<text class="header-title">写评价</text>
			<text class="publish-btn" @click="submitReply">发布</text>
		</view>
		
		<view class="task-bar">
			<text class="task-icon">🎁</text>
			<text class="task-text">写30字+3图，得100京豆+6元东券</text>
			<text class="arrow">›</text>
		</view>
		
		<view class="ask-section">
			<view class="ask-header">
				<text class="ask-title">大家想知道</text>
				<view class="ask-more">
					<text class="more-text">换一批</text>
					<text class="more-icon">↻</text>
				</view>
			</view>
			<view class="ask-content">
				<text class="ask-dot">·</text>
				<text class="ask-question">蚝汁多多？配料干净吗？</text>
			</view>
		</view>
		
		<view class="comment-section">
			<view class="voice-input">
				<text class="voice-icon">🎤</text>
				<text class="voice-text">语音评</text>
			</view>
			<view class="input-area">
				<textarea 
					v-model="replyData.comment" 
					class="comment-input" 
					placeholder="分享真实使用感受，帮助更多人选购~"
					:auto-height="true"
					@input="onInput"
				/>
			</view>
			<text class="word-count">{{ replyData.comment.length }}/500</text>
		</view>
		
		<view class="image-section">
			<view class="image-list">
				<view 
					v-for="(img, index) in selectedImages" 
					:key="index" 
					class="image-item"
				>
					<image :src="img" class="image-preview" mode="aspectFill" />
					<view class="delete-btn" @click="removeImage(index)">
						<text class="delete-icon">×</text>
					</view>
				</view>
				<view 
					class="image-add" 
					v-if="selectedImages.length < 9"
					@click="chooseImage"
				>
					<text class="add-icon">+</text>
					<text class="add-text">视频/图</text>
				</view>
			</view>
		</view>
		
		<view class="score-section">
			<view class="score-header">
				<text class="score-title">商品评价</text>
				<text class="score-value">{{ getScoreText(replyData.productScore) }}</text>
			</view>
			<view class="stars">
				<text 
					v-for="i in 5" 
					:key="'p'+i" 
					class="star" 
					:class="{ active: i <= replyData.productScore }"
					@click="setScore('productScore', i)"
				>★</text>
			</view>
		</view>
		
		<view class="multi-score-section">
			<view class="score-row" v-for="(item, index) in scoreItems" :key="index">
				<text class="score-label">{{ item.label }}</text>
				<view class="stars-row">
					<text 
						v-for="i in 5" 
						:key="item.key+i" 
						class="star" 
						:class="{ active: i <= replyData[item.key] }"
						@click="setScore(item.key, i)"
					>★</text>
				</view>
				<text class="score-text">{{ getScoreText(replyData[item.key]) }}</text>
			</view>
		</view>
		
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">商品ID</text>
				<input 
					v-model="replyData.productId" 
					class="form-input" 
					placeholder="请输入商品ID"
					type="number"
				/>
			</view>
			<view class="form-item">
				<text class="form-label">用户ID</text>
				<input 
					v-model="replyData.userId" 
					class="form-input" 
					placeholder="请输入用户ID"
					type="number"
				/>
			</view>
			<view class="form-item">
				<text class="form-label">商品规格</text>
				<input 
					v-model="replyData.sku" 
					class="form-input" 
					placeholder="请输入商品规格"
				/>
			</view>
		</view>
		
		<view class="bottom-space"></view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				replyData: {
					id: null,
					productId: "",
					userId: "",
					productScore: 5,
					serviceScore: 5,
					conformityScore: 5,
					serviceAttitudeScore: 5,
					deliverySpeedScore: 5,
					comment: "",
					images: "",
					sku: ""
				},
				selectedImages: [],
				scoreItems: [
					{ label: '商品评价', key: 'productScore' },
					{ label: '商品符合度', key: 'conformityScore' },
					{ label: '店家服务态度', key: 'serviceAttitudeScore' },
					{ label: '快递配送速度', key: 'deliverySpeedScore' }
				]
			}
		},
		onLoad(options) {
			if (options && options.productId) {
				this.replyData.productId = options.productId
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
			setScore(key, value) {
				this.replyData[key] = value
			},
			onInput() {
				if (this.replyData.comment.length > 500) {
					this.replyData.comment = this.replyData.comment.slice(0, 500)
				}
			},
			chooseImage() {
				uni.chooseImage({
					count: 9 - this.selectedImages.length,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						this.selectedImages = [...this.selectedImages, ...res.tempFilePaths]
					}
				})
			},
			removeImage(index) {
				this.selectedImages.splice(index, 1)
			},
			submitReply() {
				if (!this.replyData.productId) {
					uni.showToast({ title: '请输入商品ID', icon: 'none' })
					return
				}
				if (!this.replyData.userId) {
					uni.showToast({ title: '请输入用户ID', icon: 'none' })
					return
				}
				if (!this.replyData.comment || this.replyData.comment.length < 10) {
					uni.showToast({ title: '评价内容至少10字', icon: 'none' })
					return
				}
				
				const data = { ...this.replyData }
				data.images = this.selectedImages.join(',')
				
				uni.request({
					url: "http://localhost/dev-api/app/mall/reply",
					method: "POST",
					data: data,
					success: (res) => {
						uni.showToast({ title: '评价成功', icon: 'success' })
						setTimeout(() => {
							uni.navigateBack()
						}, 1500)
					},
					fail: (err) => {
						uni.showToast({ title: '评价失败', icon: 'none' })
						console.error(err)
					}
				})
			}
		}
	}
</script>

<style>
.page {
	background: #f5f5f5;
	min-height: 100vh;
	padding-bottom: 180rpx;
}

.header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	background: #fff;
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-title {
	font-size: 34rpx;
	font-weight: bold;
	color: #333;
}

.publish-btn {
	font-size: 30rpx;
	color: #ff6b35;
	font-weight: bold;
}

.task-bar {
	display: flex;
	align-items: center;
	padding: 20rpx 30rpx;
	background: linear-gradient(90deg, #fff9f5, #fff);
	margin: 16rpx;
	border-radius: 12rpx;
}

.task-icon {
	font-size: 32rpx;
	margin-right: 12rpx;
}

.task-text {
	flex: 1;
	font-size: 26rpx;
	color: #ff6b35;
}

.arrow {
	font-size: 32rpx;
	color: #ccc;
}

.ask-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.ask-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16rpx;
}

.ask-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.ask-more {
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.more-text {
	font-size: 24rpx;
	color: #999;
}

.more-icon {
	font-size: 24rpx;
	color: #999;
}

.ask-content {
	display: flex;
	align-items: center;
}

.ask-dot {
	color: #ff6b35;
	margin-right: 8rpx;
}

.ask-question {
	font-size: 26rpx;
	color: #666;
}

.comment-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.voice-input {
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 16rpx 20rpx;
	background: #f8f8f8;
	border-radius: 24rpx;
	width: fit-content;
	margin-bottom: 16rpx;
}

.voice-icon {
	font-size: 28rpx;
}

.voice-text {
	font-size: 26rpx;
	color: #666;
}

.comment-input {
	width: 100%;
	min-height: 200rpx;
	font-size: 30rpx;
	color: #333;
	line-height: 1.6;
}

.word-count {
	font-size: 24rpx;
	color: #999;
	text-align: right;
}

.image-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.image-list {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.image-item {
	position: relative;
	width: 180rpx;
	height: 180rpx;
}

.image-preview {
	width: 100%;
	height: 100%;
	border-radius: 8rpx;
}

.delete-btn {
	position: absolute;
	top: -12rpx;
	right: -12rpx;
	width: 40rpx;
	height: 40rpx;
	background: #ff4d4f;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.delete-icon {
	font-size: 32rpx;
	color: #fff;
	line-height: 1;
}

.image-add {
	width: 180rpx;
	height: 180rpx;
	border: 2rpx dashed #ddd;
	border-radius: 8rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}

.add-icon {
	font-size: 48rpx;
	color: #ddd;
}

.add-text {
	font-size: 24rpx;
	color: #999;
}

.score-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.score-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16rpx;
}

.score-title {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
}

.score-value {
	font-size: 28rpx;
	color: #ff6b35;
	font-weight: bold;
}

.stars {
	display: flex;
	gap: 16rpx;
}

.star {
	font-size: 48rpx;
	color: #ddd;
}

.star.active {
	color: #ffd700;
}

.multi-score-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.score-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 16rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}

.score-row:last-child {
	border-bottom: none;
}

.score-label {
	font-size: 28rpx;
	color: #666;
	width: 200rpx;
}

.stars-row {
	display: flex;
	gap: 8rpx;
}

.stars-row .star {
	font-size: 36rpx;
}

.score-text {
	font-size: 26rpx;
	color: #ff6b35;
	width: 100rpx;
	text-align: right;
}

.form-section {
	background: #fff;
	margin: 0 16rpx 16rpx;
	padding: 24rpx 30rpx;
	border-radius: 12rpx;
}

.form-item {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}

.form-item:last-child {
	border-bottom: none;
}

.form-label {
	font-size: 28rpx;
	color: #666;
	width: 120rpx;
}

.form-input {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	text-align: right;
}

.bottom-space {
	height: 60rpx;
}
</style>