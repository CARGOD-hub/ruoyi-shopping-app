<template>
	<view class="page-wrap">
		<view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
		<view class="nav-bar">
			<view class="nav-back" hover-class="nav-hover" @tap="goBack">
				<text class="cuIcon-back"></text>
				<text>返回</text>
			</view>
			<text class="nav-title">隐私政策</text>
			<view class="nav-placeholder"></view>
		</view>
		<scroll-view scroll-y class="scroll-area" :style="{ height: scrollHeight + 'px' }">
			<view class="content-card">
				<view class="title">颐安健康隐私政策</view>
				<view class="update-time">更新日期：2026年1月1日</view>
				<view class="section" v-for="(item, index) in sections" :key="index">
					<view class="section-title">{{ item.title }}</view>
					<view class="section-text">{{ item.text }}</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 500,
			sections: [
				{ title: '一、信息收集', text: '为向您提供会员登录、订单管理等服务，我们会收集您的手机号码、设备信息等必要信息。' },
				{ title: '二、信息使用', text: '我们收集的信息将用于身份验证、服务提供、安全风控及客户支持。' },
				{ title: '三、信息存储与保护', text: '我们采取加密传输、访问控制等措施保护您的个人信息。' },
				{ title: '四、信息共享', text: '未经您同意，我们不会向第三方共享您的个人信息。' },
				{ title: '五、您的权利', text: '您有权查询、更正、删除您的个人信息。' },
				{ title: '六、联系我们', text: '如有疑问，请通过应用内反馈渠道与我们联系。' }
			]
		}
	},
	onLoad() {
		const sys = uni.getSystemInfoSync()
		this.statusBarHeight = sys.statusBarHeight || 20
		this.scrollHeight = sys.windowHeight - this.statusBarHeight - 44
	},
	methods: {
		goBack() {
			uni.navigateBack({ delta: 1 })
		}
	}
}
</script>

<style lang="less" scoped>
.page-wrap { background: #f7f8fa; }
.status-bar { background: #0081ff; }
.nav-bar {
	height: 44px;
	background: #0081ff;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 24rpx;
	color: #fff;
}
.nav-back { display: flex; align-items: center; font-size: 28rpx; min-width: 120rpx; }
.nav-hover { opacity: 0.7; }
.nav-title { font-size: 32rpx; font-weight: 600; }
.nav-placeholder { min-width: 120rpx; }
.scroll-area { padding: 30rpx; box-sizing: border-box; }
.content-card { background: #fff; border-radius: 20rpx; padding: 40rpx 32rpx; }
.title { font-size: 36rpx; font-weight: 700; text-align: center; }
.update-time { margin-top: 16rpx; font-size: 24rpx; color: #999; text-align: center; }
.section { margin-top: 36rpx; }
.section-title { font-size: 30rpx; font-weight: 600; margin-bottom: 12rpx; }
.section-text { font-size: 28rpx; line-height: 1.8; color: #666; }
</style>
