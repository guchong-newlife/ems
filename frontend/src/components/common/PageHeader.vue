<template>
  <div class="page-header">
    <h2>{{ title }}</h2>
  </div>
</template>

<script setup lang="ts">
defineProps<{ title: string }>()
</script>

<style scoped lang="scss">
.page-header {
  margin-bottom: 20px;
  h2 {
    margin: 0;
    font-size: 20px;
    color: #303133;
    font-weight: 600;
  }
}
</style>
