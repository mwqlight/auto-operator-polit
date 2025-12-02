<template>
  <div class="error-container">
    <div class="error-content">
      <div class="error-code">404</div>
      <div class="error-title">页面不存在</div>
      <div class="error-description">
        抱歉，您访问的页面不存在或已被移除
      </div>
      <div class="error-actions">
        <q-btn
          color="secondary"
          label="返回首页"
          class="cyber-button"
          @click="goHome"
        />
        <q-btn
          flat
          color="secondary"
          label="返回上一页"
          @click="goBack"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/dashboard')
}

const goBack = () => {
  router.go(-1)
}
</script>

<style lang="scss" scoped>
.error-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #0a0e2a 0%, #00334a 100%);
  position: relative;
  overflow: hidden;
}

.error-content {
  text-align: center;
  max-width: 600px;
  padding: $spacing-xl;
}

.error-code {
  font-size: 120px;
  font-weight: 700;
  color: $secondary;
  text-shadow: 0 0 20px rgba(0, 243, 255, 0.5);
  margin-bottom: $spacing-md;
  line-height: 1;
}

.error-title {
  font-size: 32px;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: $spacing-md;
}

.error-description {
  font-size: $font-size-md;
  color: $text-secondary;
  margin-bottom: $spacing-xl;
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: $spacing-md;
}
</style>