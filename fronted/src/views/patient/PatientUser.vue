<!--
 * 患者管理主布局
-->
<template>
    <el-container>
      <!-- 头部 -->
      <el-header>
        <div class="header-left">
          <span @click="menuClick('adminLayout')" class="logo-container">
            <img src="../../assets/logo.png" class="logo"/>
             <span class="system-title">医院管理系统</span>
          </span>
        </div>
        <div class="header-right">
          <span class="welcome-text">欢迎您，<b>{{ userName }}</b> {{ title }}</span>
          <el-dropdown v-if="roles.length > 1" @command="handleRoleSwitch" style="margin-left: 15px; margin-right: 10px;">
            <el-button type="warning" size="mini" round>
              切换身份 <i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item v-for="r in roles" :key="r" :command="r" :disabled="r === '患者'">
                {{ r }}身份
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <el-button type="primary" round size="mini" @click="logoutPatient" class="logout-btn">
            <i class="el-icon-switch-button"></i> 退出
          </el-button>
        </div>
      </el-header>
        <el-container>
            <!-- 侧边栏 -->
            <el-aside width="220px">
                <!-- 导航菜单 -->
                <el-menu  
                    background-color="#ffffff"
                    text-color="#333333"
                    active-text-color="#409EFF"
                    :default-active="activePath"
                    class="patient-menu"
                    router
                >
                    <el-menu-item  index="patientLayout">
                        <i class="iconfont icon-homepage-menu"/>
                        <span slot="title">首页</span>
                    </el-menu-item>
                    <el-menu-item index="orderOperate">
                        <i class="iconfont icon-arrange-menu"/>
                        <span slot="title">预约挂号</span>
                    </el-menu-item>
                    <el-menu-item index="myOrder">
                        <i class="iconfont icon-orders-menu"/>
                        <span slot="title">我的挂号</span>
                    </el-menu-item>
                    <el-menu-item index="myBed">
                        <i class="iconfont icon-bed-menu"/>
                        <span slot="title">住院信息</span>
                    </el-menu-item>
                    <el-menu-item index="patientCard">
                        <i class="iconfont icon-doctor-menu"/>
                        <span slot="title">个人信息</span>
                    </el-menu-item>
                </el-menu>
            </el-aside>
            <el-main class="main-content">
                <!-- 子路由入口 -->
                <router-view></router-view>
            </el-main>
        </el-container>
    </el-container>
</template>
<script>
import jwtDecode from "jwt-decode";
import {
    getToken,
    clearToken,
    getActivePath,
    setActivePath,
} from "@/utils/storage.js";
import request from "@/utils/request.js";
export default {
    name: "Patient",
    data() {
        return {
            userName: "",
            activePath: "",
            roles: [],
            title: "",
        };
    },
    methods: {
        //token解码
        tokenDecode(token) {
            if (token !== null) return jwtDecode(token);
        },
        // 身份切换
        handleRoleSwitch(role) {
            if (role === "管理员") {
                this.$router.push("/adminLayout");
            } else if (role === "医生") {
                this.$router.push("/doctorLayout");
            } else if (role === "患者") {
                this.$router.push("/patientLayout");
            }
        },
        //导航栏点击事件
        menuClick(path) {
            this.activePath = path;
            setActivePath(path);
            if (this.$route.path !== "/" + path) this.$router.push(path);
        },
        //退出登录
        logoutPatient() {
            this.$confirm("此操作将退出登录, 是否继续?", "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning",
            })
            .then(() => {
                clearToken();
                this.$message({
                    type: "success",
                    message: "退出登录成功!",
                });
                this.$router.push("login");
            })
            .catch(() => {
                this.$message({
                    type: "info",
                    message: "已取消",
                });
            });
        },
    },
    created() {
        //获取激活路径
        this.activePath = getActivePath();
        //解码token
        let decoded = this.tokenDecode(getToken());
        this.userName = decoded.pName || decoded.dName || decoded.aName;
        this.roles = (decoded.roles || "").split(",").filter(r => r);
        
        // 根据角色获取性别称呼
        if (decoded.pId && this.roles.includes("患者")) {
            request.get("doctor/findPatientById", { params: { pId: decoded.pId } }).then(res => {
                if (res.data && res.data.status === 200 && res.data.data) {
                    if (res.data.data.pGender === "男") {
                        this.title = "先生";
                    } else if (res.data.data.pGender === "女") {
                        this.title = "女士";
                    }
                }
            }).catch(() => {});
        } else {
            // 如果是医生或者管理员（没有写特定的API去获取他们的性别），默认保持为空或原样
            this.title = "";
        }
    },
};
</script>
/*
<style scoped lang="scss">
// 头部样式
.el-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 30px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    height: 64px;
    
    .header-left {
        display: flex;
        align-items: center;
    }
    
    .logo-container {
        display: flex;
        align-items: center;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
            opacity: 0.8;
        }
    }
    
    .logo {
        width: 36px;
        height: 36px;
        margin-right: 12px;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
    }
    
    .system-title {
        color: white;
        font-size: 20px;
        font-weight: 600;
        letter-spacing: 1px;
        text-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
    }
    
    .header-right {
        display: flex;
        align-items: center;
        gap: 20px;
    }
    
    .welcome-text {
        color: white;
        font-size: 14px;
        font-weight: 500;
        
        b {
            color: #ffd700;
            margin: 0 4px;
        }
    }
    
    .logout-btn {
        background: rgba(255, 255, 255, 0.2);
        border: 1px solid rgba(255, 255, 255, 0.3);
        color: white;
        transition: all 0.3s ease;
        
        &:hover {
            background: rgba(255, 255, 255, 0.3);
            transform: translateY(-1px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }
    }
}

// 容器样式
.el-container {
    height: 100vh;
    background-color: #f5f7fa;
}

// 侧边栏样式
.el-aside {
    background-color: #ffffff;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
    
    .el-menu {
        border-right: none;
        height: 100%;
        background-color: #ffffff;
        
        &--collapse {
            width: 64px;
        }
    }
}

// 自定义菜单样式
.patient-menu {
    .el-menu-item {
        height: 60px;
        line-height: 60px;
        margin: 8px 12px;
        border-radius: 8px;
        font-size: 15px;
        transition: all 0.3s ease;
        
        i {
            font-size: 18px;
            margin-right: 12px;
            width: 24px;
            text-align: center;
        }
        
        &:hover {
            background-color: #ecf5ff;
            color: #409eff;
            transform: translateX(4px);
        }
        
        &.is-active {
            background-color: #409eff;
            color: white;
            box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
            
            i {
                color: white;
            }
        }
    }
}

// 主内容区域
.el-main {
    padding: 20px;
    background-color: #f5f7fa;
    height: calc(100vh - 64px);
    overflow-y: auto;
    
    &::-webkit-scrollbar {
        width: 8px;
    }
    
    &::-webkit-scrollbar-track {
        background: #f1f1f1;
        border-radius: 4px;
    }
    
    &::-webkit-scrollbar-thumb {
        background: #c1c1c1;
        border-radius: 4px;
    }
    
    &::-webkit-scrollbar-thumb:hover {
        background: #a8a8a8;
    }
}

// 响应式设计
@media (max-width: 768px) {
    .el-aside {
        width: 64px;
    }
    
    .system-title {
        display: none;
    }
    
    .welcome-text {
        display: none;
    }
}
</style>```
*/
<style scoped lang="scss">
// 头部样式
.el-header {
    background: linear-gradient(135deg, #7b1fa2 0%, #6a1b9a 100%);
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 30px;
    box-shadow: 0 4px 20px rgba(123, 31, 162, 0.2);
    height: 70px;
    position: relative;
    overflow: hidden;
    
    &::before {
        content: '';
        position: absolute;
        top: -50%;
        left: -50%;
        width: 200%;
        height: 200%;
        background: radial-gradient(circle at center, rgba(255,255,255,0.1) 0%, transparent 70%);
        animation: shimmer 8s ease-in-out infinite;
    }
    
    .header-left {
        display: flex;
        align-items: center;
        z-index: 1;
    }
    
    .logo-container {
        display: flex;
        align-items: center;
        cursor: pointer;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        
        &:hover {
            transform: translateY(-2px);
            opacity: 0.9;
        }
    }
    
    .logo {
        width: 42px;
        height: 42px;
        margin-right: 15px;
        border-radius: 10px;
        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
        border: 3px solid rgba(255, 255, 255, 0.2);
    }
    
    .system-title {
        color: white;
        font-size: 22px;
        font-weight: 700;
        letter-spacing: 1.5px;
        text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
        font-family: 'Microsoft YaHei', sans-serif;
    }
    
    .header-right {
        display: flex;
        align-items: center;
        gap: 25px;
        z-index: 1;
    }
    
    .welcome-text {
        color: white;
        font-size: 15px;
        font-weight: 500;
        
        b {
            color: #e1bee7;
            margin: 0 6px;
            font-weight: 700;
            text-shadow: 0 1px 5px rgba(0, 0, 0, 0.2);
        }
    }
    
    .logout-btn {
        background: rgba(255, 255, 255, 0.15);
        border: 2px solid rgba(255, 255, 255, 0.3);
        color: white;
        padding: 6px 18px;
        font-size: 14px;
        font-weight: 600;
        border-radius: 25px;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        
        &:hover {
            background: rgba(255, 255, 255, 0.25);
            border-color: rgba(255, 255, 255, 0.5);
            transform: translateY(-2px);
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
        }
        
        &:active {
            transform: translateY(0);
        }
    }
}

// 容器样式
.el-container {
    height: 100vh;
    background-color: #f0f4f8;
}

// 侧边栏样式
.el-aside {
    background-color: #ffffff;
    box-shadow: 2px 0 20px rgba(0, 0, 0, 0.08);
    transition: all 0.3s ease;
    
    .el-menu {
        border-right: none;
        height: 100%;
        background-color: #ffffff;
        
        &--collapse {
            width: 70px;
        }
    }
}

// 自定义菜单样式
.patient-menu {
    padding: 15px 0;
    
    .el-menu-item {
        height: 65px;
        line-height: 65px;
        margin: 8px 15px;
        border-radius: 12px;
        font-size: 15px;
        font-weight: 500;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        position: relative;
        overflow: hidden;
        
        &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 0;
            width: 4px;
            height: 100%;
            background: linear-gradient(180deg, #7b1fa2 0%, #6a1b9a 100%);
            opacity: 0;
            transition: opacity 0.3s ease;
        }
        
        i {
            font-size: 20px;
            margin-right: 15px;
            width: 24px;
            text-align: center;
            transition: all 0.3s ease;
        }
        
        &:hover {
            background-color: #f3e5f5;
            color: #6a1b9a;
            transform: translateX(8px);
            box-shadow: 0 4px 15px rgba(123, 31, 162, 0.15);
            
            &::before {
                opacity: 1;
            }
        }
        
        &.is-active {
            background: linear-gradient(135deg, #7b1fa2 0%, #6a1b9a 100%);
            color: white;
            box-shadow: 0 6px 20px rgba(123, 31, 162, 0.3);
            transform: translateX(8px);
            
            &::before {
                opacity: 1;
            }
            
            i {
                color: white;
                transform: scale(1.1);
            }
        }
    }
}

// 主内容区域
.el-main {
    padding: 25px;
     background-color: #f0f4f8;
    height: calc(100vh - 70px);
    overflow-y: auto;
    
    &::-webkit-scrollbar {
        width: 10px;
    }
    
    &::-webkit-scrollbar-track {
        background: #fce4ec;
        border-radius: 5px;
    }
    
    &::-webkit-scrollbar-thumb {
        background: linear-gradient(180deg, #7b1fa2 0%, #6a1b9a 100%);
        border-radius: 5px;
        border: 2px solid #fce4ec;
    }
    
    &::-webkit-scrollbar-thumb:hover {
        background: linear-gradient(180deg, #6a1b9a 0%, #4a148c 100%);
    }
}

// 动画效果
@keyframes shimmer {
    0%, 100% { transform: rotate(0deg) scale(1); }
    50% { transform: rotate(180deg) scale(1.2); }
}

// 响应式设计
@media (max-width: 992px) {
    .el-aside {
        width: 70px;
    }
    
    .system-title {
        display: none;
    }
    
    .welcome-text {
        font-size: 13px;
        
        b {
            display: none;
        }
    }
}

@media (max-width: 768px) {
    .el-header {
        padding: 0 20px;
        height: 65px;
    }
    
    .welcome-text {
        display: none;
    }
    
    .logo {
        width: 36px;
        height: 36px;
        margin-right: 10px;
    }
    
    .patient-menu {
        .el-menu-item {
            margin: 6px 10px;
            height: 55px;
            line-height: 55px;
        }
    }
}
</style>

