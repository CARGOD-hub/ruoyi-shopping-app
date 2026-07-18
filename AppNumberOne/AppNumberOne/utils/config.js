/**
 * 若依后端接口配置
 * App 端运行时请将 BASE_URL 改为你电脑的局域网 IP，例如 http://192.168.1.5:8080
 * 手机和电脑必须在同一 WiFi 下
 */
let BASE_URL = 'http://localhost:8080'

// #ifdef APP-PLUS
BASE_URL = 'http://192.168.1.5:8080'
// #endif

// #ifdef H5
BASE_URL = 'http://localhost:8080'
// #endif

export const baseUrl = BASE_URL

export const api = {
	categoryList: '/app/ruoyi-mall/category/list',
	productList: '/app/ruoyi-mall_product/product/list',
	bannerList: '/app/mall/banner/list',
	orderList: '/app/ruoyi-mall_order/order/list',
	addressList: '/app/ruoyi-mall/address/list',
	addressSave: '/app/ruoyi-mall/address',
	sendCode: '/app/auth/sendCode',
	register: '/app/auth/register',
	login: '/app/auth/login',
	checkPhone: '/app/auth/checkPhone',
	getInfo: '/app/auth/getInfo',
	productDetail: '/app/ruoyi-mall_product/product',
	replyList: '/app/mall/reply/list',
	replySave: '/app/mall/reply'
}

export function formatImage(url) {
	if (!url) return ''
	if (url.indexOf('http://') === 0 || url.indexOf('https://') === 0) {
		return url
	}
	return baseUrl + url
}
