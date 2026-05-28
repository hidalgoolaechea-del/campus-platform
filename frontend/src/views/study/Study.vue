<template>
  <div class="study-page">
    <div class="page-header">
      <PageBack class="back-btn" />
      <h2>学习中心</h2>
      <p>提升学习效率，养成良好习惯</p>
    </div>
    
    <div class="study-container">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="番茄钟" name="pomodoro">
          <PomodoroTimer />
        </el-tab-pane>
        <el-tab-pane label="学习打卡" name="clock">
          <StudyClock />
        </el-tab-pane>
        <el-tab-pane label="数据统计" name="stats">
          <StudyStats />
        </el-tab-pane>
        <el-tab-pane label="排行榜" name="rank">
          <StudyRank />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import PageBack from '@/components/common/PageBack.vue'
import PomodoroTimer from '@/components/study/PomodoroTimer.vue'
import StudyClock from './StudyClock.vue'
import StudyStats from './StudyStats.vue'
import StudyRank from './StudyRank.vue'

const activeTab = ref('pomodoro')
</script>

<style lang="scss" scoped>
.study-page {
  padding: 20px 0;
  
  .page-header {
    position: relative;
    text-align: center;
    margin-bottom: 30px;

    .back-btn {
      position: absolute;
      left: 0;
      top: 0;

      :deep(.page-back-btn) {
        width: 64px;
        height: 64px;
        border-color: #dcdfe6;
        background: #f5f7fa;
        color: #606266;
        box-shadow: none;
      }
    }
    
    h2 {
      font-size: 28px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      margin-bottom: 8px;
    }
    
    p {
      color: #999;
      font-size: 14px;
    }
  }
  
  .study-container {
    max-width: 1000px;
    margin: 0 auto;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    padding: 24px;
    
    :deep(.el-tabs__header) {
      margin-bottom: 0;
    }

    :deep(.el-tabs__nav-wrap) {
      padding: 0 4px;
    }

    :deep(.el-tabs__content) {
      padding-top: 24px;
    }
  }
}

@media (max-width: 768px) {
  .study-page {
    padding: 12px 0 16px;

    .page-header {
      margin-bottom: 16px;

      .back-btn {
        :deep(.page-back-btn) {
          width: 44px;
          height: 44px;
        }
      }

      h2 {
        font-size: 22px;
      }

      p {
        font-size: 13px;
      }
    }

    .study-container {
      max-width: 100%;
      margin: 0 8px;
      padding: 16px 12px 18px;
      border-radius: 14px;
      box-shadow: 0 2px 12px rgba(15, 23, 42, 0.08);

      :deep(.el-tabs__header) {
        margin: 0 -12px;
        padding: 0 12px;
        border-bottom: 0;
        box-shadow: inset 0 -1px 0 #eef2ff;
      }

      :deep(.el-tabs__nav-wrap) {
        overflow-x: auto;
        &::-webkit-scrollbar {
          display: none;
        }
      }

      :deep(.el-tabs__nav) {
        min-width: 100%;
        width: 100%;
        display: flex;
      }

      :deep(.el-tabs__item) {
        flex: 1;
        justify-content: center;
        padding: 0 4px;
        font-size: 13px;
        height: 40px;
      }

      :deep(.el-tabs__content) {
        padding-top: 16px;
      }

      /* 让内部卡片在手机上纵向铺开一些间距 */
      :deep(.pomodoro-layout),
      :deep(.study-clock-layout),
      :deep(.study-stats-layout) {
        gap: 12px;
      }
    }
  }
}
</style>