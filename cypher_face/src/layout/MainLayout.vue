<!-- src/layouts/MainLayout.vue -->
<template>
  <div class="app">
    <TimeNotification/>
    <NavBar />
    <RouterView />
  </div>
</template>

<script setup>
import NavBar from "@/components/NavBar.vue";
import TimeNotification from "@/components/TimeNotification.vue";
</script>

<style scoped>
.app {
  height: 800px;
}
</style>