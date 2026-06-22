# 项目启动说明

## 一、技术版本说明
本项目所使用的技术及版本包含但不限于如下（版本较传统）：
- springboot 2.x
- python 2.7
- jdk 1.8（java8）
- node 17（适配兼容性可能需要降低至node 14）


## 二、后端启动步骤

### 1. 配置application.yml文件
配置文件路径：`hospital-backend/src/main/resources/application.yml`  
![application.yml位置示意图](./picture/1.png)  
![application.yml配置示例](./picture/4.png)


### 2. 数据库连接配置
#### （1）IP地址设置
- 本机部署mysql：IP为`127.0.0.1`或`localhost`
- 虚拟机/服务器部署：修改为对应虚拟机/服务器的IP  
  （查询命令：windows用`ipconfig`，linux用`ip addr`）

#### （2）端口号设置
- mysql默认端口：3306（实体应用直接使用）
- 容器部署：需输入映射后的端口（例：本机3307映射容器3306，则填3307）  
  ![端口配置示例](./picture/3.png)

#### （3）端口占用处理
若3306端口被占用（windows系统）：
1. 执行命令查询占用进程：`netstat -ano | findstr :3306`  
   ![端口占用查询示意图](./picture/5.png)
2. 终结进程：`taskkill /F /PID 【进程ID】`（例：`taskkill /F /PID 7568`）

#### （4）数据库核心配置
- 库名：`DB_Hospital`（对应SQL文件路径：`hospital-backend/sql/database.sql`）
- 账号密码：在`application.yml`的`url`配置下方，填写数据库对应的`username`和`password`


### 3. 连接数据库并初始化
1. 打开数据库连接工具，找到mysql（若不在最近选项，从"全面支持"中查找）  
   ![数据库连接入口](./picture/7.png)
2. 输入配置信息：主机IP、端口号、账号、密码，测试连接通过后点击"应用"  
   ![数据库连接配置](./picture/8.png)
3. 初始化数据库：打开`database.sql`，全选语句执行（若提示选择架构，选默认架构即可）


### 4. 启动后端应用
1. 找到启动类：`BackendApplication`
2. 配置启动项：通过IDE服务面板点击"+"，选择"springboot"，添加`BackendApplication`启动类  
   ![启动类配置示意图](./picture/9.png)
3. 运行启动类即可启动后端服务


## 三、前端启动步骤
1. 进入前端项目目录，执行以下命令：
   ```bash
   npm install  # 完整性检验（因已存在package-lock和node_modules，耗时较短）
   npm run serve  # 启动前端服务
   ```
   ![前端启动命令](./picture/10.png)

2. 启动成功后，控制台会显示前端服务的IP和端口  
   ![前端服务地址](./picture/11.png)

演示用：
病人 账号232089 密码123456
医生 账号232189 密码123456
管理员 账号232088 密码123456