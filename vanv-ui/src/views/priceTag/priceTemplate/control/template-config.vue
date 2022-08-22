<template>
  <!-- 统一px-3 -->
  <div class="px-3 position-relative header">
    <div class="pb-3 text-nowrap">
      <div class="text-muted text-small mb-2">
        <span class="text-red">*</span> 请输入模板名称
      </div>
      <div>
        <input
          type="text"
          v-model.lazy="template.templateName"
          size="mini"
          clearable
          placeholder="请输入模板名称"
        />
      </div>
    </div>
    <div class="pb-3">
      <div class="mt-2">
        <div>
          <div class="text-muted text-small mb-2">
            <span class="text-red">*</span> 选择模板颜色
          </div>
          <el-select
            v-model="template.colorValue"
            placeholder="请选择"
            size="mini"
            class="w-100"
          >
            <el-option
              v-for="item in colorList"
              :key="item.value"
              :label="item.dictLabel"
              :value="item.dictValue"
            >
            </el-option>
          </el-select>
        </div>
      </div>
    </div>
    <div>
      <div>
        <div class="text-muted text-small mb-2">
          <span class="text-red">*</span> 选择模板尺寸
        </div>
        <el-select
          v-model="template.sizeValue"
          placeholder="请选择"
          size="mini"
          class="w-100"
        >
          <el-option
            v-for="item in sizeList"
            :key="item.value"
            :label="item.dictLabel"
            :value="item.dictValue"
          >
          </el-option>
        </el-select>
      </div>
    </div>
    <div class="btn-submit">
      <button class="w-100 py-2" :active="true" @click="preview">提交</button>
    </div>
    <!-- 上传模板的对话框 -->
    <el-dialog
      :visible.sync="dialogVisible"
      class="center-dialog"
      width="800px"
      :destroy-on-close="true"
    >
      <template slot="title">
        <div class="dialog-title">
          <span class="text-muted">预览图</span>
          <span v-if="!isLoadFromServer">
            <span>批量更新的数据共有</span>
            [ <span class="text-primary" v-text="updateQueue.length"></span> ]
          </span>
        </div>
      </template>
      <div class="preview">
        <div class="template-info">
          <div class="text-center mr-2 preview-container py-4">
            <img class="rounded" :src="previewImageSrc"/>
          </div>
          <div class="d-flex justify-content-between flex-column">
            <!-- 模板信息 -->
            <div class="mt-5">
              <div class="text-small">模板信息</div>
              <div class="card-list mt-3">
                <div
                  class="d-flex template-detail justify-content-around py-2 mb-2"
                  v-for="(v, k) in comTemplateInfo"
                  :key="k"
                >
                  <div class="card-item d-flex">
                    <div
                      class="text-small text-muted mr-4"
                      v-text="v.text"
                    ></div>
                    <div class="text-black text-bold text-primary" v-text="v.value"></div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 提交信息 -->
            <span slot="footer" class="dialog-footer">
              <el-button
                type="primary"
                class="w-100"
                @click="submit"
                v-if="isLoadFromServer"
              >
                保存模板
              </el-button>
              <el-button
                type="primary"
                class="w-100"
                @click="batchUpdate"
                v-else
                :loading="isFinished"
              >
                批量更新
              </el-button>
            </span>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 生成二维码 -->
    <img id="renderQrcode" ref="qrCodeUrl" hidden />
    <!-- 条形码 -->
    <img draggable="false" id="renderBarcode" hidden />
  </div>
</template>

<script>
import data from "./template.config";
export default data;
</script>

<style lang="scss" scoped>
.card-list {
  display: grid;
  grid-template-columns: repeat(1, 1fr);
  column-gap: 10px;
  height: fit-content;

}


input {
  width: 163px;
  height: 31px;
  border: 1px solid #c4cddb;
  width: 100%;
  outline: none;
  height: 100%;
  color: var(--gray);
  padding: 7px;
  border-radius: 5px;
  font-size: 12px;
}

.btn-submit {
  position: absolute;
  bottom: 0;
  width: 100%;
  text-align: center;
  left: 0;
  button {
    background-color: var(--primary);
    border: none;
    cursor: pointer;
    color: white;
  }
}

.center-dialog {
  top: 5%;
  transition: none;
  ::v-deep .el-dialog__body {
    background-color: #f8f8f8;
  }
}

 .preview-container {
    border: 1px dashed #c4cddb;
    border-radius: 5px;
    display: flex;
    justify-content: center;
    align-items: center;
    min-width: 600px;
    min-height: 400px;
  }
.header {
  height: calc(100% - 10px);
  overflow: hidden;
}
.card-item {
  flex: 1;
}
.card-image{
  width: 70px;
}
</style>
