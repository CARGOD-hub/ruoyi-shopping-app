<template>
	<swiper class="swiper" 
	indicator-color="rgba(255,255,255,0.5)"	
	indicator-active-color="rgba(255,255,255,1)"
	:indicator-dots="true" :autoplay="true" 
	:interval="3000" :duration="500">

		<swiper-item v-for="(item,index) in content" :key="index">
			<view class="swiper-item" >
				<image :src="item.bannerImage" mode=""></image>
				<!-- <view class="text-color">{{item.bannerTitle}</view> -->
			</view>
		</swiper-item>
		
	</swiper>
</template>

<script>
	export default{
		props:['content']
	}
</script>

<style>
	.swiper{height: 388rpx;}
	.swiper-item image{height: 388rpx;width: 100%;}
	.swiper-empty{
		height: 388rpx;
		background: #f5f5f5;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #999;
		font-size: 28rpx;
	}
</style>
