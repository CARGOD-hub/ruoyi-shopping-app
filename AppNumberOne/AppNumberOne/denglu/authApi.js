let BASE_URL = 'http://localhost:8080'

// #ifdef APP-PLUS
BASE_URL = 'http://192.168.1.5:8080'
// #endif

// #ifdef H5
BASE_URL = 'http://localhost:8080'
// #endif

const API = {
	sendCode: '/app/auth/sendCode',
	register: '/app/auth/register',
	login: '/app/auth/login',
	checkPhone: '/app/auth/checkPhone',
	getInfo: '/app/auth/getInfo',
	cartList: '/app/cart/list',
	cartAdd: '/app/cart/add',
	cartUpdateNum: '/app/cart/updateNum',
	cartDelete: '/app/cart/delete',
	cartClear: '/app/cart/clear',
	cartUpdateChecked: '/app/cart/updateChecked',
	cartCheckAll: '/app/cart/checkAll',
	cartCount: '/app/cart/count',
	cartCheckedList: '/app/cart/checkedList',
	orderList: '/app/order/list',
	orderDetail: '/app/order/detail',
	orderCreate: '/app/order/create',
	orderUpdateStatus: '/app/order/updateStatus',
	orderDelete: '/app/order/delete',
	orderStatusList: '/app/order/statusList',
	orderBuyNow: '/app/order/buyNow'
}

function request(options) {
	return new Promise((resolve, reject) => {
		const header = Object.assign({ 'Content-Type': 'application/json' }, options.header || {})
		if (options.token) {
			header.Authorization = 'Bearer ' + options.token
		}
		uni.request({
			url: BASE_URL + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header: header,
			success: (res) => {
				const body = res.data
				if (res.statusCode === 200 && body) {
					if (body.code === 200) {
						resolve(body)
					} else {
						reject(new Error(body.msg || '请求失败'))
					}
				} else {
					reject(new Error('网络请求失败'))
				}
			},
			fail: () => reject(new Error('网络连接失败，请检查若依后端是否启动'))
		})
	})
}

function sendSmsCode(phone, type) {
	return request({
		url: API.sendCode,
		method: 'POST',
		data: { phone: phone, type: type },
		header: { 'Content-Type': 'application/json' }
	})
}

function register(data) {
	return request({
		url: API.register,
		method: 'POST',
		data: data,
		header: { 'Content-Type': 'application/json' }
	})
}

function login(phone, code) {
	return request({
		url: API.login,
		method: 'POST',
		data: { phone: phone, code: code },
		header: { 'Content-Type': 'application/json' }
	})
}

function checkPhone(phone) {
	return request({
		url: API.checkPhone + '?phone=' + phone,
		method: 'GET'
	})
}

function getInfo(token) {
	return request({
		url: API.getInfo,
		method: 'GET',
		token: token
	})
}

function getCartList(userId) {
	return request({
		url: API.cartList + '?userId=' + userId,
		method: 'GET'
	})
}

function addToCart(userId, productId, cartNum, sku) {
	return request({
		url: API.cartAdd,
		method: 'POST',
		data: { userId: userId, productId: productId, cartNum: cartNum, sku: sku },
		header: { 'Content-Type': 'application/json' }
	})
}

function updateCartNum(cartId, cartNum) {
	return request({
		url: API.cartUpdateNum,
		method: 'POST',
		data: { cartId: cartId, cartNum: cartNum },
		header: { 'Content-Type': 'application/json' }
	})
}

function deleteCart(cartId) {
	return request({
		url: API.cartDelete,
		method: 'POST',
		data: { cartId: cartId },
		header: { 'Content-Type': 'application/json' }
	})
}

function clearCart(userId) {
	return request({
		url: API.cartClear + '?userId=' + userId,
		method: 'POST'
	})
}

function updateChecked(cartId, isChecked) {
	return request({
		url: API.cartUpdateChecked,
		method: 'POST',
		data: { cartId: cartId, isChecked: isChecked },
		header: { 'Content-Type': 'application/json' }
	})
}

function checkAll(userId, isChecked) {
	return request({
		url: API.cartCheckAll,
		method: 'POST',
		data: { userId: userId, isChecked: isChecked },
		header: { 'Content-Type': 'application/json' }
	})
}

function getCartCount(userId) {
	return request({
		url: API.cartCount + '?userId=' + userId,
		method: 'GET'
	})
}

function getCheckedList(userId) {
	return request({
		url: API.cartCheckedList + '?userId=' + userId,
		method: 'GET'
	})
}

function getOrderList(userId) {
	return request({
		url: API.orderList + '?userId=' + userId,
		method: 'GET'
	})
}

function getOrderDetail(orderId) {
	return request({
		url: API.orderDetail + '?orderId=' + orderId,
		method: 'GET'
	})
}

function createOrder(userId, cartIds, receiverName, receiverPhone, receiverAddress) {
	return request({
		url: API.orderCreate,
		method: 'POST',
		data: { userId: userId, cartIds: cartIds, receiverName: receiverName, receiverPhone: receiverPhone, receiverAddress: receiverAddress },
		header: { 'Content-Type': 'application/json' }
	})
}

function updateOrderStatus(orderId, status, payType) {
	const data = { orderId: orderId, status: status }
	if (payType) {
		data.payType = payType
	}
	return request({
		url: API.orderUpdateStatus,
		method: 'POST',
		data: data,
		header: { 'Content-Type': 'application/json' }
	})
}

function deleteOrder(orderId) {
	return request({
		url: API.orderDelete,
		method: 'POST',
		data: { orderId: orderId },
		header: { 'Content-Type': 'application/json' }
	})
}

function getOrderStatusList() {
	return request({
		url: API.orderStatusList,
		method: 'GET'
	})
}

function buyNow(userId, productId, productName, productPrice, productImage, quantity, receiverName, receiverPhone, receiverAddress) {
	return request({
		url: API.orderBuyNow,
		method: 'POST',
		data: { userId: userId, productId: productId, productName: productName, productPrice: productPrice, productImage: productImage, quantity: quantity, receiverName: receiverName, receiverPhone: receiverPhone, receiverAddress: receiverAddress },
		header: { 'Content-Type': 'application/json' }
	})
}

module.exports = {
	sendSmsCode,
	register,
	login,
	checkPhone,
	getInfo,
	getCartList,
	addToCart,
	updateCartNum,
	deleteCart,
	clearCart,
	updateChecked,
	checkAll,
	getCartCount,
	getCheckedList,
	getOrderList,
	getOrderDetail,
	createOrder,
	updateOrderStatus,
	deleteOrder,
	getOrderStatusList,
	buyNow
}
