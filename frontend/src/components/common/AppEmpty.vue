<template>
  <el-empty :description="description">
    <template #image>
      <div class="empty-illustration">
        <div class="orb orb-a"></div>
        <div class="orb orb-b"></div>
        <div class="orb orb-c"></div>
      </div>
    </template>
  </el-empty>
</template>

<script setup>
defineProps({
  description: {
    type: String,
    default: '暂无数据'
  }
})
</script>

<style scoped lang="scss">
.empty-illustration {
  width: 140px;
  height: 100px;
  margin: 0 auto;
  border-radius: 16px;
  position: relative;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.18), rgba(16, 185, 129, 0.16));
  border: 1px solid rgba(99, 102, 241, 0.2);
}

.orb {
  position: absolute;
  border-radius: 999px;
}

.orb-a {
  width: 36px;
  height: 36px;
  top: 10px;
  left: 18px;
  background: rgba(99, 102, 241, 0.35);
}

.orb-b {
  width: 22px;
  height: 22px;
  top: 48px;
  right: 26px;
  background: rgba(16, 185, 129, 0.35);
}

.orb-c {
  width: 14px;
  height: 14px;
  bottom: 14px;
  left: 62px;
  background: rgba(245, 158, 11, 0.4);
}
</style>
