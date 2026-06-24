<template>
  <div style="width: 100%; margin-top: -10px">
    <el-card shadow="hover">
      <div style="display: flex; justify-content: flex-end; margin-bottom: 20px">
        <el-button type="primary" @click="editDoctor">编辑信息</el-button>
      </div>
      <table>
        <tr>
          <td style="">姓名：</td>
          <td>
            <el-input
                :disabled="!isEdit"
                v-model="doctorData.dName"
            ></el-input>
          </td>
        </tr>
        <tr>
          <td>账号：</td>
          <td>
            <el-input disabled v-model="doctorData.dId"></el-input>
          </td>
        </tr>
        <tr>
          <td>性别：</td>
          <td>
            <el-select :disabled="!isEdit" v-model="doctorData.dGender" style="width: 100%">
              <el-option label="男" value="男"></el-option>
              <el-option label="女" value="女"></el-option>
            </el-select>
          </td>
        </tr>
        <tr>
          <td>手机号：</td>
          <td>
            <el-input
                :disabled="!isEdit"
                v-model="doctorData.dPhone"
            ></el-input>
          </td>
        </tr>
        <tr>
          <td>身份证号：</td>
          <td>
            <el-input
                :disabled="!isEdit"
                v-model="doctorData.dCard"
            ></el-input>
          </td>
        </tr>
        <tr>
          <td>邮箱：</td>
          <td>
            <el-input
                :disabled="!isEdit"
                v-model="doctorData.dEmail"
            ></el-input>
          </td>
        </tr>
        <tr>
          <td>职位：</td>
          <td>
            <el-input disabled v-model="doctorData.dPost"></el-input>
          </td>
        </tr>
        <tr>
          <td>所属科室：</td>
          <td>
            <el-input disabled v-model="doctorData.dSection"></el-input>
          </td>
        </tr>
        <tr>
          <td>挂号价格：</td>
          <td>
            <el-input disabled v-model="doctorData.dPrice"></el-input>
          </td>
        </tr>
        <tr>
          <td>评分：</td>
          <td>
            <el-input disabled v-model="doctorData.dAvgStar"></el-input>
          </td>
        </tr>
        <tr>
          <td>简介：</td>
          <td>
            <el-input
                :disabled="!isEdit"
                v-model="doctorData.dIntroduction"
                type="textarea"
                :rows="4"
            ></el-input>
          </td>
        </tr>
      </table>

      <!-- 密码修改表单 -->
      <el-collapse v-if="isEdit" style="margin-top: 20px">
        <el-collapse-item title="修改密码">
          <el-form label-width="100px">
            <el-form-item label="旧密码">
              <el-input type="password" v-model="oldPassword"></el-input>
            </el-form-item>
            <el-form-item label="新密码">
              <el-input type="password" v-model="newPassword"></el-input>
            </el-form-item>
            <el-form-item label="确认新密码">
              <el-input type="password" v-model="confirmPassword"></el-input>
            </el-form-item>
          </el-form>
        </el-collapse-item>
      </el-collapse>

      <!-- 保存按钮 -->
      <div style="display: flex; justify-content: flex-end; margin-top: 20px">
        <el-button v-if="isEdit" @click="saveDoctorInfo">保存信息</el-button>
        <el-button v-if="isEdit && hasPasswordChanged" type="primary" @click="updatePassword">修改密码</el-button>
        <el-button v-if="isEdit" @click="cancelEdit">取消</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import jwtDecode from "jwt-decode";
import { getToken } from "@/utils/storage.js";
import request from "@/utils/request.js";
export default {
  name: "DoctorCard",
  data() {
    return {
      userId: "",
      doctorData: {},
      isEdit: false,
      oldPassword: "",
      newPassword: "",
      confirmPassword: "",
      originalDoctorData: {} // 保存原始数据用于取消操作
    };
  },
  computed: {
    // 检查密码是否已修改
    hasPasswordChanged() {
      return this.oldPassword || this.newPassword || this.confirmPassword;
    }
  },
  methods: {
    // 请求医生信息
    requestDoctor() {
      request
          .get("admin/findDoctor", {
            params: {
              dId: this.userId
            }
          })
          .then((res) => {
            if (res.data.status != 200) return this.$message.error("获取数据失败");
            this.doctorData = res.data.data;
            // 保存原始数据副本
            this.originalDoctorData = { ...this.doctorData };
          });
    },
    // token解码
    tokenDecode(token) {
      if (token !== null) return jwtDecode(token);
    },
    // 编辑信息
    editDoctor() {
      this.isEdit = true;
      // 保存编辑前的原始数据
      this.originalDoctorData = { ...this.doctorData };
    },
    // 保存信息（只保存基本信息，不处理密码）
    saveDoctorInfo() {
      // 前端数据验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      const cardRegex = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/;
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      
      if (!phoneRegex.test(this.doctorData.dPhone)) {
        return this.$message.error("手机号格式不正确，请输入正确的中国手机号");
      }
      if (!cardRegex.test(this.doctorData.dCard)) {
        return this.$message.error("身份证号格式不正确，请输入正确的中国身份证号");
      }
      if (!emailRegex.test(this.doctorData.dEmail)) {
        return this.$message.error("邮箱格式不正确，请包含正确的@和域名");
      }

      // 确保密码字段不会被错误地更新到基本信息中
      const updateData = { ...this.doctorData };
      // 移除密码相关字段，确保不会通过基本信息更新接口修改密码
      delete updateData.dPassword;
      
      request
          .post("doctor/updateDoctorInfo", updateData)
          .then((res) => {
            if (res.data.status != 200) return this.$message.error(res.data.msg);
            this.$message.success(res.data.msg);
            this.isEdit = false;
            // 重置密码字段
            this.resetPasswordFields();
          });
    },
    // 修改密码（专门处理密码更新）
    updatePassword() {
      if (!this.oldPassword) {
        return this.$message.error("请输入旧密码");
      }
      if (!this.newPassword) {
        return this.$message.error("请输入新密码");
      }
      if (this.newPassword !== this.confirmPassword) {
        return this.$message.error("两次输入的密码不一致");
      }

      const requestData = {
        dId: parseInt(this.userId),
        oldPassword: this.oldPassword,
        newPassword: this.newPassword
      };

      console.log("发送密码更新请求:", requestData);

      request
          .post("doctor/updatePassword", requestData, {
            headers: {
              'Content-Type': 'application/json'
            }
          })
          .then((res) => {
            console.log("密码更新响应:", res);
            if (res.data.status != 200) {
              console.error("密码更新失败:", res.data.msg);
              return this.$message.error(res.data.msg);
            }
            this.$message.success(res.data.msg);
            // 密码修改成功后重置密码字段
            this.resetPasswordFields();
          })
          .catch((error) => {
            console.error("密码更新请求失败:", error);
            this.$message.error("密码更新失败，请检查网络连接");
          });
    },
    // 取消编辑
    cancelEdit() {
      // 恢复原始数据
      this.doctorData = { ...this.originalDoctorData };
      this.isEdit = false;
      // 重置密码字段
      this.resetPasswordFields();
    },
    // 重置密码字段
    resetPasswordFields() {
      this.oldPassword = "";
      this.newPassword = "";
      this.confirmPassword = "";
    }
  },
  created() {
    // 解码token信息
    this.userId = this.tokenDecode(getToken()).dId;
    this.requestDoctor();
  }
};
</script>

<style lang="scss" scope>
td, th {
  white-space: nowrap;
  padding: 10px;
}
</style>