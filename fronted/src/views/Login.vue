<template>
    <div class="login-index" :style="backgroundDiv">
        <div class="login-window-index">
            <!--登录标题-->
            <div class="login-header">
                <img src="../assets/logo.png" class="logo-img">
                <span class="hospital-title">HSC医院专业医疗服务</span>
            </div>

            <!--登录表单-->
            <el-form
                :model="loginForm"
                :rules="loginRules"    
                ref="ruleForm"
                class="loginForm"
            >
                <!--用户名-->
                <el-form-item prop="id">
                    <el-input 
                        v-model="loginForm.id" 
                        placeholder="请输入账号"
                        class="login-input"
                    >
                        <i slot="prefix" class="iconfont icon-login-user input-icon"></i>
                    </el-input>
                </el-form-item>

                <!--密码-->
                <el-form-item prop="password">
                    <el-input 
                        v-model="loginForm.password" 
                        placeholder="请输入密码"
                        show-password
                        class="login-input"
                    >
                        <i slot="prefix" class="iconfont icon-login-password input-icon"></i>
                    </el-input>
                </el-form-item>

                <!-- 验证码 -->
                <el-form-item prop="captcha" class="captcha-item">
                    <div class="captcha-container">
                        <el-input 
                            v-model="loginForm.captcha" 
                            placeholder="请输入验证码"
                            class="captcha-input"
                            @keyup.enter="submitLoginForm('ruleForm')"
                        >
                            <i slot="prefix" class="iconfont icon-security input-icon"></i>
                        </el-input>
                        <div class="captcha-image-wrapper">
                            <img 
                                :src="captchaImage" 
                                alt="验证码" 
                                class="captcha-image"
                                @click="refreshCaptcha"
                            />
                            <div class="captcha-refresh" @click="refreshCaptcha">
                                <i class="iconfont icon-refresh refresh-icon"></i>
                            </div>
                        </div>
                    </div>
                </el-form-item>



                <el-form-item class="login-buttons">
                    <el-button
                        type="primary"
                        class="login-btn"
                        @click="submitLoginForm('ruleForm')"
                    >
                        <i class="iconfont icon-login-button btn-icon"></i>
                        登录
                    </el-button>
                    <el-button
                        type="success"
                        class="register-btn"
                        @click="registerFormVisible = true"
                    >
                        <i class="iconfont icon-login-register btn-icon"></i>
                        注册
                    </el-button>
                </el-form-item>
            </el-form>
        </div>

        <!-- 注册对话框 -->
        <el-dialog 
            title="用户注册" 
            :visible.sync="registerFormVisible"
            width="500px"
            class="register-dialog"
        >
            <el-form
                :model="registerForm"
                :rules="registerRules"
                ref="registerForm"
                label-width="100px"
            >
                <el-form-item label="账号" prop="pId">
                    <el-input v-model.number="registerForm.pId"></el-input>
                </el-form-item>

                <el-form-item label="密码" prop="pPassword">
                  <el-input v-model="registerForm.pPassword" show-password></el-input>
                </el-form-item>

                <el-form-item label="姓名" prop="pName">
                    <el-input v-model="registerForm.pName"></el-input>
                </el-form-item>

                <el-form-item label="性别" prop="pGender">
                    <el-radio-group v-model="registerForm.pGender">
                        <el-radio label="男">男</el-radio>
                        <el-radio label="女">女</el-radio>
                    </el-radio-group>
                </el-form-item>

                <el-form-item label="出生日期" prop="pBirthday">
                    <el-date-picker
                        v-model="registerForm.pBirthday"
                        type="date"
                        placeholder="选择日期"
                        value-format="yyyy-MM-dd"
                        style="width: 100%"
                    >
                    </el-date-picker>
                </el-form-item>

                <el-form-item label="手机号" prop="pPhone">
                    <el-input v-model="registerForm.pPhone"></el-input>
                </el-form-item>

                <el-form-item label="邮箱" prop="pEmail">
                    <el-input v-model="registerForm.pEmail"></el-input>
                </el-form-item>

                <el-form-item label="身份证号" prop="pCard">
                    <el-input v-model="registerForm.pCard"></el-input>
                </el-form-item>

            </el-form>

            <div slot="footer" class="dialog-footer">
                <el-button @click="registerFormVisible = false" class="cancel-btn">
                    <i class="iconfont icon-cancel-button"></i>
                    取 消
                </el-button>
                <el-button type="primary" @click="register('registerForm')" class="confirm-btn">
                    <i class="iconfont icon-sure-button"></i>
                    确 定
                </el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
import request from "@/utils/request.js";
import { setToken } from "@/utils/storage.js";
import captcha from "@/utils/captcha.js"; // 引入验证码工具

export default {
    name: "Login",
    data() {
        var validatePhone = (rule, value, callback) => {
            if (value === undefined) {
                callback(new Error("请输入手机号"));
            } else {
                let reg =/^1(3[0-9]|4[5,7]|5[0,1,2,3,5,6,7,8,9]|6[2,5,6,7]|7[0,1,7,8]|8[0-9]|9[1,8,9])\d{8}$/;
                if (!reg.test(value)) {
                    callback(new Error("请输入合法的手机号"));
                }
                callback();
            }
        };
        var validateCard = (rule, value, callback) => {
            if (value === undefined) {
                callback(new Error("请输入身份证号"));
            } else {
                let reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
                if (!reg.test(value)) {
                    callback(new Error("请输入合法的身份证号码"));
                }
                callback();
            }
        };
        
        // 验证码验证规则
        var validateCaptcha = (rule, value, callback) => {
            if (!value) {
                callback(new Error("请输入验证码"));
            } else if (value.toLowerCase() !== this.captchaCode.toLowerCase()) {
                callback(new Error("验证码不正确"));
            } else {
                callback();
            }
        };

        return {
            // 背景图片
            backgroundDiv: {
                backgroundImage: "url(" + require("../assets/homepage-back.jpg") + ")",
                backgroundRepeat: "no-repeat",
                backgroundSize: "100% 100%",
            },
            // 验证码相关
            captchaImage: '',
            captchaCode: '',
            // 登录表单
            loginForm: {
                id: "",
                password: "",
                captcha: ""
            },
            loginRules: {
                id: [
                    {
                        required: true,
                        message: "请输入账号编号",
                        trigger: "blur",
                    },
                    {
                        min: 3,
                        max: 50,
                        message: "长度在 3到 50 个字符",
                        trigger: "blur",
                    },
                ],
                password: [
                    { required: true, message: "请输入密码", trigger: "blur" },
                ],
                captcha: [
                    { validator: validateCaptcha, trigger: "blur" }
                ]
            },
            findRole: "患者",
            // 找回密码
            findFormVisible: false,
            findForm: {
                code: "",
                newPassword: "",
                checkPassword: "",
                pEmail: "",
            },

            findRules: {
                pEmail: [
                    {
                        required: true,
                        message: "请输入邮箱地址",
                        trigger: "blur",
                    },
                    {
                        type: "email",
                        message: "请输入正确的邮箱地址",
                        trigger: ["blur", "change"],
                    },
                ],
                code: [
                    {
                        required: true,
                        message: "请输入验证码",
                        trigger: "blur",
                    },
                ],
                newPassword: [{ required: true, message: "请输入新密码", trigger: "blur" }],
                checkPassword: [{ required: true, message: "请确认密码", trigger: "blur" }],
            },
            totalTime: 60,
            content: "发送验证码",
            canClick: true,
            //注册
            registerFormVisible: false,
            registerForm: {
                pGender: "男",
            },
            registerRules: {
                pId: [
                    { required: true, message: "请输入账号", trigger: "blur" },
                    {
                        type: "number",
                        message: "账号必须数字类型",
                        trigger: "blur",
                    },
                ],
                pPassword: [
                    { required: true, message: "请输入密码", trigger: "blur" },
                    {
                        min: 4,
                        max: 50,
                        message: "长度在 4到 50 个字符",
                        trigger: "blur",
                    },
                ],
                pName: [
                    { required: true, message: "请输入姓名", trigger: "blur" },
                    {
                        min: 2,
                        max: 8,
                        message: "长度在 2到 8 个字符",
                        trigger: "blur",
                    },
                ],
                pEmail: [
                    { required: true, message: "请输入邮箱", trigger: "blur" },
                    {
                        type: "email",
                        message: "请输入正确的邮箱地址",
                        trigger: ["blur", "change"],
                    },
                ],
                pPhone: [{ validator: validatePhone, trigger: "blur" }],
                pCard: [{ validator: validateCard, trigger: "blur" }],
                pBirthday: [
                    {
                        required: true,
                        message: "选择出生日期",
                        trigger: "blur",
                    },
                ],
            },
        };
    },
    mounted() {
        // 初始化时生成验证码
        this.refreshCaptcha();
    },
    methods: {
        // 生成验证码
        refreshCaptcha() {
            const captchaData = captcha.generate();
            this.captchaImage = captchaData.image;
            this.captchaCode = captchaData.code;
            this.loginForm.captcha = '';
        },

        // 验证验证码
        validateCaptcha() {
            if (!this.loginForm.captcha) {
                this.$message.error("请输入验证码");
                return false;
            }
            if (this.loginForm.captcha.toLowerCase() !== this.captchaCode.toLowerCase()) {
                this.$message.error("验证码不正确");
                this.refreshCaptcha();
                return false;
            }
            return true;
        },

        //点击注册确认按钮
        register(formName) {
            this.$refs[formName].validate((valid) => {
                if (valid) {
                    request
                        .get("patient/addPatient", {
                            params: {
                                pId: this.registerForm.pId,
                                pName: this.registerForm.pName,
                                pPassword: this.registerForm.pPassword,
                                pGender: this.registerForm.pGender,
                                pEmail: this.registerForm.pEmail,
                                pPhone: this.registerForm.pPhone,
                                pCard: this.registerForm.pCard,
                                pBirthday: this.registerForm.pBirthday,
                            },
                        })
                        .then((res) => {
                            if (res.data.status !== 200)
                                return this.$message.error(
                                    res.data.msg || "账号或邮箱已被占用！"
                                );
                            this.registerFormVisible = false;
                            this.$message.success("注册成功！");
                        });
                } else {
                    return false;
                }
            });
        },
        
        //提交表单
        submitLoginForm(formName) {
            // 先验证验证码
            if (!this.validateCaptcha()) {
                return;
            }
            
            if (!/^\d+$/.test(this.loginForm.id)) {
                this.$message.error("用户名有误");
                return;
            }
            
            this.$refs[formName].validate((valid) => {
                if (valid) {
                    var params = new URLSearchParams();
                    params.append("id", this.loginForm.id);
                    params.append("password", this.loginForm.password);

                    request
                        .post("auth/login", params)
                        .then((res) => {
                            if (res.data.status != 200) {
                                return this.$message.error(
                                    res.data.msg || "用户名或密码错误"
                                );
                            }
                            
                            const { token, defaultRole } = res.data.data;
                            setToken(token);
                            
                            // 根据默认角色跳转到不同的页面
                            if (defaultRole === "管理员") {
                                this.$router.push("/adminLayout");
                            } else if (defaultRole === "医生") {
                                this.$router.push("/doctorLayout");
                            } else {
                                this.$router.push("/patientLayout");
                            }
                        })
                        .catch((error) => {
                            let errorMsg = "服务器异常";
                            if (error.response && error.response.data) {
                                errorMsg += "：" + error.response.data;
                            }
                            this.$message.error(errorMsg);
                        });
                } else {
                    return false;
                }
            });
        },
    },
};
</script>

<style lang="scss" scoped>
.login-index {
    background: #ffffff;
    height: 100vh;
    min-height: 600px;
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
}

.login-window-index {
    width: 420px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
    padding: 40px 35px;
    position: relative;
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.2);
}

.login-header {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 30px;
    
    .logo-img {
        width: 60px;
        height: 60px;
        margin-right: 15px;
    }
    
    .hospital-title {
        font-size: 20px;
        font-weight: 600;
        color: #409EFF;
        letter-spacing: 1px;
    }
}

.loginForm {
    .login-input {
        ::v-deep .el-input__inner {
            height: 44px;
            border-radius: 8px;
            border: 1px solid #e4e7ed;
            padding-left: 40px;
            font-size: 14px;
            transition: all 0.3s;
            
            &:hover {
                border-color: #c0c4cc;
            }
            
            &:focus {
                border-color: #409EFF;
                box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
            }
        }
    }
    
    .input-icon {
        font-size: 18px;
        color: #909399;
        margin-left: 8px;
    }
}

.captcha-item {
    margin-bottom: 20px;
}

.captcha-container {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .captcha-input {
        flex: 1;
        
        ::v-deep .el-input__inner {
            height: 44px;
            border-radius: 8px;
            border: 1px solid #e4e7ed;
            padding-left: 40px;
            font-size: 14px;
        }
    }
    
    .captcha-image-wrapper {
        position: relative;
        width: 120px;
        height: 44px;
        border-radius: 8px;
        overflow: hidden;
        cursor: pointer;
        border: 1px solid #e4e7ed;
        transition: all 0.3s;
        
        &:hover {
            border-color: #409EFF;
            box-shadow: 0 0 8px rgba(64, 158, 255, 0.2);
            
            .captcha-refresh {
                opacity: 1;
                background: rgba(0, 0, 0, 0.3);
            }
        }
        
        .captcha-image {
            width: 100%;
            height: 100%;
            object-fit: cover;
        }
        
        .captcha-refresh {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            background: rgba(0, 0, 0, 0.2);
            opacity: 0;
            transition: all 0.3s;
            
            .refresh-icon {
                color: white;
                font-size: 18px;
            }
        }
    }
}

.role_radio {
    margin-bottom: 25px;
    
    ::v-deep .el-radio-group {
        display: flex;
        gap: 8px;
    }
    
    ::v-deep .el-radio-button {
        flex: 1;
        
        .el-radio-button__inner {
            width: 100%;
            border-radius: 6px;
            border: 1px solid #e4e7ed;
            background: white;
            color: #606266;
            padding: 10px 0;
            transition: all 0.3s;
            
            &:hover {
                color: #409EFF;
                border-color: #c6e2ff;
            }
        }
        
        &.is-active {
            .el-radio-button__inner {
                background: #409EFF;
                border-color: #409EFF;
                color: white;
                box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
            }
        }
    }
}

.login-buttons {
    display: flex;
    gap: 12px;
    margin-top: 10px;
    
    .login-btn, .register-btn {
        flex: 1;
        height: 44px;
        border-radius: 8px;
        font-size: 16px;
        font-weight: 500;
        letter-spacing: 1px;
        transition: all 0.3s;
        
        .btn-icon {
            margin-right: 6px;
            font-size: 18px;
        }
    }
    
    .login-btn {
        background: linear-gradient(135deg, #409EFF, #66b1ff);
        border: none;
        
        &:hover {
            background: linear-gradient(135deg, #66b1ff, #409EFF);
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
        }
    }
    
    .register-btn {
        background: linear-gradient(135deg, #67c23a, #85ce61);
        border: none;
        
        &:hover {
            background: linear-gradient(135deg, #85ce61, #67c23a);
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
        }
    }
}

.register-dialog {
    ::v-deep .el-dialog {
        border-radius: 12px;
        overflow: hidden;
    }
    
    ::v-deep .el-dialog__header {
        background: linear-gradient(135deg, #409EFF, #66b1ff);
        
        .el-dialog__title {
            color: white;
            font-weight: 500;
        }
        
        .el-dialog__headerbtn .el-dialog__close {
            color: white;
        }
    }
}

.dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    
    .cancel-btn, .confirm-btn {
        height: 40px;
        padding: 0 24px;
        border-radius: 6px;
        font-size: 14px;
        
        i {
            margin-right: 6px;
        }
    }
}

// 响应式调整
@media (max-width: 768px) {
    .login-window-index {
        width: 90%;
        padding: 30px 25px;
    }
    
    .captcha-container {
        flex-direction: column;
        gap: 10px;
        
        .captcha-image-wrapper {
            width: 100%;
            height: 50px;
        }
    }
}

// 动画效果
@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(10px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.login-window-index {
    animation: fadeIn 0.5s ease-out;
}
</style>