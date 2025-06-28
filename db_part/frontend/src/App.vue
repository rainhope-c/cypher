<template>
  <div id="app">
    <MongoImporter />
  </div>
</template>

<script>
import MongoImporter from './components/MongoImporter.vue';

export default {
  name: 'App',
  components: {
    MongoImporter
  }
};
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  margin-top: 60px;
}
</style>