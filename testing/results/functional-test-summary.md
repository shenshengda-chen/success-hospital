# 自动化功能测试结果摘要

- 测试软件：Selenium WebDriver、Chrome
- 执行命令：`mvn "-Dtest=PatientAppointmentSeleniumTest" "-Dselenium.e2e=true" "-Dselenium.frontend.url=http://localhost:8090" test`
- 测试流程：患者登录 -> 选择科室 -> 查询排班 -> 提交挂号 -> 查看挂号记录
- 执行结果：1 个 Selenium 功能测试执行，0 失败，0 错误
- 截图前处理：执行 `testing/scripts/dismiss-chrome-warnings.ps1` 检测并取消 Chrome 警告控件
- 整屏截图：`C:\Users\lenovo\Desktop\picture\自动化功能测试_Selenium.png`
- 截图校验：通过，尺寸 `1707x1067`

说明：Selenium 启动参数已关闭 Chrome 自动化提示开关，并在截图前执行警告检测脚本，避免浏览器警告遮挡报告截图。
