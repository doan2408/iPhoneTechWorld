<template>
  <div class="failure-container">
    <h1>Đăng nhập thất bại</h1>
    <p>Vui lòng thử lại hoặc chọn phương thức đăng nhập khác.</p>
    <router-link to="/">Quay về trang chủ</router-link>
  </div>
</template>

<script setup>
// Bạn có thể thêm logic xử lý lỗi tại đây nếu cần
</script>

<style scoped>
.failure-container {
  text-align: center;
  margin-top: 50px;
}
</style>
