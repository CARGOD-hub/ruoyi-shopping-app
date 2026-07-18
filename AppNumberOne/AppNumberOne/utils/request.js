import { baseUrl } from './config.js'

const TOKEN_KEY = 'yi_an_token'

function getToken() {
	return uni.getStorageSync(TOKEN_KEY) || ''
}

export function request(options) {
	return new Promise((resolve, reject) => {
		const token = getToken()
		const header = Object.assign({
			'Content-Type': 'application/json'
		}, options.header || {})
		if (token) {
			header.Authorization = 'Bearer ' + token
		}
		uni.request({
			url: baseUrl + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header: header,
			success: (res) => {
				const data = res.data
				if (res.statusCode === 200 && data && data.code === 200) {
					resolve(data)
				} else {
					reject(data || { msg: '请求失败', code: res.statusCode })
				}
			},
			fail: (err) => {
				reject(err)
			}
		})
	})
}

export function get(url, params) {
	const query = params || {}
	const qs = Object.keys(query)
		.filter(key => query[key] !== undefined && query[key] !== null && query[key] !== '')
		.map(key => `${key}=${encodeURIComponent(query[key])}`)
		.join('&')
	const fullUrl = qs ? `${url}?${qs}` : url
	return request({ url: fullUrl, method: 'GET' })
}

export function post(url, data) {
	return request({ url, method: 'POST', data: data || {} })
}

export function put(url, data) {
	return request({ url, method: 'PUT', data: data || {} })
}

export function del(url) {
	return request({ url, method: 'DELETE' })
}

export function getList(url, params) {
	const query = params || {}
	const qs = Object.keys(query)
		.filter(key => query[key] !== undefined && query[key] !== null && query[key] !== '')
		.map(key => `${key}=${query[key]}`)
		.join('&')
	const fullUrl = qs ? `${url}?${qs}` : url
	return request({ url: fullUrl, token: getToken() }).then(data => {
		return (data && data.rows) ? data.rows : []
	})
}

export function formatRowsImages(rows, imageField) {
	return (rows || []).map(item => {
		const copy = Object.assign({}, item)
		if (copy[imageField]) {
			copy[imageField] = formatImage(copy[imageField])
		}
		return copy
	})
}

export function formatImage(url) {
	if (!url) return ''
	if (url.indexOf('http://') === 0 || url.indexOf('https://') === 0) {
		return url
	}
	return baseUrl + url
}
