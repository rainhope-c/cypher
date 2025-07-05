<template>
  <el-form label-position="top" :model="form" label-width="120px" style="width: 100%">
    <!-- 第一行：标题 + URL -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入新闻标题" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="URL">
          <el-input v-model="form.url" placeholder="请输入新闻链接" />
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 第二行：时间 + 来源 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="发布时间">
          <el-date-picker
              v-model="form.time"
              type="datetime"
              format="YYYY年MM月DD日HH:mm"
              value-format="YYYY年MM月DD日HH:mm"
              placeholder="选择时间"
              style="width: 100%"
          />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="来源">
          <el-input v-model="form.from" placeholder="请输入新闻来源" />
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 摘要：整行 -->
    <el-form-item label="摘要">
      <el-input
          type="textarea"
          rows="3"
          v-model="form.desc"
          placeholder="请输入新闻摘要"
      />
    </el-form-item>

    <!-- 关键词 + 情感 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="关键词">
          <el-select
              v-model="form.keywords"
              multiple
              clearable
              filterable
              allow-create
              placeholder="请输入关键词（回车确认）"
              style="width: 100%"
          >
            <el-option
                v-for="(item, index) in form.keywords"
                :key="index"
                :label="item"
                :value="item"
            />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="情感">
          <el-radio-group v-model="form.sentiment">
            <el-radio-button label="正面" />
            <el-radio-button label="中性" />
            <el-radio-button label="负面" />
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 标签分类：整行 -->
    <el-form-item label="标签">
      <el-select
          v-model="form.tag"
          placeholder="请选择分类标签"
          clearable
          style="width: 100%"
      >
        <el-option label="民生" value="民生" />
        <el-option label="时政" value="时政" />
        <el-option label="财经" value="财经" />
        <el-option label="科技" value="科技" />
        <el-option label="文娱" value="文娱" />
        <el-option label="灾害" value="灾害" />
        <el-option label="环保" value="环保" />
        <el-option label="军事" value="军事" />
      </el-select>
    </el-form-item>

    <!-- 事件分析：整行 -->
    <el-form-item label="事件分析">
      <el-input
          type="textarea"
          rows="4"
          v-model="form.analysis"
          placeholder="请输入事件分析内容"
      />
    </el-form-item>

    <!-- 操作按钮：整行 -->
    <el-form-item>
      <el-button @click="cancel">取消</el-button>
      <el-button type="primary" @click="submit">提交</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive ,watch} from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

// 通信
const emit = defineEmits(['submitted', 'cancel'])

// 新闻表单结构
const form = reactive({
  title: '',
  url: '',
  time: '', // YYYY年MM月DD日HH:mm
  from: '',
  desc: '',
  keywords: [],
  sentiment: '',
  tag: '',
  analysis: ''
})

const props = defineProps({
  modelValue: Boolean,                 // 控制弹窗显示的 v-model
  initialData: Object,                // 可选，编辑时传入文章对象
  mode: {
    type: String,
    default: 'add',                   // 'add' 或 'edit'
    validator: val => ['add', 'edit'].includes(val)
  }
})

// 提交逻辑
const submit = async () => {
  if (
      !form.title ||
      !form.url ||
      !form.time ||
      !form.from ||
      !form.desc ||
      !form.sentiment ||
      !form.tag ||
      !form.analysis
  ) {
    ElMessage.error('请填写完整信息')
    return
  }

  const payload = {
    ...form,
    summary: form.desc,
    event_analysis: form.analysis
  }

  try {
    if (props.mode === 'edit') {
      // 👉 编辑模式：发送 PUT 请求
      const updatePayload = {
        title: props.initialData.title, // 原始的 title 作为查询条件
        updates: payload
      }
      await axios.put('/api/news/manager/update', updatePayload)
      ElMessage.success('新闻更新成功')
      emit('update', payload)
    } else {
      // 👉 添加模式：发送 POST 请求
      await axios.post('/api/news/manager/insert', payload)
      ElMessage.success('添加成功')
      emit('submitted', payload)
    }

    resetForm()
    emit('update:modelValue', false)

  } catch (error) {
    console.error('❌ 操作失败:', error)
    ElMessage.error('请求失败，请检查服务是否正常')
  }
}

// 重置表单
const resetForm = () => {
  form.title = ''
  form.url = ''
  form.time = ''
  form.from = ''
  form.desc = ''
  form.keywords = []
  form.sentiment = ''
  form.tag = ''
  form.analysis = ''
}

watch(
    () => props.initialData,
    (newVal) => {
      if (newVal && props.mode === 'edit') {
        Object.assign(form, newVal)
      }
    },
    { immediate: true }
)

// 取消关闭
const cancel = () => {
  resetForm()
  emit('cancel')
}
</script>