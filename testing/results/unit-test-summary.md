# 自动化单元测试结果摘要

- 测试软件：JUnit 5、Spring Boot Test、Mockito、JaCoCo
- 执行命令：`mvn test`
- 执行目录：`backend`
- 执行结果：26 个测试执行，0 失败，0 错误，1 个 Selenium E2E 开关测试默认跳过
- JaCoCo 报告：`backend/target/site/jacoco/index.html`
- 整屏截图：`C:\Users\lenovo\Desktop\picture\自动化单元测试_JUnit_JaCoCo.png`
- 截图校验：通过，尺寸 `1707x1067`

## 核心模块覆盖情况

| 模块/类 | 行覆盖率 |
| --- | ---: |
| RedisConfig | 100.00% |
| BusinessException | 100.00% |
| ErrorCode | 100.00% |
| RateLimitAspect | 90.00% |
| RateLimitKeyResolver | 75.00% |
| GlobalExceptionHandler | 75.00% |
| HospitalCacheService | 65.22% |
| SlotCacheService | 61.11% |

说明：本课程目标按核心重构模块统计；全项目包含大量未纳入本阶段自动化验证的 Controller、Service 和数据展示代码，因此全项目总行覆盖率低于核心模块覆盖率。
