<template>
	<view class="container">
		<!-- v-for绑定key，循环商品数组 goodsData -->
		<view v-for="(item, index) in goodsData" :key="item.productId" class="goods-item">
			<!-- 商品图片 -->
			<image :src="item.productImage" class="goods-img" mode="aspectFill"></image>
			<!-- 商品基础信息 -->
			<view>
				商品ID：{{ item.productId }}
				分类ID：{{ item.categoryId }}
				商品名称：{{ item.productName }}
				售价：{{ item.productPrice }}元
				库存：{{ item.productStock }}件
				描述：{{ item.productDesc }}
				创建时间：{{ item.createTime }}
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			// 修正变量名：商品列表，不再是gategory分类
			goodsData: [],
			apiUrl: "http://localhost/dev-api/app/ruoyi-mall_product/product/list?pageNum=1&pageSize=10"
		}
	},
	onLoad() {
		this.getGoodsList()
	},
	methods: {
		getGoodsList() {
			uni.request({
				url: this.apiUrl, // 复用data里的地址，不用重复写
				method: 'GET',
				success: (res) => {
					console.log("接口返回完整数据", res);
					// 后端分页数据存放在 rows 数组，赋值给商品列表
					this.goodsData = res.data.rows || [];
					console.log("解析后的商品数组", this.goodsData);
				},
				fail: (err) => {
					uni.showToast({ title: '请求商品失败', icon: 'none' })
					console.error("请求错误", err)
				}
			});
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
.goods-item {
	margin-bottom: 30rpx;
	padding-bottom: 20rpx;
	border-bottom: 1rpx solid #eee;
}
.goods-img {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 10rpx;
}
</style>