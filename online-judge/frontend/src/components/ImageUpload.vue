<template>
  <div class="image-upload">
    <!-- 图片上传组件（要求1：本地上传，非URL输入） -->
    <el-upload
      class="uploader"
      :action="uploadUrl"
      :headers="headers"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="onSuccess"
      :on-error="onError"
      name="file"
      accept="image/*"
    >
      <img v-if="imageUrl" :src="fullUrl" class="preview" />
      <el-icon v-else class="uploader-icon"><Plus /></el-icon>
    </el-upload>
    <div class="tip">支持 jpg/png/gif，大小不超过 5MB</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadUrl } from '../api'
import { fileBase } from '../utils/const'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const imageUrl = computed(() => props.modelValue)
const fullUrl = computed(() => props.modelValue ? fileBase + props.modelValue : '')
const headers = computed(() => ({ Authorization: 'Bearer ' + localStorage.getItem('token') }))

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

function onSuccess(res) {
  if (res.code === 200) {
    emit('update:modelValue', res.data.url)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

function onError() {
  ElMessage.error('上传失败')
}
</script>

<style scoped>
.uploader :deep(.el-upload) {
  border: 1px dashed #c0c4cc;
  border-radius: 8px;
  cursor: pointer;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: border-color 0.2s;
}
.uploader :deep(.el-upload:hover) { border-color: #2563eb; }
.uploader-icon { font-size: 28px; color: #8c939d; }
.preview { width: 120px; height: 120px; object-fit: cover; }
.tip { font-size: 12px; color: #909399; margin-top: 6px; }
</style>
