<template>
	<view class="detail-page">
		<view class="status"></view>
		<view class="header">
			<view class="back-btn" @tap="goBack">
				<text class="cuIcon-back"></text>
			</view>
			<text class="title">地址详情</text>
			<view class="placeholder"></view>
		</view>

		<view class="detail-card" v-if="address.id">
			<view class="detail-item">
				<text class="label">收货人</text>
				<text class="value">{{ address.realName || '-' }}</text>
			</view>
			<view class="detail-item">
				<text class="label">手机号码</text>
				<text class="value">{{ address.phone || '-' }}</text>
			</view>
			<view class="detail-item">
				<text class="label">所在地区</text>
				<text class="value">{{ formatRegion }}</text>
			</view>
			<view class="detail-item">
				<text class="label">详细地址</text>
				<text class="value">{{ address.detail || '-' }}</text>
			</view>
			<view class="detail-item" v-if="address.postCode">
				<text class="label">邮编</text>
				<text class="value">{{ address.postCode }}</text>
			</view>
			<view class="detail-item" v-if="address.longitude && address.latitude">
				<text class="label">经纬度</text>
				<text class="value">{{ address.longitude }}, {{ address.latitude }}</text>
			</view>
			<view class="detail-item">
				<text class="label">是否默认</text>
				<text class="value" :class="{ 'default-tag': address.isDefault == 1 }">
					{{ address.isDefault == 1 ? '默认地址' : '非默认' }}
				</text>
			</view>
			<view class="detail-item">
				<text class="label">创建时间</text>
				<text class="value">{{ address.createTime || '-' }}</text>
			</view>
		</view>

		<view class="action-bar safe-bottom">
			<view class="action-btn edit" @tap="goEdit">编辑地址</view>
			<view class="action-btn delete" @tap="goDelete">删除地址</view>
		</view>
	</view>
</template>

<script>
import { api } from '@/utils/config.js'
import { get, del } from '@/utils/request.js'

export default {
	data() {
		return {
			address: {}
		}
	},
	computed: {
		formatRegion() {
			const parts = [this.address.province, this.address.city, this.address.district].filter(Boolean)
			return parts.length ? parts.join(' ') : '-'
		}
	},
	onLoad(options) {
		if (options && options.id) {
			this.loadDetail(options.id)
		}
	},
	methods: {
		goBack() {
			uni.navigateBack({ delta: 1 })
		},
		loadDetail(id) {
			get(api.addressSave + '/' + id).then(res => {
				this.address = res.data || {}
			}).catch(err => {
				uni.showToast({ title: err.msg || '加载失败', icon: 'none' })
			})
		},
		goEdit() {
			const data = encodeURIComponent(JSON.stringify(this.address))
			uni.navigateTo({ url: '/pages/addressPage/addressEdit?data=' + data })
		},
		goDelete() {
			uni.showModal({
				title: '提示',
				content: '确定要删除该地址吗？',
				success: (res) => {
					if (res.confirm) {
						del(api.addressSave + '/' + this.address.id).then(() => {
							uni.showToast({ title: '删除成功', icon: 'success' })
							setTimeout(() => {
								uni.navigateBack({ delta: 1 })
							}, 800)
						}).catch(err => {
							uni.showToast({ title: err.msg || '删除失败', icon: 'none' })
						})
					}
				}
			})
		}
	}
}
</script>

<style lang="less" scoped>
.detail-page {
	min-height: 100vh;
	background: #f5f5f5;
}
.status {
	height: var(--status-bar-height);
	background: #fff;
}
.header {
	height: 88rpx;
	background: #fff;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 24rpx;
	border-bottom: 1rpx solid #eee;
}
.back-btn {
	min-width: 80rpx;
	font-size: 36rpx;
	color: #333;
}
.title {
	font-size: 34rpx;
	font-weight: 600;
}
.placeholder {
	min-width: 80rpx;
}
.detail-card {
	background: #fff;
	margin: 20rpx;
	border-radius: 16rpx;
	padding: 0 24rpx;
}
.detail-item {
	display: flex;
	align-items: flex-start;
	padding: 28rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}
.detail-item:last-child {
	border-bottom: none;
}
.label {
	width: 160rpx;
	font-size: 28rpx;
	color: #999;
	flex-shrink: 0;
}
.value {
	flex: 1;
	font-size: 30rpx;
	color: #333;
	word-break: break-all;
}
.default-tag {
	color: #07c160;
}
.action-bar {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	display: flex;
	gap: 20rpx;
	padding: 24rpx 30rpx;
	background: #fff;
	border-top: 1rpx solid #eee;
}
.safe-bottom {
	padding-bottom: calc(24rpx + constant(safe-area-inset-bottom));
	padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
}
.action-btn {
	flex: 1;
	height: 80rpx;
	line-height: 80rpx;
	text-align: center;
	border-radius: 40rpx;
	font-size: 30rpx;
}
.edit {
	background: #f5f5f5;
	color: #333;
}
.delete {
	background: #fff0f0;
	color: #ff4d4f;
}
</style>
