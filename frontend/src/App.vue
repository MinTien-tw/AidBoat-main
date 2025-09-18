<script setup>
import { RouterLink } from "vue-router";
</script>

<template>
  <div id="app">
    <RouterView />
  </div>
</template>

<style>
/* 全局樣式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body {
  margin: 0;
  padding: 0;
  background-color: #efffa9 !important;
  height: 100%;
  overflow-x: hidden;
}

#app {
  height: 100vh;
  background-color: #efffa9;
}
</style>
