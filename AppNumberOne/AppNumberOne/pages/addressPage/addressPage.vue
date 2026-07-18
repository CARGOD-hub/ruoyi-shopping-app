<template>
	<view class="address-page">
		<view class="status"></view>
		<view class="header">
			<view class="back-btn" @tap="goBack">
				<text class="cuIcon-back"></text>
			</view>
			<text class="title">我的地址</text>
			<view class="add-btn" @tap="goAdd">
				<text class="cuIcon-add"></text>
			</view>
		</view>
		<scroll-view class="address-list" scroll-y>
			<view
				v-for="item in addressList"
				:key="item.id"
				class="address-card"
				@tap="goDetail(item)"
			>
				<view class="address-content">
					<view class="address-line">{{ formatAddress(item) }}</view>
					<view class="user-line">
						<text class="name">{{ item.realName }}</text>
						<text class="phone">{{ item.phone }}</text>
					</view>
				</view>
				<view class="copy-btn" @tap.stop="copyAddress(item)">
					<text class="cuIcon-copy"></text>
				</view>
			</view>
			<view v-if="addressList.length === 0 && !loading" class="empty">
				<text>暂无收货地址，点击右上角添加</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
import { api } from '@/utils/config.js'
import { getList } from '@/utils/request.js'
const auth = require('../../denglu/auth.js')

export default {
	data() {
		return {
			addressList: [],
			loading: true
		}
	},
	onShow() {
		this.loadAddressList()
	},
	methods: {
		goBack() {
			uni.navigateBack({ delta: 1 })
		},
		goAdd() {
			uni.navigateTo({ url: '/pages/addressPage/addressEdit' })
		},
		goDetail(item) {
			uni.navigateTo({ url: '/pages/addressPage/addressDetail?id=' + item.id })
		},
		goEdit(item) {
			const data = encodeURIComponent(JSON.stringify(item))
			uni.navigateTo({ url: '/pages/addressPage/addressEdit?data=' + data })
		},
		formatAddress(item) {
			return [item.province, item.city, item.district, item.detail].filter(Boolean).join('')
		},
		copyAddress(item) {
			const text = this.formatAddress(item) + ' ' + item.realName + ' ' + item.phone
			uni.setClipboardData({
				data: text,
				success: () => {
					uni.showToast({ title: '已复制', icon: 'none' })
				}
			})
		},
		loadAddressList() {
			if (!auth.isLoggedIn()) {
				this.addressList = []
				this.loading = false
				uni.showToast({ title: '请先登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/denglu/index' })
				}, 1000)
				return
			}
			this.loading = true
			getList(api.addressList, {
				pageNum: 1,
				pageSize: 20
			}).then(rows => {
				this.addressList = rows || []
				this.loading = false
			}).catch(err => {
				this.addressList = []
				this.loading = false
				if (err.code === 401 || (err.msg && err.msg.indexOf('认证') !== -1)) {
					auth.logout()
					uni.showToast({ title: '登录已失效，请重新登录', icon: 'none' })
					setTimeout(() => {
						uni.navigateTo({ url: '/denglu/index' })
					}, 1000)
				} else {
					uni.showToast({ title: err.msg || '加载失败', icon: 'none' })
				}
			})
		}
	}
}
</script>

<style lang="less" scoped>
.address-page {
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
.add-btn {
	min-width: 80rpx;
	text-align: right;
	font-size: 40rpx;
	color: #333;
}
.address-list {
	height: calc(100vh - 88rpx - var(--status-bar-height));
}
.address-card {
	background: #fff;
	padding: 32rpx 24rpx;
	border-bottom: 1rpx solid #f0f0f0;
	display: flex;
	align-items: center;
}
.address-content {
	flex: 1;
	padding-right: 20rpx;
}
.address-line {
	font-size: 30rpx;
	color: #333;
	line-height: 1.6;
	margin-bottom: 12rpx;
}
.user-line {
	font-size: 28rpx;
	color: #666;
}
.name {
	margin-right: 20rpx;
}
.copy-btn {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	color: #999;
	font-size: 36rpx;
}
.empty {
	text-align: center;
	padding: 120rpx 40rpx;
	color: #999;
	font-size: 28rpx;
}
</style>
