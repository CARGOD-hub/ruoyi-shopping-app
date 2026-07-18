<template>
	<view>
		<uni-section title="基本用法" type="line">
			<view class="example">
				<uni-forms ref="baseForm" :model="addressData" labelWidth="80px">
					<uni-forms-item label="用户id" required>
						<uni-easyinput v-model="addressData.uid" placeholder="请输入用户id" />
					</uni-forms-item>
					<uni-forms-item label="收货人姓名" required>
						<uni-easyinput v-model="addressData.realName" placeholder="请输入收货人姓名" />
					</uni-forms-item>
					<uni-forms-item label="收货人电话" required>
						<uni-easyinput v-model="addressData.phone" placeholder="请输入收货人电话" />
					</uni-forms-item>
					<uni-forms-item label="省" required>
						<uni-easyinput v-model="addressData.province" placeholder="请输入省份" />
					</uni-forms-item>
					<uni-forms-item label="市" required>
						<uni-easyinput v-model="addressData.city" placeholder="请输入城市" />
					</uni-forms-item>
					<uni-forms-item label="区" required>
						<uni-easyinput v-model="addressData.district" placeholder="请输入区县" />
					</uni-forms-item>
					<uni-forms-item label="详细地址" required>
						<uni-easyinput type="textarea" v-model="addressData.detail" placeholder="请输入详细地址" />
					</uni-forms-item>
					<uni-forms-item label="邮编">
						<uni-easyinput v-model="addressData.postCode" placeholder="请输入邮编" />
					</uni-forms-item>
					<uni-forms-item label="经度">
						<uni-easyinput v-model="addressData.longitude" placeholder="请输入经度" />
					</uni-forms-item>
					<uni-forms-item label="纬度">
						<uni-easyinput v-model="addressData.latitude" placeholder="请输入纬度" />
					</uni-forms-item>
					<uni-forms-item label="是否默认">
						<uni-easyinput v-model="addressData.isDefault" placeholder="请输入是否默认" />
					</uni-forms-item>
				</uni-forms>
			</view>
		</uni-section>
		<button @click="update">修改</button>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				addressData: {
					id: null,
					uid: "",
					realName: "",
					phone: "",
					province: "",
					city: "",
					cityId: null,
					district: "",
					detail: "",
					postCode: "",
					longitude: "",
					latitude: "",
					isDefault: "",
					isDel: null,
					createTime: null,
					updateTime: null
				},
				addressId: null
			}
		},
		onLoad(options) {
			if (options && options.id) {
				this.addressId = options.id
				this.getData()
			}
		},
		methods: {
			update() {
				uni.request({
					url: "http://localhost/dev-api/app/ruoyi-mall/address",
					method: "PUT",
					data: this.addressData,
					success: (res) => {
						console.log(res);
						uni.navigateBack()
					},
					fail: (err) => {
						console.error(err);
					},
				});
			},
			getData() {
				uni.request({
					url: "http://localhost/dev-api/app/ruoyi-mall/address/" + this.addressId,
					method: "GET",
					success: (res) => {
						console.log(res.data.data);
						this.addressData = res.data.data
					},
					fail: (err) => {
						console.error(err);
					},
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