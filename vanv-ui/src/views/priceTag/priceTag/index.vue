<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
    >
      <el-form-item label prop="tagCode">
        <el-input
          v-model="queryParams.tagCode"
          placeholder="请输入价签ID"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label prop="tagResolution">
        <el-select
          v-model="queryParams.tagResolution"
          placeholder="请选择价签分辨率(尺寸)"
          clearable
          size="small"
        >
          <el-option
            v-for="dict in tagResolutionOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择价签状态"
          clearable
          size="small"
        >
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >搜索</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >重置</el-button
        >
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
          v-hasPermi="['priceTag:priceTag:add']"
          >新增</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['priceTag:priceTag:edit']"
          >修改</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['priceTag:priceTag:remove']"
          >删除</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-upload2"
          size="mini"
          @click="handleImport"
          v-hasPermi="['priceTag:priceTag:import']"
          >批量新增</el-button
        >
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="columns"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="priceTagList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column
        fixed="left"
        type="selection"
        width="50"
        align="center"
      />
      <el-table-column type="index" :index="tableIndex" width="30" />
      <el-table-column
        label="价签Id"
        align="center"
        prop="tagId"
        v-if="columns[0].visible"
      />
      <el-table-column
        label="价签ID"
        align="center"
        prop="tagCode"
        v-if="columns[1].visible"
        width="100px"
      />
      <el-table-column
        label="绑定商品"
        align="center"
        prop="goodsName"
        v-if="columns[2].visible"
        width="130px"
      />
      <el-table-column
        label="MAC地址"
        align="center"
        prop="mac"
        v-if="columns[3].visible"
        width="160px"
      />
      <el-table-column
        label="价签分辨率(尺寸)"
        align="center"
        prop="tagResolution"
        :formatter="resolutionFormat"
        v-if="columns[4].visible"
        width="180px"
      />
      <el-table-column
        label="价签颜色"
        align="center"
        prop="tagColor"
        :formatter="tagColorFormat"
        v-if="columns[5].visible"
      />
      <el-table-column
        label="绑定时间"
        align="center"
        prop="bindingTime"
        width="180"
        v-if="columns[6].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.bindingTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="最近更新时间"
        align="center"
        prop="lastUpdateTime"
        width="180"
        v-if="columns[7].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.lastUpdateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        fixed="right"
        label="价签状态"
        align="center"
        prop="status"
        :formatter="statusFormat"
        v-if="columns[8].visible"
      />
      <el-table-column
        fixed="right"
        label="操作"
        align="center"
        class-name="small-padding fixed-width"
        width="230px"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['priceTag:priceTag:edit']"
            >修改</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-document-checked"
            @click="handleGoodsBind(scope.row)"
            v-hasPermi="['priceTag:priceTag:bind']"
            >绑定</el-button
          >

          <el-button
            size="mini"
            type="text"
            icon="el-icon-document-delete"
            @click="handleGoodsUntie(scope.row)"
            v-hasPermi="['priceTag:priceTag:untie']"
            :disabled="scope.row.goodsId == null"
            >解绑</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['priceTag:priceTag:remove']"
            >删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改价签管理对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      append-to-body
      width="1200px"
      @closed="updateMode = true"
    >
      <el-row v-if="updateMode">
        <el-col>
          <el-form ref="form" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="价签ID" prop="tagCode">
              <el-input
                v-model="form.tagCode"
                placeholder="请输入价签ID"
                size="small"
                :disabled="!isEdit"
              />
            </el-form-item>
            <el-form-item label="价签分辨率" prop="tagResolution">
              <el-select
                v-model="form.tagResolution"
                placeholder="请选择价签分辨率"
                clearable
                size="small"
                style="width: 100%"
                :disabled="!isEdit"
              >
                <el-option
                  v-for="dict in tagResolutionOptions"
                  :key="dict.dictValue"
                  :label="dict.dictLabel"
                  :value="dict.dictValue"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="价签颜色" prop="tagColor">
              <el-select
                v-model="form.tagColor"
                placeholder="请选择价签颜色"
                clearable
                size="small"
                style="width: 100%"
                :disabled="!isEdit"
              >
                <el-option
                  v-for="dict in tagColorOptions"
                  :key="dict.dictValue"
                  :label="dict.dictLabel"
                  :value="dict.dictValue"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="备注" prop="remark" v-if="isEdit">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入内容"
              />
            </el-form-item>
            <el-form-item label="绑定商品" prop="goodsId" v-if="!isEdit">
              <el-select
                v-model="form.goodsId"
                filterable
                clearable
                placeholder="请选择商品"
                style="width: 100%"
                size="small"
                @change="goodsChange"
              >
                <el-option
                  v-for="item in goodsOptions"
                  :key="item.goodsId"
                  :label="item.goodsName"
                  :value="item.goodsId"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item
              label="价签模板"
              prop="remark"
              v-if="!isEdit"
              hidden="true"
            >
              <imageUpload v-model="form.tagPhoto" />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>

      <el-row v-else>
        <!-- 图形显示 -->
        <el-col>
          <!-- 价签信息 -->
          <div class="pb-2 tag-title">
            <div class="info-card">
              <div class="info">
                <span>价签ID</span>
                <span>{{ form.tagCode }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info">
                <span>价签分辨率</span>
                <span>{{
                  resolutionFormat({ tagResolution: form.tagResolution })
                }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info">
                <span>价签颜色</span>
                <span>{{ tagColorFormat({ tagColor: form.tagColor }) }}</span>
              </div>
            </div>
          </div>

          <el-row align="middle" justify="between">
            <el-col :span="12">
              <div>
                <div
                  class="h-100 text-link"
                  @click="goto"
                  v-show="!!this.form.templateId"
                >
                  编辑模板
                </div>
                <div>
                  <el-form
                    ref="form"
                    :model="form"
                    :rules="rules"
                    label-width="100px"
                  >
                    <el-form-item label="绑定商品" prop="goodsId" class="py-2">
                      <el-select
                        v-model="form.goodsId"
                        filterable
                        clearable
                        placeholder="请选择商品"
                        style="width: 100%"
                        size="large"
                        @change="goodsChange"
                      >
                        <el-option
                          v-for="item in goodsOptions"
                          :key="item.createTime"
                          :label="item.goodsName"
                          :value="item.goodsId"
                        ></el-option>
                      </el-select>
                    </el-form-item>
                  </el-form>
                </div>
              </div>
            </el-col>
          </el-row>
          <!--  -->
          <div class="d-flex" v-loading="preivewLoading">
            <div class="template-list" v-if="comTemplateList.length > 0">
              <ul
                class="p-0 m-0"
                @scroll="nextTemplateList"
                ref="nextTemplateList"
              >
                <li
                  v-for="(v, k) in comTemplateList"
                  :key="k"
                  class="d-flex align-items-center mr-2 mb-2 x-btn"
                  :class="{ active: form.templateId == v.templateId }"
                  @click="selectModal(v, k)"
                >
                  <div class="text-center flex text-truncate template-info">
                    <div class="text-left d-flex justify-content-between">
                      <div>
                        <div class="text-bold template-title">
                          {{ v.templateName }}
                        </div>
                      </div>
                      <div class="text-right">
                        {{ tagColorFormat({ tagColor: v.templateColor }) }}
                      </div>
                    </div>
                    <div
                      class="mt-3 d-flex justify-content-between align-items-center"
                    >
                      <span>{{
                        resolutionFormat({
                          tagResolution: v.templateResolution,
                        })
                      }}</span>
                      <i class="el-icon-caret-right"></i>
                    </div>
                  </div>
                </li>
              </ul>
            </div>
            <div v-else class="empty-template">
              <img src="../priceTemplate/image/empty.svg" width="100px" />
              <div class="mt-4">没有对应的模板</div>
            </div>
            <!--
              *********
              **预览图**
              *********
            -->
            <div class="flex pl-4">
              <div class="text-center image-area">
                <img id="preview" :src="previewImage" draggable="false" />
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <div slot="footer" class="dialog-footer">
        <el-button type="text" @click="getImage">生成图片</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 导入 -->
    <el-dialog
      :title="upload.title"
      :visible.sync="upload.open"
      width="400px"
      append-to-body
    >
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="
          upload.url +
          '?updateSupport=' +
          upload.updateSupport +
          '&utype=' +
          upload.utype
        "
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或
          <em>点击上传</em>
        </div>
        <div class="el-upload__tip" slot="tip">
          <el-checkbox
            v-model="upload.updateSupport"
          />是否更新已经存在的价签数据
          <el-link type="info" style="font-size: 12px" @click="downTemplate"
            >下载模板</el-link
          >
        </div>
        <div class="el-upload__tip" style="color: red" slot="tip">
          提示：仅允许导入“xls”或“xlsx”格式文件！
        </div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>

    <div class="draw-core">
      <draw-core
        :templateJSON="jsonWidthData"
        :stageConfig="stageConfig"
        v-show="true"
      ></draw-core>
    </div>
    <!-- 生成二维码 -->
    <img id="renderQrcode" ref="qrCodeUrl" hidden />
    <!-- 条形码 -->
    <img draggable="false" id="renderBarcode" hidden />
  </div>
</template>

<script>
import data from "./data";
export default data;
</script>
<style scoped>
@import url("../../../assets/styles/bootstrap.min.css");
</style>

<style scoped lang="scss">
.template-list {
  flex-basis: 340px;
  height: 100%;
  overflow-y: auto;
  max-height: 400px;
  ul {
    max-height: 400px;
    height: 100%;
  }
}

.active {
  .template-info {
    background-color: #ef476f !important;
  }
}

.template-info {
  background-color: #108bb3;
  color: white;
  border-radius: var(--border-radius);
  padding: 10px;
  position: relative;

  .template-title {
    font-size: 16px;
  }

  &::after {
    content: "";
    display: block;
    position: absolute;
    top: 0;
    width: 50px;
    height: 50px;
    border-radius: 50%;
    box-shadow: 50px 50px 0 -15px #0000001a, 230px 0 0 5px #c9c9c966;
  }
}

.tag-title {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  column-gap: 20px;
}

.info-card {
  min-height: 90px;
  width: 100%;
  background-image: url("../priceTemplate/image/bgimg/card-a.png");
  background-size: cover;
  border-radius: var(--border-radius);
  padding: 5px;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  flex: 1;

  .info {
    position: absolute;
    bottom: 10px;
    left: 10%;
  }

  span {
    display: block;
    color: white;
  }

  span:last-child {
    font-size: 16px;
    font-weight: bold;
    margin-top: 10px;
  }

  span:first-child {
    color: #dddddd;
  }
}

.image-area {
  width: 100%;
  min-height: 400px;
  background-color: #f8f8f8;
  display: inline-flex;
  justify-content: center;
  align-items: center;
}

ul {
  list-style: none;

  li {
    cursor: pointer !important;
  }
}

.flex {
  flex: 1;
}

.draw-core {
  position: fixed;
  top: -1000%;
}
::v-deep .el-dialog__body {
  padding: 10px !important;
  padding-top: 0;
}
// .vueqr {
//   position: fixed;
//   top: 10000%;
// }
.empty-template {
  min-width: 250px;
  text-align: center;
}
.renderBarcode {
  position: fixed;
  top: 0;
  left: 0;
}
.text-link {
  color: #1982c4;
  cursor: pointer;
}
</style>
