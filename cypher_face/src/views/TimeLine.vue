<template>
  <div class="event-container">
    <!-- 事件列表页 -->
    <div v-if="!selectedEvent" class="event-list-page">
      <h2 class="page-title">热点事件时间轴</h2>

      <div class="event-list">
        <el-card
            v-for="event in paginatedEvents"
            :key="event.id"
            class="event-card"
            shadow="hover"
            @click="selectEvent(event)"
            :style="{backgroundColor: getRandomColor(index)}">
          <div class="event-card-content">
            <div class="event-header">
              <h3>{{ event.title }}</h3>
            </div>
            <div class="event-footer">
              <span class="time-range">
                <el-icon><Clock /></el-icon>
                {{ formatDate(event.startTime) }} 至 {{ formatDate(event.endTime) }}
              </span>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 分页组件 -->
      <div class="pagination">
        <el-pagination
            background
            layout="prev, pager, next"
            :total="events.length"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 事件详情页 -->
    <div v-else class="event-detail-page">
      <div class="detail-header">
        <el-button type="text" @click="backToList" class="back-btn">
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
        <h2>{{ selectedEvent.title }}</h2>
      </div>

      <div class="detail-content">
        <!-- 时间轴 -->
        <el-card class="timeline-card">
          <template #header>
            <div class="card-header">
              <h3>📅 事件时间轴</h3>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
                v-for="(node, index) in selectedEvent.timeline"
                :key="index"
                :timestamp="formatDetailDate(node.time)"
                placement="top"
                :color="getRandomColor(nodeIndex + selectedEvent.id)"
                :hollow="index === selectedEvent.timeline.length - 1">
              <el-card shadow="hover">
                <h4>{{ node.title }}</h4>
                <p>{{ node.description }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Clock, ArrowLeft } from '@element-plus/icons-vue'

const getRandomColor = (seed) => {
  const hue = Math.floor(Math.random() * 360)
  const saturation = 80 // 控制鲜艳程度
  const lightness = 85 // 控制明亮程度 - 越大越白
  return `hsl(${hue}, ${saturation}%, ${lightness}%)`
}

const events = ref([
  {
    id: "event-1",
    title: "启动会议",
    description: "项目正式启动的准备会议。",
    startTime: "2025-05-03",
    endTime: "2025-06-01",
    timeline: [
      {
        time: "2025-05-03",
        title: "确认项目目标",
        description: "明确本阶段目标和交付物。",
        importance: "high"
      },
      {
        time: "2025-05-10",
        title: "分配团队任务",
        description: "任务细化并分配团队负责人。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-2",
    title: "市场调研分析",
    description: "进行产品市场调研的阶段。",
    startTime: "2025-05-08",
    endTime: "2025-06-10",
    timeline: [
      {
        time: "2025-05-09",
        title: "初步调研",
        description: "走访用户收集使用习惯。",
        importance: "normal"
      },
      {
        time: "2025-05-17",
        title: "数据整理",
        description: "用户反馈数据分类处理。",
        importance: "low"
      },
      {
        time: "2025-05-29",
        title: "形成报告",
        description: "生成调研报告并内部审阅。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-3",
    title: "产品设计阶段",
    description: "UI 设计与交互流程规划。",
    startTime: "2025-05-15",
    endTime: "2025-06-20",
    timeline: [
      {
        time: "2025-05-16",
        title: "需求确认",
        description: "收集并评审产品需求。",
        importance: "high"
      },
      {
        time: "2025-05-22",
        title: "设计草图",
        description: "手绘草图进行头脑风暴。",
        importance: "normal"
      },
      {
        time: "2025-06-05",
        title: "Figma 原型",
        description: "完成高保真原型稿。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-4",
    title: "后端结构设计",
    description: "初始化数据库模型及 API 结构。",
    startTime: "2025-05-18",
    endTime: "2025-06-15",
    timeline: [
      {
        time: "2025-05-19",
        title: "数据库建模",
        description: "设计数据结构与关系。",
        importance: "high"
      },
      {
        time: "2025-05-27",
        title: "接口定义",
        description: "API 接口文档同步前端。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-5",
    title: "前端开发",
    description: "构建页面结构与组件库。",
    startTime: "2025-05-20",
    endTime: "2025-06-28",
    timeline: [
      {
        time: "2025-05-21",
        title: "环境准备",
        description: "搭建开发环境并初始化仓库。",
        importance: "normal"
      },
      {
        time: "2025-06-10",
        title: "组件封装",
        description: "通用 UI 组件初版完成。",
        importance: "low"
      },
      {
        time: "2025-06-16",
        title: "功能开发",
        description: "实现核心页面逻辑。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-6",
    title: "用户邀请测试",
    description: "邀请核心用户参与 UAT 环节。",
    startTime: "2025-05-25",
    endTime: "2025-06-30",
    timeline: [
      {
        time: "2025-06-01",
        title: "邀请名单确定",
        description: "内部协调，确认用户群。",
        importance: "normal"
      },
      {
        time: "2025-06-21",
        title: "测试反馈收集",
        description: "收集用户测试意见。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-7",
    title: "部署演练",
    description: "系统上线前的综合环境演练。",
    startTime: "2025-06-03",
    endTime: "2025-06-25",
    timeline: [
      {
        time: "2025-06-05",
        title: "测试部署",
        description: "环境模拟并部署验证。",
        importance: "high"
      },
      {
        time: "2025-06-20",
        title: "问题复盘",
        description: "对演练中产生的领域错误追踪。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-8",
    title: "数据迁移计划",
    description: "从旧系统安全迁移现有数据。",
    startTime: "2025-05-30",
    endTime: "2025-06-18",
    timeline: [
      {
        time: "2025-06-01",
        title: "数据审查",
        description: "清洗冗余与异常数据记录。",
        importance: "high"
      },
      {
        time: "2025-06-15",
        title: "预演迁移",
        description: "测试批量迁移到新环境。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-9",
    title: "安全风险评估",
    description: "评估系统的安全风险，准备审计报告。",
    startTime: "2025-06-01",
    endTime: "2025-07-05",
    timeline: [
      {
        time: "2025-06-05",
        title: "权限审查",
        description: "评估各级用户权限设置。",
        importance: "high"
      },
      {
        time: "2025-06-18",
        title: "漏洞扫描",
        description: "进行自动化渗透测试检查。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-10",
    title: "上线准备",
    description: "产品功能验收、测试报告签署。",
    startTime: "2025-06-10",
    endTime: "2025-07-01",
    timeline: [
      {
        time: "2025-06-15",
        title: "解决关键 bug",
        description: "回归测试中的关键性问题。",
        importance: "high"
      },
      {
        time: "2025-06-28",
        title: "用户培训",
        description: "为客户准备使用手册和培训会。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-11",
    title: "客户验收",
    description: "客户验收系统上线版本。",
    startTime: "2025-06-27",
    endTime: "2025-07-02",
    timeline: [
      {
        time: "2025-07-01",
        title: "功能演示",
        description: "向核心客户展示主要功能。",
        importance: "high"
      },
      {
        time: "2025-07-02",
        title: "签署验收协议",
        description: "甲乙双方签署验收文档。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-12",
    title: "版本规划会议",
    description: "下一季度迭代进行范围计划。",
    startTime: "2025-07-05",
    endTime: "2025-07-06",
    timeline: [
      {
        time: "2025-07-05",
        title: "规划评审",
        description: "团队对功能接受与否做评审。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-13",
    title: "客服系统升级",
    description: "部署新版在线客服系统。",
    startTime: "2025-07-01",
    endTime: "2025-07-10",
    timeline: [
      {
        time: "2025-07-03",
        title: "版本验证",
        description: "功能模块操作验证通过。",
        importance: "normal"
      },
      {
        time: "2025-07-07",
        title: "系统切换",
        description: "替换原有组件启用新模块。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-14",
    title: "内容策略制定",
    description: "为产品制定内容营销策略。",
    startTime: "2025-06-25",
    endTime: "2025-07-04",
    timeline: [
      {
        time: "2025-06-26",
        title: "内容产出计划",
        description: "确定内容分发平台与数量。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-15",
    title: "用户活跃度提升",
    description: "提升用户使用频率和留存。",
    startTime: "2025-06-20",
    endTime: "2025-07-10",
    timeline: [
      {
        time: "2025-06-22",
        title: "活动推广",
        description: "上线新用户专属功能。",
        importance: "low"
      },
      {
        time: "2025-07-01",
        title: "数据观察",
        description: "分析活跃率与使用路径。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-16",
    title: "新员工培训周",
    description: "为7月新入职员工安排培训课程。",
    startTime: "2025-07-01",
    endTime: "2025-07-07",
    timeline: [
      {
        time: "2025-07-02",
        title: "文化介绍",
        description: "企业文化、制度介绍。",
        importance: "normal"
      },
      {
        time: "2025-07-04",
        title: "技术体系分享",
        description: "介绍公司架构与开发流程。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-17",
    title: "年中预算审批",
    description: "完成年中财务预算审核。",
    startTime: "2025-07-03",
    endTime: "2025-07-14",
    timeline: [
      {
        time: "2025-07-05",
        title: "部门预算初审",
        description: "各小组财务汇总。",
        importance: "normal"
      },
      {
        time: "2025-07-10",
        title: "财务委员会评审",
        description: "总财务长审批。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-18",
    title: "平台稳定性优化",
    description: "优化系统核心服务的稳定性，提高容错能力。",
    startTime: "2025-07-02",
    endTime: "2025-07-20",
    timeline: [
      {
        time: "2025-07-05",
        title: "日志集中管理",
        description: "整合日志服务方便监控。",
        importance: "normal"
      },
      {
        time: "2025-07-10",
        title: "降级机制接入",
        description: "引入服务熔断与限流策略。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-19",
    title: "API 性能压测",
    description: "对关键 API 接口进行并发与延迟测试。",
    startTime: "2025-07-06",
    endTime: "2025-07-12",
    timeline: [
      {
        time: "2025-07-07",
        title: "创建测试用例",
        description: "覆盖所有用户行为路径。",
        importance: "normal"
      },
      {
        time: "2025-07-09",
        title: "压测执行",
        description: "使用 JMeter 模拟1000并发。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-20",
    title: "法律合规审查",
    description: "确保平台内容与处理流程符合法律法规。",
    startTime: "2025-07-08",
    endTime: "2025-07-25",
    timeline: [
      {
        time: "2025-07-10",
        title: "隐私政策审阅",
        description: "核对现有政策是否符合GDPR。",
        importance: "high"
      },
      {
        time: "2025-07-20",
        title: "审计记录添加",
        description: "加强审计追责功能记录。",
        importance: "normal"
      }
    ]
  },
  {
    id: "event-21",
    title: "SEO 优化迭代",
    description: "通过结构优化和关键词策略提高搜索排名。",
    startTime: "2025-07-01",
    endTime: "2025-07-17",
    timeline: [
      {
        time: "2025-07-04",
        title: "结构化数据添加",
        description: "使用 schema.org 标签标注页面。",
        importance: "normal"
      },
      {
        time: "2025-07-12",
        title: "关键词覆盖测试",
        description: "按转化率评估关键词效果。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-22",
    title: "社群运营活动",
    description: "为公众号及社群推出互动活动。",
    startTime: "2025-07-10",
    endTime: "2025-07-31",
    timeline: [
      {
        time: "2025-07-12",
        title: "投票功能上线",
        description: "群内小程序新增用户投票模块。",
        importance: "normal"
      },
      {
        time: "2025-07-25",
        title: "抽奖发放",
        description: "完成活动的奖品发放流程。",
        importance: "low"
      }
    ]
  },
  {
    id: "event-23",
    title: "品牌合作签约",
    description: "与A类品牌达成联合营销合作。",
    startTime: "2025-07-05",
    endTime: "2025-07-22",
    timeline: [
      {
        time: "2025-07-08",
        title: "协议初拟",
        description: "草拟合作协议内容。",
        importance: "normal"
      },
      {
        time: "2025-07-18",
        title: "对方法务确认",
        description: "等待品牌方法务部确认。",
        importance: "normal"
      },
      {
        time: "2025-07-21",
        title: "签署合同",
        description: "正式签署合作合同。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-24",
    title: "新功能 A/B 测试",
    description: "对首页新功能进行 A/B 对比实验。",
    startTime: "2025-07-09",
    endTime: "2025-07-30",
    timeline: [
      {
        time: "2025-07-11",
        title: "实验分组上线",
        description: "上线 A/B 实验组和控制组。",
        importance: "normal"
      },
      {
        time: "2025-07-16",
        title: "中期数据监测",
        description: "观察点击率与转化率变化。",
        importance: "high"
      },
      {
        time: "2025-07-28",
        title: "结果评估",
        description: "确认投放版本。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-25",
    title: "登录安全机制升级",
    description: "增强登录接口的防暴力破解机制。",
    startTime: "2025-07-13",
    endTime: "2025-07-21",
    timeline: [
      {
        time: "2025-07-14",
        title: "验证码优化",
        description: "接入行为验证码。",
        importance: "normal"
      },
      {
        time: "2025-07-18",
        title: "IP 封禁策略上线",
        description: "三次失败登录后进行锁定。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-26",
    title: "内部代码审查制度建立",
    description: "推动规范代码审查流程。",
    startTime: "2025-07-14",
    endTime: "2025-07-20",
    timeline: [
      {
        time: "2025-07-15",
        title: "发布审查规范",
        description: "团队内部代码标准文档发布。",
        importance: "normal"
      },
      {
        time: "2025-07-19",
        title: "首次全员审查",
        description: "集体审查本周提交代码。",
        importance: "high"
      }
    ]
  },
  {
    id: "event-27",
    title: "产品上线发布会",
    description: "举办小型产品发布发布直播。",
    startTime: "2025-07-25",
    endTime: "2025-07-28",
    timeline: [
      {
        time: "2025-07-25",
        title: "演讲彩排",
        description: "产品经理 PPT 与可演示内容确认。",
        importance: "normal"
      },
      {
        time: "2025-07-28",
        title: "正式发布会",
        description: "上线产品并在直播平台同步亮相。",
        importance: "high"
      }
    ]
  }

])

const selectedEvent = ref(null)
const currentPage = ref(1)
const pageSize = 9 // 每页显示9个事件

// 计算当前页的事件数据
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return events.value.slice(start, end)
})

// 选择事件
const selectEvent = (event) => {
  selectedEvent.value = event
}

// 返回列表
const backToList = () => {
  selectedEvent.value = null
}

// 切换页面
const handlePageChange = (page) => {
  currentPage.value = page
}

// 时间格式化函数
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const formatDetailDate = (dateStr) => {
  const date = new Date(dateStr)
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 周${weekdays[date.getDay()]}`
}
</script>

<style scoped>
.event-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.event-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr); /* 九宫格布局，每行3个 */
  gap: 20px;
}

.event-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 150px; /* 固定卡片高度 */
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 16px;
}

.event-card-content {
  display: flex;
  flex-direction: column;
  justify-content: space-between; /* 确保内容分布在顶部和底部 */
  height: 100%; /* 确保内容占满卡片高度 */
}

.event-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.event-header {
  display: flex;
  justify-content: space-between;
  margin: 0;
  align-items: center;
}

.event-header h3 {
  margin: 0;
  font-size: 16px;
  justify-content: center;
}

.event-footer {
  margin-top: auto; /* 确保时间部分始终在底部 */
  display: flex;
  justify-content: flex-start;
  font-size: 12px;
  color: #909399;
  align-items: center;
}

.event-footer span {
  display: flex;
  align-items: center;
}

.event-footer .el-icon {
  margin-right: 5px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 详情页 */
.detail-header {
  margin-bottom: 30px;
  position: relative;
}

.detail-header h2 {
  text-align: center;
  margin: 10px 0;
}

.back-btn {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.timeline-card .el-timeline {
  padding-left: 20px;
}

.timeline-card .el-card {
  margin-bottom: 10px;
}

.timeline-card h4 {
  margin: 0 0 8px 0;
  font-size: 15px;
}

.timeline-card p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.time-range{
  margin-top: 70px;
  margin-left: 70px;
  color: #1a1a1a;
}
</style>