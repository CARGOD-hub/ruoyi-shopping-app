<template>
	<view class="page-wrap">
		<view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>
		<view class="nav-bar">
			<view class="nav-back" hover-class="nav-hover" @tap="goBack">
				<text class="cuIcon-back"></text>
				<text>返回</text>
			</view>
			<text class="nav-title">会员注册</text>
			<view class="nav-placeholder"></view>
		</view>

		<scroll-view scroll-y class="scroll-area" :style="{ height: scrollHeight + 'px' }">
			<view class="register-body">
				<view class="logo-card" :class="{ 'logo-enter': pageReady }">
					<view class="brand-name">
						<text class="brand-yi">颐安</text>
						<text class="brand-health">健康</text>
					</view>
					<view class="sub-title">欢迎注册，开启健康生活</view>
				</view>

				<view class="form-area" :class="{ 'form-enter': pageReady }">
					<view class="input-wrap" :class="{ 'input-error': nicknameError, 'input-focus': nicknameFocus, shake: shakeNickname }">
						<input
							class="input-field"
							type="text"
							:maxlength="12"
							:value="nickname"
							placeholder="填写昵称（2-12字）"
							placeholder-class="placeholder"
							confirm-type="next"
							:adjust-position="true"
							@input="onNicknameInput"
							@focus="nicknameFocus = true"
							@blur="onNicknameBlur"
						/>
					</view>
					<view v-if="nicknameError" class="error-tip">{{ nicknameError }}</view>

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
							confirm-type="next"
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

					<view class="input-wrap" :class="{ 'input-error': passwordError, 'input-focus': passwordFocus, shake: shakePassword }">
						<input
							class="input-field"
							:password="!showPassword"
							:maxlength="20"
							:value="password"
							placeholder="设置密码（6-20位）"
							placeholder-class="placeholder"
							confirm-type="next"
							:adjust-position="true"
							@input="onPasswordInput"
							@focus="passwordFocus = true"
							@blur="onPasswordBlur"
						/>
						<view class="eye-btn" hover-class="btn-hover" @tap.stop="showPassword = !showPassword">
							<text :class="showPassword ? 'cuIcon-attention' : 'cuIcon-attentionforbid'"></text>
						</view>
					</view>
					<view v-if="passwordError" class="error-tip">{{ passwordError }}</view>

					<view class="input-wrap" :class="{ 'input-error': confirmError, 'input-focus': confirmFocus, shake: shakeConfirm }">
						<input
							class="input-field"
							:password="!showConfirm"
							:maxlength="20"
							:value="confirmPassword"
							placeholder="确认密码"
							placeholder-class="placeholder"
							confirm-type="done"
							:adjust-position="true"
							@input="onConfirmInput"
							@focus="confirmFocus = true"
							@blur="onConfirmBlur"
						/>
						<view class="eye-btn" hover-class="btn-hover" @tap.stop="showConfirm = !showConfirm">
							<text :class="showConfirm ? 'cuIcon-attention' : 'cuIcon-attentionforbid'"></text>
						</view>
					</view>
					<view v-if="confirmError" class="error-tip">{{ confirmError }}</view>

					<view
						class="register-btn"
						hover-class="register-btn-hover"
						:class="{ 'register-btn-active': canRegister, 'register-btn-loading': registering }"
						@tap="handleRegister"
					>
						<text v-if="registering">注册中...</text>
						<text v-else>确认注册</text>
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
						<text>已有账号？</text>
						<text class="link" hover-class="btn-hover" @tap="goLogin">立即登录</text>
					</view>
				</view>
			</view>
		</scroll-view>

		<view v-if="showAgreementModal" class="modal-mask" @tap="closeAgreementModal">
			<view class="modal-box" @tap.stop="">
				<view class="modal-title">温馨提示</view>
				<view class="modal-content">请先阅读并同意《服务协议》和《隐私政策》后再注册</view>
				<view class="modal-actions">
					<view class="modal-btn cancel" hover-class="btn-hover" @tap="closeAgreementModal">取消</view>
					<view class="modal-btn confirm" hover-class="btn-hover" @tap="agreeAndContinue">同意并继续</view>
				</view>
			</view>
		</view>

		<view v-if="showSuccess" class="success-toast">
			<text class="cuIcon-check success-icon"></text>
			<text>注册成功</text>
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
			nickname: '',
			phone: '',
			code: '',
			password: '',
			confirmPassword: '',
			showPassword: false,
			showConfirm: false,
			agreed: false,
			nicknameFocus: false,
			phoneFocus: false,
			codeFocus: false,
			passwordFocus: false,
			confirmFocus: false,
			nicknameError: '',
			phoneError: '',
			codeError: '',
			passwordError: '',
			confirmError: '',
			countdown: 0,
			countdownTimer: null,
			sendingCode: false,
			registering: false,
			codeSent: false,
			shakeNickname: false,
			shakePhone: false,
			shakeCode: false,
			shakePassword: false,
			shakeConfirm: false,
			shakeAgreement: false,
			showAgreementModal: false,
			showSuccess: false,
			pageReady: false,
			pendingRegister: false
		}
	},
	computed: {
		canSendCode() {
			return auth.validatePhone(this.phone) && this.countdown === 0 && !this.sendingCode
		},
		canRegister() {
			return auth.validateNickname(this.nickname) &&
				auth.validatePhone(this.phone) &&
				auth.validateCode(this.code) &&
				auth.validatePassword(this.password) &&
				this.password === this.confirmPassword &&
				this.agreed &&
				!this.registering
		}
	},
	onLoad() {
		this.initLayout()
		setTimeout(() => { this.pageReady = true }, 150)
	},
	onUnload() {
		this.clearCountdown()
	},
	methods: {
		initLayout() {
			const sys = uni.getSystemInfoSync()
			this.statusBarHeight = sys.statusBarHeight || 20
			this.scrollHeight = sys.windowHeight - this.statusBarHeight - 44
		},
		goBack() {
			uni.redirectTo({ url: '/denglu/index' })
		},
		goLogin() {
			uni.redirectTo({ url: '/denglu/index' })
		},
		vibrate() {
			// #ifdef APP-PLUS
			plus.device.vibrate(80)
			// #endif
		},
		triggerShake(type) {
			const map = {
				nickname: 'shakeNickname',
				phone: 'shakePhone',
				code: 'shakeCode',
				password: 'shakePassword',
				confirm: 'shakeConfirm',
				agreement: 'shakeAgreement'
			}
			this[map[type]] = true
			setTimeout(() => { this[map[type]] = false }, 500)
			this.vibrate()
		},
		onNicknameInput(e) {
			this.nickname = (e.detail.value || '').slice(0, 12)
			this.nicknameError = ''
		},
		onNicknameBlur() {
			this.nicknameFocus = false
			if (this.nickname && !auth.validateNickname(this.nickname)) {
				this.nicknameError = '昵称需为2-12个字符'
			}
		},
		onPhoneInput(e) {
			this.phone = (e.detail.value || '').replace(/\D/g, '').slice(0, 11)
			this.phoneError = ''
		},
		onPhoneBlur() {
			this.phoneFocus = false
			if (this.phone && !auth.validatePhone(this.phone)) {
				this.phoneError = '请输入正确的11位手机号码'
				return
			}
			if (this.phone && auth.validatePhone(this.phone)) {
				authApi.checkPhone(this.phone).then(res => {
					if (res.registered) {
						this.phoneError = '该手机号已注册，请直接登录'
					}
				}).catch(() => {})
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
		onPasswordInput(e) {
			this.password = (e.detail.value || '').slice(0, 20)
			this.passwordError = ''
		},
		onPasswordBlur() {
			this.passwordFocus = false
			if (this.password && !auth.validatePassword(this.password)) {
				this.passwordError = '密码需为6-20位字母数字或符号'
			}
		},
		onConfirmInput(e) {
			this.confirmPassword = (e.detail.value || '').slice(0, 20)
			this.confirmError = ''
		},
		onConfirmBlur() {
			this.confirmFocus = false
			if (this.confirmPassword && this.confirmPassword !== this.password) {
				this.confirmError = '两次输入的密码不一致'
			}
		},
		toggleAgreement() {
			this.agreed = !this.agreed
			if (this.agreed) this.vibrate()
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
			authApi.sendSmsCode(this.phone, 'register').then(res => {
				uni.hideLoading()
				this.sendingCode = false
				this.codeSent = true
				this.startCountdown()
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
		handleRegister() {
			if (this.registering) return
			if (!auth.validateNickname(this.nickname)) {
				this.nicknameError = '昵称需为2-12个字符'
				this.triggerShake('nickname')
				return
			}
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
			if (!auth.validatePassword(this.password)) {
				this.passwordError = '密码需为6-20位字母数字或符号'
				this.triggerShake('password')
				return
			}
			if (this.password !== this.confirmPassword) {
				this.confirmError = '两次输入的密码不一致'
				this.triggerShake('confirm')
				return
			}
			if (!this.agreed) {
				this.showAgreementModal = true
				this.pendingRegister = true
				this.triggerShake('agreement')
				return
			}
			this.doRegister()
		},
		agreeAndContinue() {
			this.agreed = true
			this.showAgreementModal = false
			if (this.pendingRegister) {
				this.pendingRegister = false
				this.doRegister()
			}
		},
		closeAgreementModal() {
			this.showAgreementModal = false
			this.pendingRegister = false
		},
		doRegister() {
			this.registering = true
			uni.showLoading({ title: '注册中...', mask: true })
			authApi.register({
				nickname: this.nickname.trim(),
				phone: this.phone,
				code: this.code,
				password: this.password
			}).then(res => {
				uni.hideLoading()
				auth.setSavedPhone(this.phone)
				auth.setAgreementAccepted(true)
				this.registering = false
				this.showSuccess = true
				this.vibrate()
				const nickname = (res.data && res.data.nickname) ? res.data.nickname : this.nickname
				setTimeout(() => {
					this.showSuccess = false
					uni.redirectTo({ url: '/denglu/index?phone=' + this.phone + '&nickname=' + encodeURIComponent(nickname) })
				}, 1000)
			}).catch(err => {
				uni.hideLoading()
				this.registering = false
				const msg = err.message || '注册失败'
				if (msg.indexOf('手机号') >= 0) {
					this.phoneError = msg
					this.triggerShake('phone')
				} else if (msg.indexOf('验证码') >= 0) {
					this.codeError = msg
					this.triggerShake('code')
				} else {
					uni.showToast({ title: msg, icon: 'none' })
				}
			})
		},
		goAgreement() {
			uni.navigateTo({ url: '/denglu/agreement' })
		},
		goPrivacy() {
			uni.navigateTo({ url: '/denglu/privacy' })
		}
	}
}
</script>

<style lang="less" scoped>
.page-wrap { background: #fff; }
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
.scroll-area { width: 100%; }
.register-body { padding: 40rpx 48rpx; }
.logo-card {
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-bottom: 50rpx;
	opacity: 0;
	transform: translateY(-30rpx);
	transition: all 0.5s ease;
}
.logo-card.logo-enter { opacity: 1; transform: translateY(0); }
.brand-yi {
	font-size: 44rpx;
	font-weight: 700;
	color: #1a9e94;
	letter-spacing: 4rpx;
	margin-right: 8rpx;
}
.brand-health { font-size: 44rpx; font-weight: 700; color: #333; letter-spacing: 4rpx; }
.sub-title { margin-top: 16rpx; font-size: 26rpx; color: #999; }
.form-area {
	opacity: 0;
	transform: translateY(40rpx);
	transition: all 0.5s ease 0.15s;
}
.form-area.form-enter { opacity: 1; transform: translateY(0); }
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
.input-wrap.input-focus { border-color: #4a90d9; background: #fff; }
.input-wrap.input-error { border-color: #e54d42; }
.input-field { flex: 1; height: 96rpx; font-size: 30rpx; color: #333; }
.code-field { padding-right: 20rpx; }
.placeholder { color: #bbb; font-size: 30rpx; }
.eye-btn { width: 44rpx; height: 44rpx; display: flex; align-items: center; justify-content: center; color: #999; }
.code-wrap { margin-top: 20rpx; }
.code-btn { flex-shrink: 0; font-size: 28rpx; color: #c5624f; padding-left: 20rpx; }
.code-btn-disabled { color: #ccc; }
.code-btn-counting { color: #999; }
.code-btn-hover { opacity: 0.7; }
.error-tip { font-size: 24rpx; color: #e54d42; padding: 4rpx 20rpx 12rpx; }
.register-btn {
	margin-top: 40rpx;
	height: 96rpx;
	line-height: 96rpx;
	border-radius: 50rpx;
	background: #d4a99a;
	color: #fff;
	font-size: 34rpx;
	font-weight: 600;
	text-align: center;
}
.register-btn-active { background: #c5624f; }
.register-btn-hover { opacity: 0.85; }
.agreement-row { display: flex; align-items: flex-start; margin-top: 32rpx; }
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
.checkbox-checked { background: #4a90d9; border-color: #4a90d9; color: #fff; font-size: 22rpx; }
.agreement-text { font-size: 24rpx; color: #666; line-height: 1.6; flex: 1; }
.link { color: #c5624f; }
.switch-row { text-align: center; margin-top: 32rpx; font-size: 28rpx; color: #666; }
.modal-mask {
	position: fixed;
	top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 999;
}
.modal-box { width: 600rpx; background: #fff; border-radius: 20rpx; padding: 48rpx 40rpx 32rpx; }
.modal-title { font-size: 34rpx; font-weight: 600; text-align: center; }
.modal-content { font-size: 28rpx; color: #666; text-align: center; margin: 32rpx 0 40rpx; line-height: 1.6; }
.modal-actions { display: flex; justify-content: space-between; }
.modal-btn { width: 46%; height: 80rpx; line-height: 80rpx; border-radius: 40rpx; font-size: 28rpx; text-align: center; }
.modal-btn.cancel { background: #f2f3f5; color: #666; }
.modal-btn.confirm { background: #c5624f; color: #fff; }
.btn-hover { opacity: 0.8; }
.success-toast {
	position: fixed;
	top: 50%; left: 50%;
	margin-left: -120rpx; margin-top: -80rpx;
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
.success-icon { font-size: 60rpx; color: #39b54a; margin-bottom: 16rpx; }
.shake { animation: shakeAnim 0.5s ease; }
@keyframes shakeAnim {
	0%, 100% { transform: translateX(0); }
	15% { transform: translateX(-12rpx); }
	30% { transform: translateX(12rpx); }
	45% { transform: translateX(-8rpx); }
	60% { transform: translateX(8rpx); }
}
</style>
