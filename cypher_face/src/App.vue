<script setup>
import NavBar from "@/components/NavBar.vue";
import TimeNotification from "@/components/TimeNotification.vue";
</script>

<template>
  <div class="app">
    <TimeNotification/>
    <NavBar />
    <RouterView></RouterView>
  </div>
</template>

<style>
.app {
  min-height: 100vh;
}
</style>
