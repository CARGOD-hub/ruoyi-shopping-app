const TOKEN_KEY = 'yi_an_token'
const USER_KEY = 'yi_an_user'
const PHONE_KEY = 'yi_an_phone'
const AGREEMENT_KEY = 'yi_an_agreement'

function getToken() {
	return uni.getStorageSync(TOKEN_KEY) || ''
}

function setToken(token) {
	uni.setStorageSync(TOKEN_KEY, token)
}

function removeToken() {
	uni.removeStorageSync(TOKEN_KEY)
}

function getUserInfo() {
	return uni.getStorageSync(USER_KEY) || null
}

function setUserInfo(user) {
	uni.setStorageSync(USER_KEY, user)
}

function removeUserInfo() {
	uni.removeStorageSync(USER_KEY)
}

function getSavedPhone() {
	return uni.getStorageSync(PHONE_KEY) || ''
}

function setSavedPhone(phone) {
	uni.setStorageSync(PHONE_KEY, phone)
}

function isAgreementAccepted() {
	return !!uni.getStorageSync(AGREEMENT_KEY)
}

function setAgreementAccepted(value) {
	uni.setStorageSync(AGREEMENT_KEY, value ? '1' : '')
}

function isLoggedIn() {
	return !!getToken()
}

function logout() {
	removeToken()
	removeUserInfo()
}

function validatePhone(phone) {
	return /^1[3-9]\d{9}$/.test(phone)
}

function validateCode(code) {
	return /^\d{6}$/.test(code)
}

function validatePassword(password) {
	return /^[\w!@#$%^&*]{6,20}$/.test(password)
}

function validateNickname(nickname) {
	return nickname && nickname.trim().length >= 2 && nickname.trim().length <= 12
}

function maskPhone(phone) {
	if (!phone || phone.length !== 11) return phone || ''
	return phone.slice(0, 3) + '****' + phone.slice(7)
}

module.exports = {
	getToken,
	setToken,
	removeToken,
	getUserInfo,
	setUserInfo,
	removeUserInfo,
	getSavedPhone,
	setSavedPhone,
	isAgreementAccepted,
	setAgreementAccepted,
	isLoggedIn,
	logout,
	validatePhone,
	validateCode,
	validatePassword,
	validateNickname,
	maskPhone
}
