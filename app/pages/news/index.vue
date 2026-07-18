<template>
	<view class="container">
		<!-- 循环渲染新闻列表 -->
		<view class="news-item" v-for="item in newsList" :key="item.newsId">
			<!-- 新闻封面图 -->
			<image class="news-img" :src="item.newsImage" mode="aspectFill"></image>
			<view class="news-info">
				<text class="news-title">{{ item.newsTitle }}</text>
				<text class="news-author">作者：{{ item.author }}</text>
				<text class="news-time">发布时间：{{ item.createTime }}</text>
				<text class="news-summary">简介：{{ item.newsSummary }}</text>
				<text class="news-content">正文：{{ item.newsContent }}</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			newsList: [],
			apiUrl: "http://localhost/dev-api/app/mall_news/news/list?pageNum=1&pageSize=10"
		}
	},
	onLoad() {
		this.getNewsData()
	},
	methods: {
		getNewsData() {
			uni.request({
				url: this.apiUrl,
				method: "GET",
				success: (res) => {
					console.log("接口返回完整数据", res)
					// 容错，无数据赋值空数组防止报错
					this.newsList = res.data.rows || []
					console.log("新闻数据", JSON.stringify(this.newsList))
				},
				fail: (err) => {
					uni.showToast({ title: "新闻加载失败", icon: "none" })
					console.error("请求异常", err)
				}
			})
		}
	}
}
</script>

<style>
.container {
	padding: 20rpx;
	font-size: 14px;
}
.news-item {
	display: flex;
	gap: 20rpx;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #eee;
	margin-bottom: 20rpx;
}
.news-img {
	width: 200rpx;
	height: 120rpx;
	border-radius: 8rpx;
	flex-shrink: 0;
}
.news-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 10rpx;
}
.news-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}
.news-author, .news-time {
	font-size: 24rpx;
	color: #666;
}
.news-summary {
	font-size: 26rpx;
	color: #444;
}
.news-content {
	font-size: 24rpx;
	color: #888;
	line-height: 1.6;
}
</style>