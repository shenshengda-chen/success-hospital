<template>
  <div>
    <!-- 轮播图部分 -->
    <div class="carousel-container">
      <h2 class="carousel-title">优秀医生代表</h2>
      <el-carousel height="400px" :interval="5000" arrow="hover" indicator-position="outside">
        <el-carousel-item v-for="(item, index) in doctorImages" :key="index">
          <img :src="item" alt="优秀医生" class="carousel-image">
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 医院公告区域 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="box-card" header="医院公告">
          <div class="announcement-list">
            <div v-for="announcement in announcementList" :key="announcement.id" class="announcement-item">
              <div class="announcement-header">
                <span class="announcement-title">{{ announcement.title }}</span>
                <span class="announcement-time">{{ formatTime(announcement.publishTime) }}</span>
              </div>
              <div class="announcement-content">{{ announcement.content }}</div>
              <div class="announcement-footer">
                <span class="announcement-publisher">发布者：{{ announcement.publisherName }}</span>
                <el-tag size="mini" :type="announcement.targetType === 'all' ? 'success' : 'warning'">
                  {{ announcement.targetType === 'all' ? '全部' : '医生' }}
                </el-tag>
              </div>
            </div>
            <div v-if="announcementList.length === 0" class="no-announcement">
              暂无公告
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import request from "@/utils/request.js";
import jwtDecode from "jwt-decode";
import { getToken } from "@/utils/storage.js";

export default {
    name: "DoctorHome",
    data() {
        return {
            announcementList: [],
            doctorImages: [
                require("@/assets/yisheng/001.jpg"),
                require("@/assets/yisheng/003.jpg"),
                require("@/assets/yisheng/005.jpg"),
                require("@/assets/yisheng/doctor.jpg")
            ]
        };
    },
    methods: {
        //token解码
        tokenDecode(token) {
            if (token !== null) return jwtDecode(token);
        },
        
        // 加载公告列表
        loadAnnouncements() {
            request.get("announcement/list?targetType=doctor")
                .then(res => {
                    if (res.data.status === 200) {
                        this.announcementList = res.data.data.announcementList;
                    } else {
                        this.$message.error("获取公告列表失败");
                    }
                })
                .catch(err => {
                    console.error(err);
                });
        },
        
        // 格式化时间
        formatTime(time) {
            if (!time) return '';
            const date = new Date(time);
            return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
        }
    },
    created() {
        // 加载公告列表
        this.loadAnnouncements();
    },
};
</script>

<style lang="scss" scoped>
/* 轮播图样式 */
.carousel-container {
  margin: 30px 0;
  text-align: center;
}

.carousel-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 20px;
  font-weight: bold;
}

.carousel-image {
  width: 100%;
  height: 400px;
   object-fit: contain; /* 改为contain确保图片完整显示 */
  background-color: white; /* 添加白色背景，避免图片周围出现透明区域 */
}

/* 公告样式 */
.box-card {
  margin: 30px 0;
}

.announcement-list {
  max-height: 400px;
  overflow-y: auto;
}

.announcement-item {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 0;
  
  &:last-child {
    border-bottom: none;
  }
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.announcement-title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.announcement-time {
  font-size: 12px;
  color: #909399;
}

.announcement-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 8px;
}

.announcement-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-publisher {
  font-size: 12px;
  color: #909399;
}

.no-announcement {
  text-align: center;
  color: #909399;
  padding: 40px 0;
  font-size: 14px;
}
</style>