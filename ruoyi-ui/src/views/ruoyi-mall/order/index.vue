<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="订单编号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="请输入订单编号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="下单用户ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入下单用户ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="收货人" prop="receiverName">
        <el-input
          v-model="queryParams.receiverName"
          placeholder="请输入收货人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择" clearable>
          <el-option label="待付款" value="0" />
          <el-option label="已付款" value="1" />
          <el-option label="已发货" value="2" />
          <el-option label="已完成" value="3" />
          <el-option label="已取消" value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['ruoyi-mall:order:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['ruoyi-mall:order:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['ruoyi-mall:order:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['ruoyi-mall:order:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单ID" align="center" prop="orderId" width="100" />
      <el-table-column label="订单编号" align="center" prop="orderNo" width="180" />
      <el-table-column label="下单用户ID" align="center" prop="userId" width="120" />
      <el-table-column label="订单总金额" align="center" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.totalPrice }}
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType" width="100">
        <template slot-scope="scope">
          <el-tag :type="getPayTypeTagType(scope.row.payType)">
            {{ getPayTypeText(scope.row.payType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="收货人" align="center" prop="receiverName" width="100" />
      <el-table-column label="收货电话" align="center" prop="receiverPhone" width="140" />
      <el-table-column label="收货地址" align="center" prop="receiverAddress" min-width="200" />
      <el-table-column label="订单状态" align="center" prop="status" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row)"
            v-hasPermi="['ruoyi-mall:order:query']"
          >详情</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['ruoyi-mall:order:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['ruoyi-mall:order:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="form.orderId" label="订单ID" prop="orderId">
          <el-input v-model="form.orderId" disabled />
        </el-form-item>
        <el-form-item label="订单编号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="请输入订单编号" />
        </el-form-item>
        <el-form-item label="下单用户ID" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入下单用户ID" />
        </el-form-item>
        <el-form-item label="订单总金额" prop="totalPrice">
          <el-input-number v-model="form.totalPrice" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="支付方式" prop="payType">
          <el-select v-model="form.payType">
            <el-option label="未支付" value="0" />
            <el-option label="微信支付" value="1" />
            <el-option label="支付宝" value="2" />
            <el-option label="银行卡" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" placeholder="请输入收货人" />
        </el-form-item>
        <el-form-item label="收货电话" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" placeholder="请输入收货电话" />
        </el-form-item>
        <el-form-item label="收货地址" prop="receiverAddress">
          <el-input v-model="form.receiverAddress" type="textarea" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="订单状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="待付款" value="0" />
            <el-option label="已付款" value="1" />
            <el-option label="已发货" value="2" />
            <el-option label="已完成" value="3" />
            <el-option label="已取消" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="商品明细">
          <el-table :data="form.items" border style="width: 100%" @row-click="handleRowClick">
            <el-table-column label="商品ID" prop="productId" width="100">
              <template slot-scope="scope">
                <el-input v-model="scope.row.productId" placeholder="请输入商品ID" />
              </template>
            </el-table-column>
            <el-table-column label="商品名称" prop="productName" min-width="200">
              <template slot-scope="scope">
                <el-input v-model="scope.row.productName" placeholder="请输入商品名称" />
              </template>
            </el-table-column>
            <el-table-column label="商品图片" prop="productImage" width="200">
              <template slot-scope="scope">
                <el-input v-model="scope.row.productImage" placeholder="请输入商品图片URL" />
              </template>
            </el-table-column>
            <el-table-column label="单价" prop="productPrice" width="100">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.productPrice" :precision="2" :min="0" />
              </template>
            </el-table-column>
            <el-table-column label="数量" prop="quantity" width="80">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template slot-scope="scope">
                <span>¥{{ (scope.row.productPrice || 0) * (scope.row.quantity || 0) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template slot-scope="scope">
                <el-button type="text" icon="el-icon-delete" size="mini" @click="removeItem(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="text" icon="el-icon-plus" size="small" @click="addItem" style="margin-top: 10px;">添加商品</el-button>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="订单详情" :visible.sync="viewOpen" width="700px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ viewForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(viewForm.status)">{{ getStatusText(viewForm.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单用户ID">{{ viewForm.userId }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ getPayTypeText(viewForm.payType) }}</el-descriptions-item>
        <el-descriptions-item label="订单总金额" :span="2">¥{{ viewForm.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ viewForm.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="收货电话">{{ viewForm.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ viewForm.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="下单时间" :span="2">{{ viewForm.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="viewForm.items || []" border>
        <el-table-column label="商品ID" prop="productId" width="100" />
        <el-table-column label="商品名称" prop="productName" min-width="200" />
        <el-table-column label="商品图片" width="100">
          <template slot-scope="scope">
            <el-image v-if="scope.row.productImage" :src="scope.row.productImage" style="width: 60px; height: 60px;" fit="cover" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="单价">
          <template slot-scope="scope">¥{{ scope.row.productPrice }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="quantity" width="80" />
        <el-table-column label="小计">
          <template slot-scope="scope">¥{{ scope.row.subtotal }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from "@/api/ruoyi-mall/order"

export default {
  name: "Order",
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      orderList: [],
      title: "",
      open: false,
      viewOpen: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: null,
        userId: null,
        receiverName: null,
        status: null,
      },
      form: {},
      viewForm: {},
      rules: {
        orderNo: [
          { required: true, message: "订单编号不能为空", trigger: "blur" }
        ],
        userId: [
          { required: true, message: "用户ID不能为空", trigger: "blur" }
        ],
        receiverName: [
          { required: true, message: "收货人不能为空", trigger: "blur" }
        ],
        receiverPhone: [
          { required: true, message: "收货电话不能为空", trigger: "blur" }
        ],
        receiverAddress: [
          { required: true, message: "收货地址不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        orderId: null,
        orderNo: null,
        userId: null,
        totalPrice: 0,
        payType: "0",
        receiverName: null,
        receiverPhone: null,
        receiverAddress: null,
        status: "0",
        remark: null,
        createTime: null,
        updateTime: null,
        items: []
      }
      this.resetForm("form")
    },
    addItem() {
      this.form.items.push({
        orderItemId: null,
        productId: null,
        productName: null,
        productImage: null,
        productPrice: 0,
        quantity: 1,
        subtotal: 0
      })
    },
    removeItem(index) {
      this.form.items.splice(index, 1)
    },
    handleRowClick(row) {
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.orderId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "新增订单"
    },
    handleUpdate(row) {
      this.reset()
      const orderId = row.orderId || this.ids
      getOrder(orderId).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改订单"
      })
    },
    handleView(row) {
      getOrder(row.orderId).then(response => {
        this.viewForm = response.data
        this.viewOpen = true
      })
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.orderId) {
            updateOrder(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addOrder(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      const orderIds = row.orderId || this.ids
      this.$modal.confirm('是否确认删除订单编号为"' + orderIds + '"的数据项？').then(function() {
        return delOrder(orderIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    handleExport() {
      this.download('ruoyi-mall/order/export', {
        ...this.queryParams
      }, `order_${new Date().getTime()}.xlsx`)
    },
    getStatusText(status) {
      const map = {
        '0': '待付款',
        '1': '已付款',
        '2': '已发货',
        '3': '已完成',
        '4': '已取消'
      }
      return map[status] || '未知'
    },
    getStatusTagType(status) {
      const map = {
        '0': 'warning',
        '1': 'success',
        '2': 'info',
        '3': '',
        '4': 'danger'
      }
      return map[status] || ''
    },
    getPayTypeText(payType) {
      const map = {
        '0': '未支付',
        '1': '微信支付',
        '2': '支付宝',
        '3': '银行卡'
      }
      return map[payType] || '未知'
    },
    getPayTypeTagType(payType) {
      const map = {
        '0': 'danger',
        '1': 'success',
        '2': 'primary',
        '3': 'info'
      }
      return map[payType] || ''
    }
  }
}
</script>