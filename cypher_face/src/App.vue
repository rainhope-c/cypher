<script setup>
import NavBar from "@/components/NavBar.vue";
</script>

<template>
  <div class="app">
    <NavBar />
   <RouterView></RouterView>
  </div>
</template>

<style>
.app {
  min-height: 100vh;
}
</style>
