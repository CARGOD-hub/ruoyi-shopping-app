<template>
	<view class="page-wrap">
		<!-- App 原生状态栏占位 -->
		<view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
		<!-- App 自定义导航栏 -->
		<view class="nav-bar">
			<view class="nav-back" hover-class="nav-hover" @tap="goBack">
				<text class="cuIcon-back"></text>
				<text>返回</text>
			</view>
			<text class="nav-title">会员登录</text>
			<view class="nav-placeholder"></view>
		</view>

		<scroll-view
			scroll-y
			class="scroll-area"
			:style="{ height: scrollHeight + 'px' }"
			:enable-back-to-top="true"
		>
			<view class="login-body">
				<view class="logo-card" :class="{ 'logo-enter': pageReady }">
					<view class="logo-cube">
						<view class="cube-left"></view>
						<view class="cube-right"></view>
						<view class="cube-top"></view>
					</view>
					<view class="brand-name">
						<text class="brand-yi">颐安</text>
						<text class="brand-health">健康</text>
					</view>
				</view>

				<view class="form-area" :class="{ 'form-enter': pageReady }">
					<view class="input-wrap" :class="{ 'input-error': phoneError, 'input-focus': phoneFocus, shake: shakePhone }">
						<input
							class="input-field"
							type="number"
							:maxlength="11"
							:value="phone"
							placeholder="填写手机号码"
							placeholder-class="placeholder"
							confirm-type="next"
							:adjust-position="true"
							@input="onPhoneInput"
							@focus="phoneFocus = true"
							@blur="onPhoneBlur"
						/>
						<view v-if="phone" class="clear-btn" hover-class="btn-hover" @tap.stop="clearPhone">
							<text class="cuIcon-close"></text>
						</view>
					</view>
					<view v-if="phoneError" class="error-tip">{{ phoneError }}</view>

					<view class="input-wrap code-wrap" :class="{ 'input-error': codeError, 'input-focus': codeFocus, shake: shakeCode }">
						<input
							class="input-field code-field"
							type="number"
							:maxlength="6"
							:value="code"
							placeholder="填写验证码"
							placeholder-class="placeholder"
							confirm-type="done"
							:adjust-position="true"
							@input="onCodeInput"
							@focus="codeFocus = true"
							@blur="onCodeBlur"
						/>
						<view
							class="code-btn"
							hover-class="code-btn-hover"
							:class="{ 'code-btn-disabled': !canSendCode, 'code-btn-counting': countdown > 0 }"
							@tap.stop="sendCode"
						>
							<text v-if="countdown > 0">{{ countdown }}s后重发</text>
							<text v-else-if="sendingCode">发送中...</text>
							<text v-else>获取验证码</text>
						</view>
					</view>
					<view v-if="codeError" class="error-tip">{{ codeError }}</view>

					<view
						class="login-btn"
						hover-class="login-btn-hover"
						:class="{ 'login-btn-active': canLogin, 'login-btn-loading': logging }"
						@tap="handleLogin"
					>
						<text v-if="logging">登录中...</text>
						<text v-else>确认登陆</text>
					</view>

					<view class="agreement-row" :class="{ shake: shakeAgreement }" @tap="toggleAgreement">
						<view class="checkbox" :class="{ 'checkbox-checked': agreed }">
							<text v-if="agreed" class="cuIcon-check"></text>
						</view>
						<view class="agreement-text">
							<text>已认真阅读并同意</text>
							<text class="link" @tap.stop="goAgreement">《服务协议》</text>
							<text class="link" @tap.stop="goPrivacy">《隐私政策》</text>
						</view>
					</view>

					<view class="switch-row">
						<text>还没有账号？</text>
						<text class="link" hover-class="btn-hover" @tap="goRegister">立即注册</text>
					</view>
				</view>

				<view class="footer safe-bottom">
					<view class="copyright">2026 颐安健康版权所有</view>
					<view class="icp">豫ICP备202600001121号-2X</view>
				</view>
			</view>
		</scroll-view>

		<view v-if="showAgreementModal" class="modal-mask" @tap="closeAgreementModal">
			<view class="modal-box" @tap.stop="">
				<view class="modal-title">温馨提示</view>
				<view class="modal-content">请先阅读并同意《服务协议》和《隐私政策》后再登录</view>
				<view class="modal-actions">
					<view class="modal-btn cancel" hover-class="btn-hover" @tap="closeAgreementModal">取消</view>
					<view class="modal-btn confirm" hover-class="btn-hover" @tap="agreeAndContinue">同意并继续</view>
				</view>
			</view>
		</view>

		<view v-if="showSuccess" class="success-toast">
			<text class="cuIcon-check success-icon"></text>
			<text>登录成功</text>
		</view>
	</view>
</template>

<script>
const auth = require('./auth.js')
const authApi = require('./authApi.js')
const COUNTDOWN = 60

export default {
	data() {
		return {
			statusBarHeight: 20,
			scrollHeight: 600,
			phone: '',
			code: '',
			agreed: false,
			phoneFocus: false,
			codeFocus: false,
			phoneError: '',
			codeError: '',
			countdown: 0,
			countdownTimer: null,
			sendingCode: false,
			logging: false,
			codeSent: false,
			shakePhone: false,
			shakeCode: false,
			shakeAgreement: false,
			showAgreementModal: false,
			showSuccess: false,
			pageReady: false,
			pendingLogin: false
		}
	},
	computed: {
		canSendCode() {
			return auth.validatePhone(this.phone) && this.countdown === 0 && !this.sendingCode
		},
		canLogin() {
			return auth.validatePhone(this.phone) && auth.validateCode(this.code) && this.agreed && !this.logging
		}
	},
	onLoad(options) {
		this.initLayout()
		const pages = getCurrentPages()
		if (pages.length <= 1 && auth.isLoggedIn()) {
			this.goHome()
			return
		}
		if (options && options.phone) {
			this.phone = options.phone
		}
		this.initForm()
	},
	onShow() {
		this.phone = auth.getSavedPhone() || this.phone
		this.agreed = auth.isAgreementAccepted()
	},
	onUnload() {
		this.clearCountdown()
	},
	methods: {
		initForm() {
			this.phone = auth.getSavedPhone()
			this.agreed = auth.isAgreementAccepted()
			if (!this.pageReady) {
				setTimeout(() => { this.pageReady = true }, 150)
			}
		},
		initLayout() {
			const sys = uni.getSystemInfoSync()
			this.statusBarHeight = sys.statusBarHeight || 20
			const navHeight = 44
			this.scrollHeight = sys.windowHeight - this.statusBarHeight - navHeight
		},
		goBack() {
			const pages = getCurrentPages()
			if (pages.length > 1) {
				uni.navigateBack({ delta: 1 })
			} else {
				uni.switchTab({ url: '/pages/MainPage/MainPage' })
			}
		},
		goHome() {
			uni.switchTab({ url: '/pages/MainPage/MainPage' })
		},
		vibrate() {
			// #ifdef APP-PLUS
			plus.device.vibrate(80)
			// #endif
		},
		onPhoneInput(e) {
			this.phone = (e.detail.value || '').replace(/\D/g, '').slice(0, 11)
			this.phoneError = ''
		},
		onPhoneBlur() {
			this.phoneFocus = false
			if (this.phone && !auth.validatePhone(this.phone)) {
				this.phoneError = '请输入正确的11位手机号码'
			}
		},
		onCodeInput(e) {
			this.code = (e.detail.value || '').replace(/\D/g, '').slice(0, 6)
			this.codeError = ''
		},
		onCodeBlur() {
			this.codeFocus = false
			if (this.code && !auth.validateCode(this.code)) {
				this.codeError = '验证码为6位数字'
			}
		},
		clearPhone() {
			this.phone = ''
			this.phoneError = ''
			this.codeSent = false
		},
		toggleAgreement() {
			this.agreed = !this.agreed
			auth.setAgreementAccepted(this.agreed)
			if (this.agreed) this.vibrate()
		},
		triggerShake(type) {
			const key = type === 'phone' ? 'shakePhone' : type === 'code' ? 'shakeCode' : 'shakeAgreement'
			this[key] = true
			setTimeout(() => { this[key] = false }, 500)
			this.vibrate()
		},
		clearCountdown() {
			if (this.countdownTimer) {
				clearInterval(this.countdownTimer)
				this.countdownTimer = null
			}
		},
		startCountdown() {
			this.countdown = COUNTDOWN
			this.clearCountdown()
			this.countdownTimer = setInterval(() => {
				if (this.countdown <= 1) {
					this.countdown = 0
					this.clearCountdown()
				} else {
					this.countdown--
				}
			}, 1000)
		},
		sendCode() {
			if (!auth.validatePhone(this.phone)) {
				this.phoneError = '请先输入正确的手机号码'
				this.triggerShake('phone')
				return
			}
			if (this.countdown > 0 || this.sendingCode) return
			this.sendingCode = true
			uni.showLoading({ title: '发送中...', mask: true })
			authApi.sendSmsCode(this.phone, 'login').then(res => {
				uni.hideLoading()
				this.sendingCode = false
				this.codeSent = true
				this.startCountdown()
				auth.setSavedPhone(this.phone)
				const demoCode = (res.data && res.data.demoCode) ? res.data.demoCode : '123456'
				uni.showToast({ title: '验证码：' + demoCode, icon: 'none', duration: 3000 })
			}).catch(err => {
				uni.hideLoading()
				this.sendingCode = false
				this.phoneError = err.message || '发送失败'
				this.triggerShake('phone')
				uni.showToast({ title: err.message || '发送失败', icon: 'none' })
			})
		},
		handleLogin() {
			if (this.logging) return
			if (!auth.validatePhone(this.phone)) {
				this.phoneError = '请输入正确的11位手机号码'
				this.triggerShake('phone')
				return
			}
			if (!this.codeSent) {
				this.codeError = '请先获取验证码'
				this.triggerShake('code')
				return
			}
			if (!auth.validateCode(this.code)) {
				this.codeError = '请输入6位验证码'
				this.triggerShake('code')
				return
			}
			if (!this.agreed) {
				this.showAgreementModal = true
				this.pendingLogin = true
				this.triggerShake('agreement')
				return
			}
			this.doLogin()
		},
		agreeAndContinue() {
			this.agreed = true
			auth.setAgreementAccepted(true)
			this.showAgreementModal = false
			if (this.pendingLogin) {
				this.pendingLogin = false
				this.doLogin()
			}
		},
		closeAgreementModal() {
			this.showAgreementModal = false
			this.pendingLogin = false
		},
		doLogin() {
			this.logging = true
			uni.showLoading({ title: '登录中...', mask: true })
			authApi.login(this.phone, this.code).then(res => {
				uni.hideLoading()
				auth.setToken(res.token)
				auth.setUserInfo({
					userId: res.userId,
					phone: res.phone || this.phone,
					nickname: res.nickname || '颐安会员',
					avatar: res.avatar || '',
					loginTime: new Date().toISOString()
				})
				auth.setSavedPhone(this.phone)
				auth.setAgreementAccepted(true)
				this.logging = false
				this.showSuccess = true
				this.vibrate()
				setTimeout(() => {
					this.showSuccess = false
					this.goHome()
				}, 1000)
			}).catch(err => {
				uni.hideLoading()
				this.logging = false
				this.codeError = err.message || '登录失败'
				this.triggerShake('code')
				uni.showToast({ title: err.message || '登录失败', icon: 'none' })
			})
		},
		goAgreement() {
			uni.navigateTo({ url: '/denglu/agreement' })
		},
		goPrivacy() {
			uni.navigateTo({ url: '/denglu/privacy' })
		},
		goRegister() {
			uni.navigateTo({ url: '/denglu/register' })
		}
	}
}
</script>

<style lang="less" scoped>
.page-wrap {
	background: #fff;
}

.status-bar {
	background: #0081ff;
}

.nav-bar {
	height: 44px;
	background: #0081ff;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 24rpx;
	color: #fff;
}

.nav-back {
	display: flex;
	align-items: center;
	font-size: 28rpx;
	min-width: 120rpx;
}

.nav-hover {
	opacity: 0.7;
}

.nav-title {
	font-size: 32rpx;
	font-weight: 600;
}

.nav-placeholder {
	min-width: 120rpx;
}

.scroll-area {
	width: 100%;
}

.login-body {
	padding: 60rpx 48rpx 40rpx;
}

.logo-card {
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-bottom: 80rpx;
	opacity: 0;
	transform: translateY(-30rpx);
	transition: all 0.5s ease;
}

.logo-card.logo-enter {
	opacity: 1;
	transform: translateY(0);
}

.logo-cube {
	width: 160rpx;
	height: 160rpx;
	position: relative;
	margin-bottom: 24rpx;
}

.logo-cube view {
	position: absolute;
}

.cube-left {
	width: 80rpx;
	height: 120rpx;
	background: #2ec4b6;
	left: 20rpx;
	top: 20rpx;
	transform: skewY(-10deg);
	border-radius: 4rpx;
}

.cube-right {
	width: 80rpx;
	height: 120rpx;
	background: #e8e8e8;
	left: 60rpx;
	top: 20rpx;
	transform: skewY(10deg);
	border-radius: 4rpx;
}

.cube-top {
	width: 100rpx;
	height: 30rpx;
	background: #d5d5d5;
	left: 30rpx;
	top: 10rpx;
}

.brand-yi {
	font-size: 44rpx;
	font-weight: 700;
	color: #1a9e94;
	letter-spacing: 4rpx;
	margin-right: 8rpx;
}

.brand-health {
	font-size: 44rpx;
	font-weight: 700;
	color: #333;
	letter-spacing: 4rpx;
}

.form-area {
	opacity: 0;
	transform: translateY(40rpx);
	transition: all 0.5s ease 0.15s;
}

.form-area.form-enter {
	opacity: 1;
	transform: translateY(0);
}

.input-wrap {
	display: flex;
	align-items: center;
	background: #f2f3f5;
	border-radius: 50rpx;
	padding: 0 36rpx;
	height: 96rpx;
	margin-bottom: 8rpx;
	border: 2rpx solid transparent;
}

.input-wrap.input-focus {
	border-color: #4a90d9;
	background: #fff;
}

.input-wrap.input-error {
	border-color: #e54d42;
}

.input-field {
	flex: 1;
	height: 96rpx;
	font-size: 30rpx;
	color: #333;
}

.code-field {
	padding-right: 20rpx;
}

.placeholder {
	color: #bbb;
	font-size: 30rpx;
}

.clear-btn {
	width: 44rpx;
	height: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	color: #ccc;
}

.code-wrap {
	margin-top: 28rpx;
}

.code-btn {
	flex-shrink: 0;
	font-size: 28rpx;
	color: #c5624f;
	padding-left: 20rpx;
}

.code-btn-disabled {
	color: #ccc;
}

.code-btn-counting {
	color: #999;
}

.code-btn-hover {
	opacity: 0.7;
}

.error-tip {
	font-size: 24rpx;
	color: #e54d42;
	padding: 4rpx 20rpx 16rpx;
}

.login-btn {
	margin-top: 48rpx;
	height: 96rpx;
	line-height: 96rpx;
	border-radius: 50rpx;
	background: #d4a99a;
	color: #fff;
	font-size: 34rpx;
	font-weight: 600;
	text-align: center;
}

.login-btn-active {
	background: #c5624f;
}

.login-btn-hover {
	opacity: 0.85;
}

.agreement-row {
	display: flex;
	align-items: flex-start;
	margin-top: 36rpx;
}

.checkbox {
	width: 36rpx;
	height: 36rpx;
	border: 2rpx solid #ccc;
	border-radius: 6rpx;
	margin-right: 16rpx;
	margin-top: 4rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.checkbox-checked {
	background: #4a90d9;
	border-color: #4a90d9;
	color: #fff;
	font-size: 22rpx;
}

.agreement-text {
	font-size: 24rpx;
	color: #666;
	line-height: 1.6;
	flex: 1;
}

.link {
	color: #c5624f;
}

.switch-row {
	text-align: center;
	margin-top: 32rpx;
	font-size: 28rpx;
	color: #666;
}

.footer {
	text-align: center;
	padding: 80rpx 0 40rpx;
}

.safe-bottom {
	padding-bottom: constant(safe-area-inset-bottom);
	padding-bottom: env(safe-area-inset-bottom);
}

.copyright {
	font-size: 24rpx;
	color: #ccc;
}

.icp {
	font-size: 22rpx;
	color: #4a90d9;
	margin-top: 8rpx;
}

.modal-mask {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 999;
}

.modal-box {
	width: 600rpx;
	background: #fff;
	border-radius: 20rpx;
	padding: 48rpx 40rpx 32rpx;
}

.modal-title {
	font-size: 34rpx;
	font-weight: 600;
	text-align: center;
}

.modal-content {
	font-size: 28rpx;
	color: #666;
	text-align: center;
	margin: 32rpx 0 40rpx;
	line-height: 1.6;
}

.modal-actions {
	display: flex;
	justify-content: space-between;
}

.modal-btn {
	width: 46%;
	height: 80rpx;
	line-height: 80rpx;
	border-radius: 40rpx;
	font-size: 28rpx;
	text-align: center;
}

.modal-btn.cancel {
	background: #f2f3f5;
	color: #666;
}

.modal-btn.confirm {
	background: #c5624f;
	color: #fff;
}

.btn-hover {
	opacity: 0.8;
}

.success-toast {
	position: fixed;
	top: 50%;
	left: 50%;
	margin-left: -120rpx;
	margin-top: -80rpx;
	width: 240rpx;
	background: rgba(0, 0, 0, 0.75);
	color: #fff;
	padding: 40rpx 0;
	border-radius: 16rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	font-size: 30rpx;
	z-index: 1000;
}

.success-icon {
	font-size: 60rpx;
	color: #39b54a;
	margin-bottom: 16rpx;
}

.shake {
	animation: shakeAnim 0.5s ease;
}

@keyframes shakeAnim {
	0%, 100% { transform: translateX(0); }
	15% { transform: translateX(-12rpx); }
	30% { transform: translateX(12rpx); }
	45% { transform: translateX(-8rpx); }
	60% { transform: translateX(8rpx); }
}
</style>
