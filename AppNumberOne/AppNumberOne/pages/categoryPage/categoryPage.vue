<template>
	<view class="category-page">
		<view class="content">
			<MyHeader :content="categoryList"></MyHeader>
			<MySwiper :content="bannerList.length > 0 ? bannerList : indexData.banner"></MySwiper>
			<view class="VerticalBox">
				<scroll-view class="VerticalNav nav" scroll-y scroll-with-animation :scroll-top="verticalNavTop" style="height:calc(100vh - 763upx)">
					<view class="cu-item" :class="index==tabCur?'text-green cur':''" v-for="(item,index) in categoryList" :key="item.categoryId" @tap="TabSelect" :data-id="index">
					{{ item.categoryName }}
				</view>
				</scroll-view>
				<scroll-view class="VerticalMain" scroll-y scroll-with-animation style="height:calc(100vh - 763upx)" :scroll-into-view="'main-'+mainCur" @scroll="VerticalMain">
					<view class="padding-top padding-lr" v-for="(item,index) in categoryList" :key="item.categoryId" :id="'main-'+index">
						<view class="cu-bar solid-bottom bg-white">
							<view class="action">
								<text class="cuIcon-title text-green"></text> {{ item.categoryName }}
							</view>
						</view>
						<view class="cu-list menu-avatar">
							<view class="cu-item" v-for="product in getProductsByCategory(item.categoryId)" :key="product.productId" @tap="toGoods(product)">
								<image class="cu-avatar uni-border-radius lg" :src="product.productImage || '/static/image/p1.png'"></image>
								<view class="content">
									<view class="text-grey">{{ product.productName }}</view>
									<view class="text-grey text-sm flex">
										<text class="text-cut">{{ product.productDesc }}</text>
									</view>
									<view class="text-grey text-sm flex">
										<text class="text-cut">￥{{ product.productPrice }}</text>
									</view>
								</view>
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>
	</view>
</template>

<script>
	import MyHeader from '@/components/store-homes-components/home5/MyHeader.vue'
	import MySwiper from '@/components/store-homes-components/home5/MySwiper.vue'
	import indexData from "../MainPage/datas/home5-data.js"
	import { api } from '@/utils/config.js'
	import { getList, formatRowsImages } from '@/utils/request.js'

	export default {
		data() {
			return {
				tabCur: 0,
				mainCur: 0,
				verticalNavTop: 0,
				load: true,
				categoryList: [],
				productList: [],
				bannerList: [],
				indexData: indexData
			};
		},
		components: {
			MyHeader,
			MySwiper
		},
		onLoad() {
			this.loadPageData()
		},
		onShow() {
			this.loadPageData()
		},
		methods: {
			loadPageData() {
				this.getCategory()
				this.getProductData()
				this.getBannerData()
			},
			getBannerData() {
				getList(api.bannerList, { pageNum: 1, pageSize: 10 }).then(rows => {
					this.bannerList = formatRowsImages(rows, 'bannerImage')
				}).catch(err => {
					console.error('轮播图请求失败', err)
				})
			},
			getCategory() {
				getList(api.categoryList, { pageNum: 1, pageSize: 10 }).then(rows => {
					if (rows && rows.length > 0) {
						this.categoryList = rows
					} else {
						this.generateMockCategoryData()
					}
				}).catch(err => {
					console.error(err)
					this.generateMockCategoryData()
				})
			},
			generateMockCategoryData() {
				let list = [];
				for (let i = 0; i < 26; i++) {
					list[i] = {};
					list[i].categoryName = String.fromCharCode(65 + i);
					list[i].categoryId = i;
				}
				this.categoryList = list;
			},
			getProductData() {
				getList(api.productList, { pageNum: 1, pageSize: 50 }).then(rows => {
					this.productList = formatRowsImages(rows, 'productImage')
				}).catch(err => {
					console.error(err)
				})
			},
			getProductsByCategory(categoryId) {
				return this.productList.filter(product => product.categoryId == categoryId);
			},
			TabSelect(e) {
				this.tabCur = e.currentTarget.dataset.id;
				this.mainCur = e.currentTarget.dataset.id;
				this.verticalNavTop = (e.currentTarget.dataset.id - 1) * 50
			},
			VerticalMain(e) {
				let that = this;
				let tabHeight = 0;
				if (this.load) {
					for (let i = 0; i < this.categoryList.length; i++) {
						let view = uni.createSelectorQuery().select("#main-" + i);
						view.fields({
							size: true
						}, data => {
							this.categoryList[i].top = tabHeight;
							tabHeight = tabHeight + data.height;
							this.categoryList[i].bottom = tabHeight;
						}).exec();
					}
					this.load = false
				}
				let scrollTop = e.detail.scrollTop + 10;
				for (let i = 0; i < this.categoryList.length; i++) {
					if (scrollTop > this.categoryList[i].top && scrollTop < this.categoryList[i].bottom) {
						this.verticalNavTop = (i - 1) * 50
						this.tabCur = i
						return false
					}
				}
			},
			toGoods(e) {
				uni.showToast({
					title: '商品' + e.productId
				});
			}
		}
	};
</script>

<style>
	.VerticalNav.nav {
		width: 200upx;
		white-space: nowrap;
	}

	.VerticalNav.nav .cu-item {
		width: 100%;
		text-align: center;
		background-color: #fff;
		margin: 0;
		border: none;
		height: 50px;
		line-height: 50px;
		position: relative;
		font-size: 26upx;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
		padding: 0 10upx;
		box-sizing: border-box;
	}

	.VerticalNav.nav .cu-item.cur {
		background-color: #f1f1f1;
		color: #0bbbef;
	}

	.VerticalNav.nav .cu-item.cur::after {
		content: "";
		width: 8upx;
		height: 30upx;
		border-radius: 10upx 0 0 10upx;
		position: absolute;
		background-color: #0bbbef;
		top: 0;
		right: 0upx;
		bottom: 0;
		margin: auto;
	}

	.VerticalBox {
		display: flex;
	}

	.VerticalMain {
		background-color: #f1f1f1;
		flex: 1;
	}

	.product {
		display: flex;
		justify-content: space-between;
		flex-wrap: wrap;
		padding: 10upx;
	}

	.productItem {
		background: #fff;
		width: 370rpx;
		height: 560rpx;
		overflow: hidden;
		margin-top: 10rpx;
	}

	.productItem image {
		height: 316rpx;
		width: 316rpx;
		margin: 44rpx auto 0;
		display: block;
	}

	.productName {
		line-height: 57rpx;
		display: block;
		font-size: 28rpx;
		width: 100%;
		display: block;
		text-align: center;
	}

	.productDetail {
		display: flex;
		align-items: center;
		width: 346rpx;
		height: 40rpx;
		background: #cc0000;
		margin: 10rpx auto;
	}

	.productDetail .mark {
		width: 70rpx;
		line-height: 40rpx;
		font-size: 24rpx;
		color: #fff;
		text-align: center;
	}

	.productDetail .detailInfo {
		width: 275rpx;
		font-size: 24rpx;
		text-indent: 10rpx;
		color: #cc0000;
		background: #fff;
		height: 37rpx;
		text-overflow: ellipsis;
		white-space: nowrap;
		overflow: hidden;
	}

	.productPrice {
		line-height: 60rpx;
		text-align: center;
		font-size: 28rpx;
		color: #c00;
	}

	.productPrice text {
		font-size: 24rpx;
	}
</style>