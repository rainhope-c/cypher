<template>
  <el-button type=success @click="handleClick" round>Default</el-button>
</template>

<script setup>
const handleClick = () => {
  alert('响应点击');
};
</script>
