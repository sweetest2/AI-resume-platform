<template>
  <div class="dashboard">
    <div class="welcome">
      <h2>欢迎使用 AI 简历平台</h2>
      <p>基于 AI 的简历优化与面试准备工具</p>
    </div>

    <el-row :gutter="20" class="cards">
      <el-col :span="8">
        <el-card class="feature-card card-resume" shadow="hover" @click="$router.push('/resume')">
          <div class="card-icon">
            <el-icon><Document /></el-icon>
          </div>
          <h3>简历管理</h3>
          <p>上传简历，一键 AI 优化，让简历更匹配目标岗位</p>
          <div class="card-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="feature-card card-jd" shadow="hover" @click="$router.push('/jd')">
          <div class="card-icon">
            <el-icon><Briefcase /></el-icon>
          </div>
          <h3>岗位管理</h3>
          <p>添加目标岗位 JD，为简历匹配和分析提供依据</p>
          <div class="card-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="feature-card card-agent" shadow="hover" @click="$router.push('/agent')">
          <div class="card-icon">
            <el-icon><MagicStick /></el-icon>
          </div>
          <h3>AI Agent</h3>
          <p>JD解读 → 简历诊断 → 优化建议 → 模拟面试题</p>
          <div class="card-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="info-card" shadow="never">
      <template #header>
        <span style="font-weight: 600">快速开始</span>
      </template>
      <el-steps :active="0" align-center>
        <el-step title="上传简历" description="支持 PDF / Word / TXT 格式" />
        <el-step title="添加岗位" description="粘贴目标岗位的 JD 描述" />
        <el-step title="AI 分析" description="一键获取诊断、优化建议和面试题" />
      </el-steps>
    </el-card>
  </div>
</template>

<script setup>
import { Document, Briefcase, MagicStick, ArrowRight } from '@element-plus/icons-vue'
</script>

<style scoped>
.dashboard { max-width: 960px; margin: 0 auto; }
.welcome {
  margin-bottom: 24px;
}
.welcome h2 {
  font-size: 24px;
  color: #1a1a2e;
  margin-bottom: 4px;
}
.welcome p {
  color: #909399;
  font-size: 14px;
}
.cards { margin-bottom: 24px; }
.feature-card {
  cursor: pointer;
  transition: all 0.3s;
  border: none;
  position: relative;
  overflow: hidden;
  height: 180px;
}
.feature-card:hover {
  transform: translateY(-4px);
}
.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  margin-bottom: 12px;
}
.card-resume .card-icon { background: linear-gradient(135deg, #409eff, #6366f1); }
.card-jd .card-icon { background: linear-gradient(135deg, #67c23a, #10b981); }
.card-agent .card-icon { background: linear-gradient(135deg, #e6a23c, #f59e0b); }
.feature-card h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 6px;
}
.feature-card p {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}
.card-arrow {
  position: absolute;
  right: 20px;
  bottom: 20px;
  color: #c0c4cc;
  font-size: 18px;
  transition: all 0.3s;
}
.feature-card:hover .card-arrow {
  color: #409eff;
  transform: translateX(4px);
}
.info-card { border: none; }
</style>
