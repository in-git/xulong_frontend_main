<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="" prop="stationName">
        <el-input
          v-model="queryParams.stationName"
          placeholder="请输入基站名称/id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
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
          v-hasPermi="['station:station:add']"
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
          v-hasPermi="['station:station:edit']"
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
          v-hasPermi="['station:station:remove']"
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
          v-hasPermi="['station:station:export']"
          >导出</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="openPriceTagModal"
          v-hasPermi="['station:station:export']"
          >绑定价签</el-button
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
      :data="stationList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        label="Id"
        align="center"
        prop="stationId"
        v-if="columns[0].visible"
      />
      <el-table-column
        label="基站ID"
        align="center"
        prop="stationNum"
        v-if="columns[1].visible"
      />
      <el-table-column
        label="基站名称"
        align="center"
        prop="stationName"
        v-if="columns[2].visible"
      />
      <el-table-column
        label="基站IP"
        align="center"
        prop="stationIp"
        v-if="columns[3].visible"
      />
      <el-table-column
        label="MAC地址"
        align="center"
        prop="mac"
        v-if="columns[4].visible"
      />
      <el-table-column
        label="状态"
        align="center"
        prop="status"
        :formatter="statusFormat"
        v-if="columns[5].visible"
      />
      <el-table-column
        label="入库时间"
        align="center"
        prop="createTime"
        width="180"
        v-if="columns[8].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="信号范围内价签"
        align="center"
        prop="rangeTag"
        v-if="columns[6].visible"
      />
      <el-table-column
        label="下发数据"
        align="center"
        prop="sendTimes"
        v-if="columns[7].visible"
      />
      <el-table-column
        label="现存数据"
        align="center"
        prop="retainSend"
        v-if="columns[9].visible"
      />
      <el-table-column
        label="操作"
        align="center"
        width="160"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleClean(scope.row)"
            >清除数据</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['station:station:edit']"
            >修改</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['station:station:remove']"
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

    <!-- 添加或修改基站管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <!--      <el-button v-if="form.stationId == undefined" type="primary" size="small" :loading="searching" @click="toSearch">区域网搜索</el-button>-->
      <el-table
        v-if="form.stationId == undefined"
        ref="singleTable"
        :data="tableData"
        highlight-current-row
        @row-click="handleCurrentChange"
        height="200"
        style="width: 100%; margin-bottom: 20px"
      >
        <el-table-column type="index" width="50"> </el-table-column>
        <el-table-column property="stationNum" label="ID" width="120">
        </el-table-column>
        <el-table-column property="stationIp" label="IP" width="120">
        </el-table-column>
        <el-table-column property="mac" label="硬件编号"> </el-table-column>
      </el-table>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="基站ID" prop="stationNum">
          <el-input v-model="form.stationNum" placeholder="请输入基站ID" />
        </el-form-item>
        <el-form-item label="基站名称" prop="stationName">
          <el-input v-model="form.stationName" placeholder="请输入基站名称" />
        </el-form-item>
        <el-form-item label="基站IP" prop="stationIp">
          <el-input v-model="form.stationIp" placeholder="请输入基站IP" />
        </el-form-item>
        <el-form-item label="硬件编号" prop="mac">
          <el-input v-model="form.mac" placeholder="请输入MAC地址" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog center :visible.sync="bindingPriceTag" width="800px" lock-scroll>
      <div class="binding">
        <el-table
          :data="priceTagList"
          style="width: 100%"
          @selection-change="priceTagSelectionChange"
        >
          <el-table-column type="selection"></el-table-column>
          <el-table-column prop="tagCode" label="价签ID"> </el-table-column>
          <el-table-column prop="imgSrc" label="价签图片">
            <template slot-scope="scope">
           <el-image :src="scope.row.imgSrc" alt="" width="60px" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="scope">
                选择
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div slot="title" class="flex justify-between">
        <div>绑定价签</div>
      </div>
      <div slot="footer">
        <div class="text-right w-100">
          <el-button type="primary" size="small" @click="save">保存</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import data from "./data";
export default {
  mixins: [data],
};
</script>
<style lang="scss" scoped>
.binding {
  max-height: 600px;
  overflow-y: scroll;
}
</style>
