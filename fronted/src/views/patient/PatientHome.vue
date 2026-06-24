<template>
  <div>
    <!-- 轮播图部分 -->
    <el-carousel height="450px" :interval="5000" arrow="hover" indicator-position="outside">
      <el-carousel-item v-for="(item, index) in carouselImages" :key="index">
        <img :src="item" alt="轮播图" class="carousel-image">
      </el-carousel-item>
    </el-carousel>

    <!-- 医院信息卡片 -->
    <el-card class="hospital-info-card" style="margin: 30px 0;">
      <div class="hospital-header">
        <div class="hospital-logo-section">
          <img src="@/assets/logo.png" alt="医院图标" class="hospital-logo">
          <div class="hospital-name-section">
            <h2 class="hospital-name">HSC-人民医院</h2>
            <div class="hospital-tags">
              <el-tag type="primary" size="small">综合医院</el-tag>
              <el-tag type="success" size="small">公立</el-tag>
              <el-tag type="warning" size="small">医保</el-tag>
              <el-tag type="danger" size="small">三甲</el-tag>
            </div>
            <p class="hospital-full-name">全称：HSC-人民医院</p>
          </div>
        </div>
        <div class="contact-info">
          <el-button type="primary" icon="el-icon-message">
            欢迎访问HSC-人民医院
          </el-button>
        </div>
      </div>

      <div class="hospital-content">
        <!-- 左侧医院介绍 -->
        <div class="hospital-intro">
          <h3 class="section-title">医院介绍</h3>
          <p class="intro-text">
            HSC-人民医院是一所环境优美，临床科室齐全，技术力量雄厚，集医疗、科研、教学以及预防保健为一体的现代化大型三级甲等综合医院，是全国百姓放心示范医院，是天津市卫生资源调整的标志性单位。作为西部区域医疗中心，建设面积15万平方米，占地面积180亩，固定资产超过9亿元，床位数即达1600张，特色突出，学科齐全。
          </p>
          <el-button type="text" class="more-btn">查看更多 <i class="el-icon-right"></i></el-button>
          
          <div class="contact-details">
            <div class="contact-item">
              <span class="contact-label">咨询电话：</span>
              <span>022-87729595(咨询);022-27557521(预约挂号);022-27557518(预约挂号)</span>
            </div>
            <div class="contact-item">
              <span class="contact-label">门诊时间：</span>
              <span>上午：8:00-12:00（挂号时间7:30-11:00） 下午：13:30-17:00（挂号时间13:00-16:00）</span>
            </div>
            <div class="contact-item">
              <span class="contact-label">导航地址：</span>
              <span>天津市北辰区</span>
            </div>
            <div class="contact-item">
              <span class="contact-label">官网链接：</span>
              <a href="http://umc.net.cn/" target="_blank">http://umc.net.cn/</a>
            </div>
          </div>
        </div>

        <!-- 右侧医院图片轮播 -->
        <div class="hospital-images">
          <div class="image-slider">
            <el-carousel height="250px" indicator-position="none">
              <el-carousel-item v-for="(image, index) in hospitalImages" :key="index">
                <img :src="image" alt="医院环境" class="slider-image">
              </el-carousel-item>
            </el-carousel>
            <div class="slider-nav">
              <el-button type="text" icon="el-icon-caret-left" class="nav-btn"></el-button>
              <el-button type="text" icon="el-icon-caret-right" class="nav-btn"></el-button>
            </div>
          </div>
          
          <div class="image-info">
            <h3 class="hospital-name-small">HSC-人民医院</h3>
            <div class="info-item">
              <i class="el-icon-location-outline"></i>
              <span>导航地址：天津市北辰区</span>
            </div>
            <div class="info-item">
              <i class="el-icon-phone-outline"></i>
              <span>联系电话：022-87729595(咨询);022-27557521(预约挂号);022-27557518(预约挂号)</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 医院公告部分 -->
    <el-card class="box-card" style="margin: 30px 0;">
      <template #header>
        <div class="card-header">
          <h3>医院公告</h3>
        </div>
      </template>
      
      <div class="announcement-list">
        <div v-for="announcement in announcementList" :key="announcement.id" class="announcement-item">
          <div class="announcement-header">
            <span class="announcement-title">{{ announcement.title }}</span>
            <span class="announcement-time">{{ formatTime(announcement.publishTime) }}</span>
          </div>
          <div class="announcement-content">{{ announcement.content }}</div>
          <div class="announcement-footer">
            <span class="announcement-publisher">发布者：{{ announcement.publisherName }}</span>
            <el-tag size="mini" :type="announcement.targetType === 'all' ? 'success' : 'info'">
              {{ announcement.targetType === 'all' ? '全部' : '病人' }}
            </el-tag>
          </div>
        </div>
        <div v-if="announcementList.length === 0" class="no-announcement">
          暂无公告
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from "@/utils/request.js";

export default {
  name: "PatientHome",
  data() {
    return {
      announcementList: [],
      carouselImages: [
        require("@/assets/01.png"),
        require("@/assets/login-back.jpeg"),
        require("@/assets/homepage-back.jpg")
      ],
      hospitalImages: [
        require("@/assets/homepage-back.jpg"),
        require("@/assets/login-back.jpeg")
      ]
    };
  },
  methods: {
    // 加载公告列表
    loadAnnouncements() {
      request.get("announcement/list?targetType=patient")
          .then(res => {
            if (res.data.status === 200) {
              this.announcementList = res.data.data.announcementList || [];
            } else {
              this.announcementList = [];
              this.$message.error("获取公告列表失败");
            }
          })
          .catch(err => {
            console.error(err);
            this.announcementList = [];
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
    this.loadAnnouncements();
  },
};
</script>

<style lang="scss" scoped>
/* 轮播图样式 */
.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 医院信息卡片样式 */
.hospital-info-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.hospital-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.hospital-logo-section {
  display: flex;
  align-items: center;
}

.hospital-logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  margin-right: 20px;
  background-color: white;
  padding: 5px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.hospital-name-section {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hospital-name {
  font-size: 28px;
  margin: 0 0 8px 0;
  color: #303133;
}

.hospital-tags {
  margin-bottom: 4px;
}

.hospital-tags .el-tag {
  margin-right: 8px;
}

.hospital-full-name {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.contact-info {
  display: flex;
  align-items: center;
}

/* 医院内容布局 */
.hospital-content {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
}

.hospital-intro {
  flex: 1;
  min-width: 400px;
}

.section-title {
  font-size: 20px;
  margin: 0 0 15px 0;
  color: #303133;
  border-left: 4px solid #409eff;
  padding-left: 12px;
}

.intro-text {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
  margin-bottom: 20px;
  text-align: justify;
}

.more-btn {
  padding: 0;
  font-size: 14px;
  color: #409eff;
  margin-bottom: 20px;
}

.contact-details {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.contact-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
}

.contact-item:last-child {
  margin-bottom: 0;
}

.contact-label {
  font-weight: bold;
  margin-right: 8px;
  color: #303133;
  min-width: 80px;
}

.contact-item a {
  color: #409eff;
  text-decoration: none;
}

.contact-item a:hover {
  text-decoration: underline;
}

/* 医院图片部分 */
.hospital-images {
  width: 450px;
}

.image-slider {
  position: relative;
  margin-bottom: 20px;
}

.slider-image {
  width: 100%;
  height: 250px;
  object-fit: cover;
  border-radius: 8px;
}

.slider-nav {
  position: absolute;
  bottom: 20px;
  right: 20px;
  display: flex;
  gap: 10px;
}

.nav-btn {
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.image-info {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
}

.hospital-name-small {
  font-size: 18px;
  margin: 0 0 15px 0;
  color: #303133;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item i {
  margin-right: 10px;
  color: #409eff;
  font-size: 16px;
}

/* 公告样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-list {
  max-height: 400px;
  overflow-y: auto;
}

.announcement-item {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 0;
}

.announcement-item:last-child {
  border-bottom: none;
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
  color: #909398;
}

.no-announcement {
  text-align: center;
  color: #909399;
  padding: 40px 0;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .hospital-content {
    flex-direction: column;
  }
  
  .hospital-images {
    width: 100%;
  }
  
  .hospital-intro {
    min-width: auto;
  }
}

@media (max-width: 768px) {
  .hospital-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .contact-info {
    align-self: flex-start;
  }
  
  .el-carousel {
    height: 300px !important;
  }
}
</style>