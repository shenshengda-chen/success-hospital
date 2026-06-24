<template>
  <div style="width: 100%; margin-top: -10px">
    <el-card shadow="hover">
      <div style="display: flex; justify-content: flex-end; margin-bottom: 20px">
        <el-button type="primary" @click="editPatient">编辑信息</el-button>
      </div>

      <table>
        <tr>
          <td>姓名：</td>
          <td><el-input :disabled="!isEdit" v-model="patientData.pName"></el-input></td>
        </tr>
        <tr>
          <td>账号：</td>
          <td><el-input disabled v-model="patientData.pId"></el-input></td>
        </tr>
        <tr>
          <td>性别：</td>
          <td>
            <el-select :disabled="!isEdit" v-model="patientData.pGender" style="width: 100%">
              <el-option label="男" value="男"></el-option>
              <el-option label="女" value="女"></el-option>
            </el-select>
          </td>
        </tr>
        <tr>
          <td>手机号：</td>
          <td><el-input :disabled="!isEdit" v-model="patientData.pPhone"></el-input></td>
        </tr>
        <tr>
          <td>身份证号：</td>
          <td><el-input :disabled="!isEdit" v-model="patientData.pCard"></el-input></td>
        </tr>
        <tr>
          <td>邮箱：</td>
          <td><el-input :disabled="!isEdit" v-model="patientData.pEmail"></el-input></td>
        </tr>
        <tr>
          <td>出生日期：</td>
          <td>
            <el-date-picker
              v-if="isEdit"
              v-model="patientData.pBirthday"
              type="date"
              placeholder="选择日期"
              value-format="yyyy-MM-dd"
              style="width: 100%"
              @change="calculateAge"
            ></el-date-picker>
            <el-input v-else disabled v-model="patientData.pBirthday"></el-input>
          </td>
        </tr>
        <tr>
          <td>年龄：</td>
          <td><el-input disabled v-model="patientData.pAge"></el-input></td>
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
        <el-button v-if="isEdit" @click="savePatientInfo">保存信息</el-button>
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
  name: "PatientCard",
  data() {
    return {
      userId: "",
      patientData: {},
      isEdit: false,
      oldPassword: "",
      newPassword: "",
      confirmPassword: "",
      originalPatientData: {} // 保存原始数据用于取消操作
    };
  },
  computed: {
    // 检查密码是否已修改
    hasPasswordChanged() {
      return this.oldPassword || this.newPassword || this.confirmPassword;
    }
  },
  methods: {
    // 请求患者信息
    requestPatient() {
      request
          .get("doctor/findPatientById", {
            params: {
              pId: this.userId
            }
          })
          .then((res) => {
            if (res.data.status != 200) return this.$message.error("获取数据失败");
            this.patientData = res.data.data;
            // 保存原始数据副本
            this.originalPatientData = { ...this.patientData };
          });
    },
    // token解码
    tokenDecode(token) {
      if (token !== null) return jwtDecode(token);
    },
    // 编辑信息
    editPatient() {
      this.isEdit = true;
      // 保存编辑前的原始数据
      this.originalPatientData = { ...this.patientData };
    },
    // 计算年龄
    calculateAge() {
      if (this.patientData.pBirthday) {
        const birthDate = new Date(this.patientData.pBirthday);
        const today = new Date();
        let age = today.getFullYear() - birthDate.getFullYear();
        const monthDiff = today.getMonth() - birthDate.getMonth();
        
        // 如果当前月份小于出生月份，或者月份相同但日期小于出生日期，则年龄减1
        if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
          age--;
        }
        
        this.patientData.pAge = age;
      } else {
        this.patientData.pAge = null;
      }
    },
    // 保存信息（只保存基本信息，不处理密码）
    savePatientInfo() {
      // 前端数据验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      const cardRegex = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/;
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      
      if (!phoneRegex.test(this.patientData.pPhone)) {
        return this.$message.error("手机号格式不正确，请输入正确的中国手机号");
      }
      if (!cardRegex.test(this.patientData.pCard)) {
        return this.$message.error("身份证号格式不正确，请输入正确的中国身份证号");
      }
      if (!emailRegex.test(this.patientData.pEmail)) {
        return this.$message.error("邮箱格式不正确，请包含正确的@和域名");
      }

      // 确保密码字段不会被错误地更新到基本信息中
      const updateData = { ...this.patientData };
      // 移除密码相关字段，确保不会通过基本信息更新接口修改密码
      delete updateData.pPassword;

      // 重新计算年龄，确保数据一致性
      this.calculateAge();

      request
          .post("patient/updatePatientInfo", updateData)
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
        id: this.userId,
        oldPassword: this.oldPassword,
        newPassword: this.newPassword
      };

      console.log("发送病人密码更新请求:", requestData);

      request
          .post("patient/updatePassword", requestData, {
            headers: {
              'Content-Type': 'application/json'
            }
          })
          .then((res) => {
            console.log("病人密码更新响应:", res);
            if (res.data.status != 200) {
              console.error("病人密码更新失败:", res.data.msg);
              return this.$message.error(res.data.msg);
            }
            this.$message.success(res.data.msg);
            // 密码修改成功后重置密码字段
            this.resetPasswordFields();
          })
          .catch((error) => {
            console.error("病人密码更新请求失败:", error);
            this.$message.error("密码更新失败，请检查网络连接");
          });
    },
    // 取消编辑
    cancelEdit() {
      // 恢复原始数据
      this.patientData = { ...this.originalPatientData };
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
    this.userId = this.tokenDecode(getToken()).pId;
    this.requestPatient();
  }
};
</script>

<style lang="scss" scope>
td, th {
  white-space: nowrap;
  padding: 10px;
}
</style>