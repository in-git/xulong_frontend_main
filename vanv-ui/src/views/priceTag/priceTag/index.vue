<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="价签code" prop="tagCode">
        <el-input
          v-model="queryParams.tagCode"
          placeholder="请输入价签code"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="模板Id" prop="templateId">
        <el-input
          v-model="queryParams.templateId"
          placeholder="请输入模板Id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="价签分辨率" prop="tagResolution">
        <el-select
          v-model="queryParams.tagResolution"
          placeholder="请选择价签分辨率"
          clearable
          size="small"
        >
          <el-option
            :value="item.value"
            :label="item.label"
            v-for="(item, k) in resolutionList"
            :key="k"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="价签颜色" prop="tagColor">
        <el-input
          v-model="queryParams.tagColor"
          placeholder="请输入价签颜色"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <!-- <el-form-item label="价签状态" prop="status">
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
      </el-form-item> -->
      <el-form-item label="剩余电量" prop="soc">
        <el-input
          v-model="queryParams.soc"
          placeholder="请输入剩余电量"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="摄氏温度" prop="centigrade">
        <el-input
          v-model="queryParams.centigrade"
          placeholder="请输入摄氏温度"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['priceTag:priceTag:export']"
          >导出</el-button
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
      :default-sort="{ prop: 'tagCode', order: 'descending' }"
      :data="priceTagList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        label="价签Id"
        align="center"
        prop="tagId"
        v-if="columns[0].visible"
      />
      <el-table-column
        label="价签code"
        align="center"
        prop="tagCode"
        v-if="columns[1].visible"
      />
      <el-table-column
        label="商品"
        align="center"
        prop="goodsId"
        v-if="columns[2].visible"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.goodsId">已绑定</span>
          <span v-else class="text-red">未绑定</span>
        </template>
      </el-table-column>
      <el-table-column
        label="模板"
        align="center"
        prop="templateId"
        v-if="columns[3].visible"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.templateId">已绑定</span>
          <span v-else class="text-red"> 未绑定 </span>
        </template>
      </el-table-column>
      <el-table-column
        label="MAC地址"
        align="center"
        prop="mac"
        v-if="columns[4].visible"
      />
      <el-table-column
        label="价签分辨率"
        align="center"
        prop="tagResolution"
        v-if="columns[5].visible"
      >
        <template slot-scope="scope">
          <span>{{ comSize(scope.row) }}</span>
        </template>
      </el-table-column>

      <el-table-column
        label="价签颜色"
        align="center"
        prop="tagColor"
        :formatter="tagColorFormat"
        v-if="columns[6].visible"
      >
        <template slot-scope="scope">
          <span>{{ scope.row.tagColor }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="绑定时间"
        align="center"
        prop="bindingTime"
        width="180"
        v-if="columns[7].visible"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.bindingTime">
            {{ parseTime(scope.row.bindingTime) }}
          </span>
          <span v-else>空</span>
        </template>
      </el-table-column>
      <el-table-column
        label="最近更新时间"
        align="center"
        prop="lastUpdateTime"
        width="180"
        v-if="columns[8].visible"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.lastUpdateTime">{{
            parseTime(scope.row.lastUpdateTime)
          }}</span>
          <span v-else>空</span>
        </template>
      </el-table-column>
      <el-table-column
        label="最后在线时间"
        align="center"
        prop="lastOnlineTime"
        width="180"
        v-if="columns[9].visible"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.lastOnlineTime">
            {{ parseTime(scope.row.lastOnlineTime) }}
          </span>
          <span v-else>空</span>
        </template>
      </el-table-column>
      <el-table-column
        label="价签状态"
        align="center"
        prop="status"
        :formatter="statusFormat"
        v-if="columns[10].visible"
      />
      <el-table-column
        label="价签图片url"
        align="center"
        prop="imgSrc"
        v-if="columns[12].visible"
      >
        <template slot-scope="scope">
          <img
            :src="scope.row.imgSrc"
            v-if="scope.row.imgSrc"
            alt="imgSrc"
            width="100"
          />
          <span v-else>没有图片</span>
        </template>
      </el-table-column>
      <el-table-column
        label="剩余电量"
        align="center"
        prop="soc"
        v-if="columns[13].visible"
      />
      <el-table-column
        label="摄氏温度"
        align="center"
        prop="centigrade"
        v-if="columns[14].visible"
      />
      <el-table-column
        label="操作"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="$router.push('/price-template/tag-device')"
          >
            绑定下发
          </el-button>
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
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['priceTag:priceTag:remove']"
          >
            删除
          </el-button>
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
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="价签ID" prop="tagCode">
          <el-input v-model="form.tagCode" placeholder="请输入价签code" />
        </el-form-item>
        <el-form-item label="价签分辨率" prop="tagResolution">
          <el-select
            v-model="form.tagResolution"
            placeholder="请选择价签分辨率"
            clearable
            size="small"
          >
            <el-option
              :key="item.value"
              :label="item.label"
              :value="item.value"
              v-for="item in resolutionList"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价签颜色" prop="tagColor">
          <el-select
            v-model="form.tagColor"
            placeholder="请选择价签分辨率"
            clearable
            size="small"
          >
            <el-option
              :key="item.value"
              :label="item.label"
              :value="item.value"
              v-for="item in colorList"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择区域" prop="stationId">
          <el-select
            v-model="form.stationId"
            placeholder="选择区域"
            clearable
            size="small"
          >
            <el-option
              :key="item.value"
              :label="item.label"
              :value="item.value"
              v-for="item in stationList"
            />
          </el-select>
        </el-form-item>
        <!-- <el-form-item label="价签状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择价签状态">
            <el-option
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            ></el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="批量绑定模式" prop="remark">
          <el-switch v-model="batchMode.show"> </el-switch>
        </el-form-item>
        <el-form-item label="价签个数" v-if="batchMode.show">
          <el-input
            v-model.number="batchMode.number"
            placeholder="价签个数"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="warning" v-if="batchMode.show" @click="addMoreTag"
          >批量绑定</el-button
        >
        <el-button type="primary" @click="submitForm" v-else>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import data from "./data";
import "in-less";
export default data;
</script>
