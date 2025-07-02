<template>
  <div v-if="modelValue" class="add-form-overlay">
    <div class="add-form-container">
      <h2>添加测试新闻</h2>
      <el-form label-position="top">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.from" />
        </el-form-item>
        <el-form-item label="URL">
          <el-input v-model="form.url" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input type="textarea" v-model="form.summary" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">提交</el-button>
          <el-button @click="close">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue';

// const props = defineProps({
//   modelValue: Boolean
// });

const emit = defineEmits(['update:modelValue', 'success']);

const form = reactive({
  title: '',
  from: '',
  url: '',
  summary: ''
});

const submit = () => {
  console.log("提交新闻:", form);
  emit('success');
  emit('update:modelValue', false);
};

const close = () => {
  emit('update:modelValue', false);
};
</script>

<style scoped>
.add-form-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.add-form-container {
  background: white;
  padding: 20px;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
}
</style>
