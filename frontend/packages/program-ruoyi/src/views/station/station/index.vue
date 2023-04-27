<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item label="" prop="stationName">
        <el-input
          v-model="queryParams.stationName"
          :placeholder="t['请输入基站名称/id']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="status">
        <el-select
          v-model="queryParams.status"
          :placeholder="t['请选择状态']"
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
          >{{ tc["搜索"] }}
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >{{ tc["重置"] }}
        </el-button>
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
          >{{ tc["新增"] }}</el-button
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
          >{{ tc["修改"] }}
        </el-button>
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
          >{{ tc["删除"] }}
        </el-button>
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
          >{{ tc["导出"] }}
        </el-button>
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="comColumns"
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
        :label="t['基站编码']"
        align="center"
        prop="stationNum"
        v-if="columns[1].visible"
      />
      <el-table-column
        :label="t['基站名称']"
        align="center"
        prop="stationName"
        v-if="columns[2].visible"
      />
      <el-table-column
        :label="t['基站IP']"
        align="center"
        prop="stationIp"
        v-if="columns[3].visible"
      />
      <el-table-column
        :label="t['MAC地址']"
        align="center"
        prop="mac"
        v-if="columns[4].visible"
      />
      <el-table-column
        :label="t['状态']"
        align="center"
        prop="status"
        v-if="columns[5].visible"
      >
        <template slot-scope="scope">
          <span>{{ t[statusList[scope.row.status]] }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['入库时间']"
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
        :label="t['信号范围内价签']"
        align="center"
        prop="rangeTag"
        v-if="columns[6].visible"
      />
      <el-table-column
        :label="t['下发数据']"
        align="center"
        prop="sendTimes"
        v-if="columns[7].visible"
      />
      <el-table-column
        :label="t['现存数据']"
        align="center"
        prop="retainSend"
        v-if="columns[9].visible"
      />
      <el-table-column
        :label="t['操作']"
        align="center"
        width="160"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleClean(scope.row)">
            {{ t["清除数据"] }}
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['station:station:edit']"
            >{{ tc["修改"] }}
          </el-button>
          <el-button
            size="mini"
            type="text"
            @click="showBinding(scope.row)"
            v-hasPermi="['station:station:remove']"
            >{{ t["管理基站"] }}</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['station:station:remove']"
            >{{ tc["删除"] }}</el-button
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
      :prev-text="tc['上一页']"
      :next-text="tc['下一页']"
      layout="prev, pager"
    />

    <!-- 添加或修改基站管理对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="500px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-button
        v-if="form.stationId == undefined"
        type="primary"
        size="small"
        :loading="searching"
        @click="toSearch"
        >{{ t["区域网搜索"] }}</el-button
      >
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
        <el-table-column property="mac" :label="t['硬件编号']">
        </el-table-column>
      </el-table>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="t['基站ID']" prop="stationNum">
          <el-input
            v-model="form.stationNum"
            :placeholder="t['请输入基站ID']"
          />
        </el-form-item>
        <el-form-item :label="t['基站名称']" prop="stationName">
          <el-input
            v-model="form.stationName"
            :placeholder="t['请输入基站名称']"
          />
        </el-form-item>
        <el-form-item :label="t['基站IP']" prop="stationIp">
          <el-input v-model="form.stationIp" :placeholder="t['请输入基站IP']" />
        </el-form-item>
        <el-form-item :label="t['硬件编号']" prop="mac">
          <el-input v-model="form.mac" :placeholder="t['请输入MAC地址']" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">
          {{ tc["确定"] }}
        </el-button>
        <el-button @click="cancel">{{ tc["取消"] }}</el-button>
      </div>
    </el-dialog>

    <BindingVue v-if="isShowBinding" :stationNum="stationNum"></BindingVue>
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
