<template>
    <div>
      <el-row>
        <el-col :span="24">
          <div style="text-align: center;width: 100%;font-size: 32px;">
            <h1><span style="color: rebeccapurple;">欢迎登录医院管理系统</span></h1>
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <!-- 公告发布区域 -->
        <el-col :span="12">
          <el-card class="box-card" header="发布医院公告">
            <el-form :model="announcementForm" :rules="rules" ref="announcementForm" label-width="80px">
              <el-form-item label="公告标题" prop="title">
                <el-input v-model="announcementForm.title" placeholder="请输入公告标题"></el-input>
              </el-form-item>
              <el-form-item label="公告内容" prop="content">
                <el-input type="textarea" v-model="announcementForm.content" :rows="4" placeholder="请输入公告内容"></el-input>
              </el-form-item>
              <el-form-item label="接收对象" prop="targetType">
                <el-radio-group v-model="announcementForm.targetType">
                  <el-radio label="all">全部</el-radio>
                  <el-radio label="doctor">医生</el-radio>
                  <el-radio label="patient">病人</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="publishAnnouncement">发布公告</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
        
        <!-- 公告列表区域 -->
        <el-col :span="12">
          <el-card class="box-card" header="医院公告列表">
            <el-table :data="announcementList" style="width: 100%" height="300">
              <el-table-column prop="title" label="标题" width="150"></el-table-column>
              <el-table-column prop="content" label="内容" show-overflow-tooltip></el-table-column>
              <el-table-column prop="targetType" label="接收对象" width="80">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.targetType === 'all' ? 'success' : scope.row.targetType === 'doctor' ? 'warning' : 'info'">
                    {{ scope.row.targetType === 'all' ? '全部' : scope.row.targetType === 'doctor' ? '医生' : '病人' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="publishTime" label="发布时间" width="140">
                <template slot-scope="scope">
                  {{ formatTime(scope.row.publishTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template slot-scope="scope">
                  <el-button type="danger" size="mini" @click="deleteAnnouncement(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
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
    name: "AdminHome",
    data() {
        return {
            announcementForm: {
                title: '',
                content: '',
                targetType: 'all'
            },
            rules: {
                title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
                content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
                targetType: [{ required: true, message: '请选择接收对象', trigger: 'change' }]
            },
            announcementList: []
        };
    },
    methods: {
        // 发布公告
        publishAnnouncement() {
            this.$refs.announcementForm.validate((valid) => {
                if (valid) {
                    const token = getToken();
                    const userInfo = jwtDecode(token);
                    
                    const announcementData = {
                        ...this.announcementForm,
                        publisherId: userInfo.aId,
                        publisherName: userInfo.aName || '系统管理员'
                    };
                    
                    request.post("announcement/add", announcementData)
                        .then(res => {
                            if (res.data.status === 200) {
                                this.$message.success(res.data.msg);
                                this.resetForm();
                                this.loadAnnouncements();
                            } else {
                                this.$message.error(res.data.msg);
                            }
                        })
                        .catch(err => {
                            console.error(err);
                            this.$message.error("发布公告失败");
                        });
                }
            });
        },
        
        // 删除公告
        deleteAnnouncement(id) {
            this.$confirm('确定要删除这条公告吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                request.delete(`announcement/delete/${id}`)
                    .then(res => {
                        if (res.data.status === 200) {
                            this.$message.success(res.data.msg);
                            this.loadAnnouncements();
                        } else {
                            this.$message.error(res.data.msg);
                        }
                    })
                    .catch(err => {
                        console.error(err);
                        this.$message.error("删除公告失败");
                    });
            });
        },
        
        // 加载公告列表
        loadAnnouncements() {
            request.get("announcement/list")
                .then(res => {
                    if (res.data.status === 200) {
                        this.announcementList = res.data.data.announcementList;
                    } else {
                        this.$message.error("获取公告列表失败");
                    }
                })
                .catch(err => {
                    console.error(err);
                    this.$message.error("获取公告列表失败");
                });
        },
        
        // 重置表单
        resetForm() {
            this.$refs.announcementForm.resetFields();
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

<style scoped>
.box-card {
    margin: 20px 0;
}
</style>