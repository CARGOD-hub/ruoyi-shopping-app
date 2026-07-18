<template>
	<view class="container">
		<view v-for="(data,index) in gategoryData">
			{{data.categoryId}}--{{data.categoryName}}--{{data.createTime}}
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				gategoryData:[],
				url:"http://localhost/dev-api/app/ruoyi-mall/category/list?pageNum=1&pageSize=10"
			}
		},
		onLoad() {
			this.getData()
		},
		methods: {
			getData(){
				uni.request({
				    url: "http://localhost/dev-api/app/ruoyi-mall/category/list?pageNum=1&pageSize=10", //仅为示例，并非真实接口地址。
					method:'GET',
				    success: (res) => {
				        console.log("接受数据", res);
				        this.gategoryData = res.data.rows;
						console.log("分类数据", JSON.stringify(this.gategoryData) );
				    }
				});
			}
		}
	}
</script>

<style>
	.container {
		padding: 20px;
		font-size: 14px;
		line-height: 24px;
	}
</style>
