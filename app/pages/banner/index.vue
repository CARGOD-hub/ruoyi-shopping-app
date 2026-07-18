<template>
	<view class="container">
		<!-- 轮播组件 -->
		<swiper class="swiper" indicator-dots circular autoplay interval="3000" duration="800">
			<swiper-item v-for="item in bannerList" :key="item.bannerId">
				<image class="banner-img" :src="item.bannerImage" mode="aspectFill"></image>
				<!-- 轮播标题浮层 -->
				<view class="banner-title">{{ item.bannerTitle }}</view>
			</swiper-item>
		</swiper>

		<!-- 纯文本展示所有轮播数据（可选，调试用） -->
		<view class="banner-text-list" v-for="item in bannerList" :key="item.bannerId">
			ID：{{ item.bannerId }} — 标题：{{ item.bannerTitle }} — 跳转ID：{{ item.bannerUrl }} — 排序：{{ item.sortOrder }} — 创建时间：{{ item.createTime }}
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			// 轮播数组，替换原来错误的gategoryData
			bannerList: [],
			apiUrl: "http://localhost/dev-api/app/mall/banner/list?pageNum=1&pageSize=10"
		}
	},
	onLoad() {
		this.getBannerData()
	},
	methods: {
		getBannerData() {
			uni.request({
				url: this.apiUrl,
				method: 'GET',
				success: (res) => {
					console.log("接口返回", res);
					// 容错：无数据赋值空数组
					this.bannerList = res.data.rows || [];
					console.log("轮播图数据", this.bannerList);
				},
				fail: (err) => {
					uni.showToast({ title: '轮播数据请求失败', icon: 'none' })
					console.error("请求报错：", err)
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
	line-height: 28rpx;
}
/* 轮播容器高度 */
.swiper {
	width: 100%;
	height: 350rpx;
	border-radius: 12rpx;
	overflow: hidden;
}
.banner-img {
	width: 100%;
	height: 100%;
}
/* 底部标题遮罩 */
.banner-title {
	position: absolute;
	left: 0;
	bottom: 0;
	width: 100%;
	padding: 15rpx;
	background: rgba(0,0,0,0.4);
	color: #fff;
	font-size: 28rpx;
}
.banner-text-list {
	margin-top: 30rpx;
	padding: 15rpx;
	border-bottom: 1rpx solid #eee;
}
</style>