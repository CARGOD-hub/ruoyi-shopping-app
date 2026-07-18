<template>
	<view>
		<view class="top">
			<view class="status"></view>
			<view class="header">
				<view class="headerLeft">
					<image src="/static/image/search.png" class="search"></image>
				</view>
				<view class="headerMiddle">
					<image src="/static/image/logo.png" class="logo"></image>
				</view>
				<view class="headerRight">
					<image src="/static/image/trolley.png" class="trolley"></image>
					<image src="/static/image/more.png" class="more"></image>
				</view>
			</view>
			<scroll-view class="menu-scroll" scroll-x :show-scrollbar="false" :enable-flex="true">
				<view class="menu">
					<navigator open-type="switchTab" :class="{ activeMenu: currentPage == 'MainPage' }" url="/pages/MainPage/MainPage">推荐</navigator>
					<navigator
						v-for="(item,index) in content"
						:key="item.categoryId"
						:class="{ activeMenu: currentPage == 'categoryPage' }"
						url="/pages/categoryPage/categoryPage"
					>{{ item.categoryName }}</navigator>
				</view>
			</scroll-view>
		</view>
		<view class="empty"></view>
	</view>
</template>

<script>
	export default{
		data() {
			return {
				currentPage: ''
			}
		},
		props:['content'],
		onShow() {
			let pages = getCurrentPages()
			let currentPage = pages[pages.length - 1]
			let pagePath = currentPage.route
			this.currentPage = pagePath.split('/').pop()
		}
	}
</script>

<style scoped>
	.status{height:var(--status-bar-height) ;width: 100%;background: #fff;}
	.top{background: #fff;position: fixed;width: 100%;z-index: 99;top:0;}
	.empty{height:190rpx;padding-top:var(--status-bar-height) ;}
	.header{height: 110rpx;display: flex;margin:0 20rpx;align-items: center;justify-content:space-between ;}
	.headerLeft,.headerMiddle,.headerRight{width: 33.33%;}
	.search{height: 30rpx;width: 30rpx;}
	.logo{width: 142rpx;height: 33rpx;}
	.headerMiddle{display: flex;justify-content: center;}
	.headerRight{display: flex;align-items: center;justify-content: flex-end;}
	.headerRight .trolley{height: 36rpx;width: 36rpx;} 
	.headerRight .more{height: 30rpx;width: 30rpx;margin-left:40rpx;}
	.menu-scroll {
		width: 100%;
		white-space: nowrap;
	}
	.menu {
		display: inline-flex;
		flex-direction: row;
		align-items: center;
		height: 70rpx;
		line-height: 70rpx;
		padding: 0 20rpx 10rpx;
	}
	.menu navigator {
		flex-shrink: 0;
		white-space: nowrap;
		font-size: 28rpx;
		color: #333;
		padding: 0 24rpx;
		height: 70rpx;
		line-height: 70rpx;
	}
	.menu navigator.activeMenu {
		color: #0bbbef;
		border-bottom: 4rpx solid #0bbbef;
	}
</style>