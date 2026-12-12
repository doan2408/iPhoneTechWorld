<template>
  <header class="site-header-wrap">
    <ClientHeader />
  </header>

  <main class="page-content">
    <router-view />
  </main>

  <Footer />
</template>

<script setup>
import ClientHeader from '@/components/Client/DefaultHeader.vue'
import Footer from '@/components/Client/Footer.vue'
</script>

<style scoped>
.site-header-wrap {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
}

/* 2-tier header: 56px top + 42px nav = 98px */
.page-content {
  margin-top: 98px;
}
</style>
