<template>
	<view class="page-wrap">
		<view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
		<view class="nav-bar">
			<view class="nav-back" hover-class="nav-hover" @tap="goBack">
				<text class="cuIcon-back"></text>
				<text>返回</text>
			</view>
			<text class="nav-title">服务协议</text>
			<view class="nav-placeholder"></view>
		</view>
		<scroll-view scroll-y class="scroll-area" :style="{ height: scrollHeight + 'px' }">
			<view class="content-card">
				<view class="title">颐安健康服务协议</view>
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
				{ title: '一、总则', text: '欢迎使用颐安健康会员服务。在使用本服务前，请您仔细阅读并充分理解本协议各条款。' },
				{ title: '二、账号注册与使用', text: '您应使用本人真实有效的手机号码完成注册与登录。' },
				{ title: '三、服务内容', text: '颐安健康向您提供健康管理、资讯浏览、订单查询等相关服务。' },
				{ title: '四、用户行为规范', text: '您不得利用本服务从事违法违规活动。' },
				{ title: '五、免责声明', text: '因不可抗力、网络故障等原因导致服务中断的，我们将在合理范围内协助处理。' },
				{ title: '六、协议变更', text: '我们可能适时修订本协议，修订后的协议将在应用内公布。' }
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
