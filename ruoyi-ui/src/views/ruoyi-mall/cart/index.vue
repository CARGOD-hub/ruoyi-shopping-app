<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="用户ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入用户ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品ID" prop="productId">
        <el-input
          v-model="queryParams.productId"
          placeholder="请输入商品ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入商品名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="是否选中" prop="isChecked">
        <el-select v-model="queryParams.isChecked" placeholder="请选择" clearable>
          <el-option label="未选中" value="0" />
          <el-option label="选中" value="1" />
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
          v-hasPermi="['ruoyi-mall:cart:add']"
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
          v-hasPermi="['ruoyi-mall:cart:edit']"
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
          v-hasPermi="['ruoyi-mall:cart:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['ruoyi-mall:cart:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="cartList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="购物车ID" align="center" prop="cartId" width="100" />
      <el-table-column label="用户ID" align="center" prop="userId" width="100" />
      <el-table-column label="商品ID" align="center" prop="productId" width="100" />
      <el-table-column label="商品名称" align="center" prop="productName" min-width="150" />
      <el-table-column label="商品图片" align="center" prop="productImage" width="120">
        <template slot-scope="scope">
          <el-image v-if="scope.row.productImage" :src="scope.row.productImage" style="width: 60px; height: 60px;" fit="cover" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="商品规格" align="center" prop="sku" width="150" />
      <el-table-column label="数量" align="center" prop="cartNum" width="80" />
      <el-table-column label="单价" align="center" prop="productPrice" width="100">
        <template slot-scope="scope">
          ¥{{ scope.row.productPrice }}
        </template>
      </el-table-column>
      <el-table-column label="小计" align="center" width="120">
        <template slot-scope="scope">
          ¥{{ (scope.row.productPrice * scope.row.cartNum).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="是否选中" align="center" prop="isChecked" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.isChecked === '1' ? 'success' : 'danger'">
            {{ scope.row.isChecked === '1' ? '选中' : '未选中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
            {{ scope.row.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['ruoyi-mall:cart:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['ruoyi-mall:cart:remove']"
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

    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-if="form.cartId" label="购物车ID" prop="cartId">
          <el-input v-model="form.cartId" disabled />
        </el-form-item>
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="商品ID" prop="productId">
          <el-input v-model="form.productId" placeholder="请输入商品ID" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="商品主图" prop="productImage">
          <el-input v-model="form.productImage" placeholder="请输入图片URL" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="商品规格" prop="sku">
          <el-input v-model="form.sku" placeholder="请输入规格" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="单价" prop="productPrice">
          <el-input-number v-model="form.productPrice" :precision="2" :min="0" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="数量" prop="cartNum">
          <el-input-number v-model="form.cartNum" :min="1" :max="999" />
        </el-form-item>
        <el-form-item label="是否选中" prop="isChecked">
          <el-select v-model="form.isChecked">
            <el-option label="未选中" value="0" />
            <el-option label="选中" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCart, getCart, delCart, updateCart, addCart } from "@/api/ruoyi-mall/cart"

export default {
  name: "Cart",
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      cartList: [],
      title: "",
      open: false,
      isEdit: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        productId: null,
        productName: null,
        isChecked: null,
      },
      form: {},
      rules: {
        userId: [
          { required: true, message: "用户ID不能为空", trigger: "blur" }
        ],
        productId: [
          { required: true, message: "商品ID不能为空", trigger: "blur" }
        ],
        cartNum: [
          { required: true, message: "数量不能为空", trigger: "blur" }
        ],
        isChecked: [
          { required: true, message: "是否选中不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "状态不能为空", trigger: "blur" }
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
      listCart(this.queryParams).then(response => {
        this.cartList = response.rows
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
        cartId: null,
        userId: null,
        productId: null,
        productName: null,
        productImage: null,
        sku: null,
        cartNum: 1,
        productPrice: null,
        isChecked: "1",
        status: "0",
        createTime: null,
        updateTime: null
      }
      this.isEdit = false
      this.resetForm("form")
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
      this.ids = selection.map(item => item.cartId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "新增购物车"
      this.isEdit = false
    },
    handleUpdate(row) {
      this.reset()
      const cartId = row.cartId || this.ids
      getCart(cartId).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改购物车"
        this.isEdit = true
      })
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.cartId) {
            updateCart(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addCart(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      const cartIds = row.cartId || this.ids
      this.$modal.confirm('是否确认删除购物车编号为"' + cartIds + '"的数据项？').then(function() {
        return delCart(cartIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    handleExport() {
      this.download('ruoyi-mall/cart/export', {
        ...this.queryParams
      }, `cart_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>