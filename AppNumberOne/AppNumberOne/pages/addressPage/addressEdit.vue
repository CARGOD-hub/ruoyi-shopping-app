<template>
	<view class="edit-page">
		<view class="status"></view>
		<view class="header">
			<view class="back-btn" @tap="goBack">
				<text class="cuIcon-back"></text>
			</view>
			<text class="title">{{ isEdit ? '修改地址' : '新增地址' }}</text>
			<view class="placeholder"></view>
		</view>

		<view class="quick-actions">
			<view class="action-item" @tap="pickFromMap">
				<text class="cuIcon-locationfill action-icon"></text>
				<text>从地图选择</text>
			</view>
			<view class="action-item" @tap="pasteFromClipboard">
				<text class="cuIcon-copy action-icon"></text>
				<text>从剪切板识别</text>
			</view>
		</view>

		<view class="form-card">
			<view class="form-item" @tap="editRegion">
				<text class="label">地区</text>
				<view class="value-wrap">
					<text class="value" :class="{ placeholder: !regionText }">{{ regionText || '请选择省市区' }}</text>
					<text class="cuIcon-right arrow"></text>
				</view>
			</view>
			<view class="form-item">
				<text class="label">详细地址</text>
				<input class="input" v-model="form.detail" placeholder="街道门牌号等" />
			</view>
			<view class="form-item">
				<text class="label">姓名</text>
				<input class="input" v-model="form.realName" placeholder="收货人姓名" />
			</view>
			<view class="form-item">
				<text class="label">手机号码</text>
				<input class="input" type="number" v-model="form.phone" placeholder="收货人手机号" maxlength="11" />
			</view>
		</view>

		<view class="save-wrap safe-bottom">
			<view
				class="save-btn"
				:class="{ active: canSave }"
				@tap="handleSave"
			>保存</view>
		</view>
	</view>
</template>

<script>
import { api } from '@/utils/config.js'
import { post, put } from '@/utils/request.js'

export default {
	data() {
		return {
			isEdit: false,
			form: {
				id: null,
				realName: '',
				phone: '',
				province: '',
				city: '',
				district: '',
				detail: '',
				isDefault: 0
			}
		}
	},
	computed: {
		regionText() {
			return [this.form.province, this.form.city, this.form.district]
				.filter(Boolean).join(' ')
		},
		canSave() {
			return this.form.realName && this.form.phone && this.form.province &&
				this.form.city && this.form.detail
		}
	},
	onLoad(options) {
		if (options.data) {
			try {
				const item = JSON.parse(decodeURIComponent(options.data))
				this.isEdit = true
				this.form = {
					id: item.id,
					realName: item.realName || '',
					phone: item.phone || '',
					province: item.province || '',
					city: item.city || '',
					district: item.district || '',
					detail: item.detail || '',
					isDefault: item.isDefault || 0
				}
			} catch (e) {}
		}
	},
	methods: {
		goBack() {
			uni.navigateBack({ delta: 1 })
		},
		pickFromMap() {
			uni.showToast({ title: '地图选点开发中', icon: 'none' })
		},
		pasteFromClipboard() {
			uni.getClipboardData({
				success: (res) => {
					if (res.data) {
						this.form.detail = res.data
						uni.showToast({ title: '已识别剪切板内容', icon: 'none' })
					}
				}
			})
		},
		editRegion() {
			uni.showModal({
				title: '编辑地区',
				editable: true,
				placeholderText: '如：河南省 郑州市 二七区',
				content: this.regionText,
				success: (res) => {
					if (res.confirm && res.content) {
						const parts = res.content.trim().split(/\s+/)
						this.form.province = parts[0] || ''
						this.form.city = parts[1] || ''
						this.form.district = parts[2] || ''
					}
				}
			})
		},
		handleSave() {
			if (!this.canSave) {
				uni.showToast({ title: '请填写完整信息', icon: 'none' })
				return
			}
			const payload = { ...this.form }
			const req = this.isEdit && payload.id
				? put(api.addressSave, payload)
				: post(api.addressSave, payload)
			req.then(() => {
				uni.showToast({ title: '保存成功', icon: 'success' })
				setTimeout(() => { uni.navigateBack({ delta: 1 }) }, 800)
			}).catch(err => {
				uni.showToast({ title: err.msg || '保存失败', icon: 'none' })
			})
		}
	}
}
</script>

<style lang="less" scoped>
.edit-page {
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
}
.back-btn {
	min-width: 80rpx;
	font-size: 36rpx;
}
.title {
	font-size: 34rpx;
	font-weight: 600;
}
.placeholder {
	min-width: 80rpx;
}
.quick-actions {
	display: flex;
	background: #fff;
	padding: 24rpx 0;
	margin-bottom: 20rpx;
}
.action-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	font-size: 24rpx;
	color: #666;
}
.action-icon {
	font-size: 44rpx;
	color: #0bbbef;
	margin-bottom: 8rpx;
}
.form-card {
	background: #fff;
}
.form-item {
	display: flex;
	align-items: center;
	padding: 28rpx 24rpx;
	border-bottom: 1rpx solid #f5f5f5;
	min-height: 96rpx;
}
.label {
	width: 160rpx;
	font-size: 30rpx;
	color: #333;
	flex-shrink: 0;
}
.value-wrap {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: space-between;
}
.value {
	flex: 1;
	font-size: 30rpx;
	color: #333;
}
.value.placeholder {
	color: #bbb;
}
.arrow {
	color: #ccc;
	font-size: 28rpx;
}
.input {
	flex: 1;
	font-size: 30rpx;
	color: #333;
}
.save-wrap {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	padding: 24rpx 40rpx;
	background: #fff;
}
.safe-bottom {
	padding-bottom: calc(24rpx + constant(safe-area-inset-bottom));
	padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
}
.save-btn {
	height: 88rpx;
	line-height: 88rpx;
	text-align: center;
	border-radius: 44rpx;
	background: #e0e0e0;
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
}
.save-btn.active {
	background: #07c160;
}
</style>
