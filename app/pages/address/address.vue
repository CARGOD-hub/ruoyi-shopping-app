<template>
	<view class="page">
		<view class="card" v-for="(item, index) in addressData" :key="item.id">
			<view class="card-header">
				<text class="id">ID: {{ item.id }}</text>
				<text v-if="item.isDefault == 1" class="default-tag">默认地址</text>
			</view>
			<view class="card-body">
				<view class="contact-row">
					<text class="name">{{ item.realName || '未填写' }}</text>
					<text class="phone">{{ item.phone || '未填写' }}</text>
				</view>
				<view class="address-row">
					<text class="label">收货地址：</text>
					<text class="address">
						{{ item.province || '' }}
						{{ item.city || '' }}
						{{ item.district || '' }}
						{{ item.detail || '' }}
					</text>
				</view>
				<view class="extra-row">
					<text v-if="item.postCode" class="extra">邮编：{{ item.postCode }}</text>
					<text v-if="item.longitude && item.latitude" class="extra">坐标：{{ item.longitude }},{{ item.latitude }}</text>
				</view>
				<view class="time-row">
					<text class="time">创建时间：{{ item.createTime }}</text>
				</view>
			</view>
			<view class="card-footer">
				<view class="btn btn-edit" @click="goEdit(item.id)">修改</view>
				<view class="btn btn-delete" @click="goDel(item.id)">删除</view>
			</view>
		</view>
		<view class="add-btn" @click="jump">新增地址</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				addressData: []
			}
		},
		onLoad() {

		},
		onShow() {
			this.getData()
		},
		methods: {
			jump() {
				uni.navigateTo({
					url: "/pages/address/addaddress"
				})
			},
			goEdit(id) {
				uni.navigateTo({
					url: "/pages/address/editAddress?id=" + id
				})
			},
			goDel(id) {
				uni.showModal({
					title: '提示',
					content: '确定要删除吗？',
					success: (res) => {
						if (res.confirm) {
							uni.request({
								url: "http://localhost/dev-api/app/ruoyi-mall/address/" + [id],
								method: "DELETE",
								success: (res) => {
									console.log(res);
									this.getData()
									uni.showToast({ title: '删除成功' })
								},
								fail: (err) => {
									console.error(err);
								},
							});
						}
					}
				})
			},
			getData() {
				uni.request({
					url: "http://localhost/dev-api/app/ruoyi-mall/address/list?pageNum=1&pageSize=100",
					method: "GET",
					success: (res) => {
						console.log(res.data.rows);
						this.addressData = res.data.rows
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
.page {
	padding: 15px;
	background: #f5f5f5;
	min-height: 100vh;
}
.card {
	background: #fff;
	border-radius: 10px;
	padding: 15px;
	margin-bottom: 15px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.card-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding-bottom: 10px;
	border-bottom: 1px solid #f0f0f0;
	margin-bottom: 12px;
}
.id {
	font-size: 12px;
	color: #999;
}
.default-tag {
	font-size: 12px;
	color: #007aff;
	background: #e6f4ff;
	padding: 2px 8px;
	border-radius: 10px;
}
.contact-row {
	display: flex;
	gap: 15px;
	margin-bottom: 10px;
}
.name {
	font-size: 16px;
	font-weight: bold;
	color: #333;
}
.phone {
	font-size: 14px;
	color: #666;
}
.address-row {
	display: flex;
	flex-wrap: wrap;
}
.label {
	font-size: 13px;
	color: #999;
	flex-shrink: 0;
}
.address {
	font-size: 14px;
	color: #333;
	line-height: 1.6;
}
.extra-row {
	display: flex;
	gap: 15px;
	margin-top: 8px;
}
.extra {
	font-size: 12px;
	color: #999;
}
.time-row {
	margin-top: 8px;
}
.time {
	font-size: 12px;
	color: #bbb;
}
.card-footer {
	display: flex;
	gap: 10px;
	margin-top: 12px;
	padding-top: 10px;
	border-top: 1px solid #f0f0f0;
}
.btn {
	flex: 1;
	text-align: center;
	padding: 10px;
	border-radius: 6px;
	font-size: 14px;
}
.btn-edit {
	background: #f5f5f5;
	color: #333;
}
.btn-delete {
	background: #fff0f0;
	color: #ff4d4f;
}
.add-btn {
	background: #007aff;
	color: #fff;
	text-align: center;
	padding: 15px;
	border-radius: 10px;
	font-size: 16px;
	font-weight: bold;
	margin-top: 10px;
}
</style>