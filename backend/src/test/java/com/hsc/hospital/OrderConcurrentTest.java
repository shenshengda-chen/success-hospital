package com.hsc.hospital;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.mapper.OrderMapper;
import com.hsc.hospital.mapper.PatientUserMapper;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.entity.dto.request.AddOrderRequest;
import com.hsc.hospital.common.exception.SlotExhaustedException;
import com.hsc.hospital.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class OrderConcurrentTest {

    @Autowired private ArrangeMapper arrangeMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private DoctorUserMapper doctorMapper;
    @Autowired private PatientUserMapper patientMapper;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private SlotCacheService slotCacheService;
    @Autowired private OrderService orderService;

    private static final String AR_ID = "test209912250830";
    private static final String AR_TIME = "2099-12-25";
    private static final Integer D_ID = 9999;
    private static final int THREAD_COUNT = 10;
    private static final int INITIAL_SLOTS = 5;

    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger failCount = new AtomicInteger(0);

    @BeforeEach
    public void setup() {
        // 初始化医生
        Doctor doctor = doctorMapper.selectById(D_ID);
        if (doctor == null) {
            doctor = new Doctor();
            doctor.setDId(D_ID);
            doctor.setDName("测试医生");
            doctor.setDSection("测试科室");
            doctor.setDState(1);
            doctor.setDPrice(50.0);
            doctorMapper.insert(doctor);
        }

        // 初始化患者
        for (int i = 0; i < THREAD_COUNT; i++) {
            int patientId = 1000 + i;
            Patient patient = patientMapper.selectById(patientId);
            if (patient == null) {
                patient = new Patient();
                patient.setPId(patientId);
                patient.setPName("测试患者" + i);
                patient.setPPassword("123456");
                patient.setPGender("男");
                patient.setPCard("11010120000101" + String.format("%04d", i));
                patient.setPPhone("1380013800" + i);
                patient.setPState(1);
                patientMapper.insert(patient);
            }
        }

        // 初始化排班
        Arrange arrange = arrangeMapper.selectById(AR_ID);
        if (arrange == null) {
            arrange = new Arrange();
            arrange.setArId(AR_ID);
            arrange.setArTime(AR_TIME);
            arrange.setDId(D_ID);
            arrange.setTotalSlots(INITIAL_SLOTS);
            arrange.setRemainingSlots(INITIAL_SLOTS);
            arrangeMapper.insert(arrange);
        } else {
            arrange.setRemainingSlots(INITIAL_SLOTS);
            arrangeMapper.updateById(arrange);
        }
        slotCacheService.initSlot(AR_ID, INITIAL_SLOTS);

        // 清理测试订单（使用Lambda查询）
        List<Orders> testOrders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getDId, D_ID)
                .likeRight(Orders::getOStart, AR_TIME));
        if (!testOrders.isEmpty()) {
            for (Orders order : testOrders) {
                orderMapper.deleteById(order.getOId());
            }
        }
        System.out.println("📌 测试环境初始化完成，初始号源：" + INITIAL_SLOTS);
    }

    @Test
    public void testSimpleConcurrency() throws InterruptedException {
        System.out.println("\n===== 开始简化并发测试 =====");
        System.out.println("并发线程数：" + THREAD_COUNT);
        System.out.println("初始号源：" + INITIAL_SLOTS);

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            int patientId = 1000 + i;
            executor.submit(() -> {
                try {
                    // 直接调用挂号逻辑
                    boolean success = addOrderDirectly(patientId, D_ID, AR_TIME + " 08:30");

                    if (success) {
                        successCount.incrementAndGet();
                        System.out.printf("✓ 患者[%d]挂号成功%n", patientId);
                    } else {
                        failCount.incrementAndGet();
                        System.out.printf("✗ 患者[%d]挂号失败（号源不足）%n", patientId);
                    }
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    System.out.printf("✗ 患者[%d]挂号异常：%s%n", patientId, e.getMessage());
                }
            });
        }

        executor.shutdown();
        // 检查awaitTermination结果
        boolean terminated = executor.awaitTermination(10, TimeUnit.SECONDS);
        if (!terminated) {
            System.out.println("⚠️  部分线程在超时时间内未完成");
            List<Runnable> runningTasks = executor.shutdownNow();
            System.out.println("已中断的任务数：" + runningTasks.size());
        }

        // 验证结果
        int finalSlots = arrangeMapper.selectById(AR_ID).getRemainingSlots();
        int actualOrders = getActualOrdersCount();

        System.out.println("\n===== 测试结果 =====");
        System.out.println("成功挂号：" + successCount.get());
        System.out.println("失败挂号：" + failCount.get());
        System.out.println("最终号源：" + finalSlots);
        System.out.println("实际订单：" + actualOrders);
        System.out.println("号源守恒：" + (INITIAL_SLOTS == finalSlots + actualOrders));
    }

    @Test
    public void testAddOrderServiceWithoutRedisWarmup() throws InterruptedException {
        slotCacheService.deleteSlot(AR_ID);
        successCount.set(0);
        failCount.set(0);

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            int patientId = 1000 + i;
            executor.submit(() -> {
                try {
                    AddOrderRequest request = new AddOrderRequest();
                    request.setPId(patientId);
                    request.setDId(D_ID);
                    request.setOStart(AR_TIME + " 08:30:00.00");
                    orderService.addOrder(request, AR_ID);
                    successCount.incrementAndGet();
                } catch (SlotExhaustedException e) {
                    failCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    System.err.println("挂号异常：" + e.getMessage());
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(15, TimeUnit.SECONDS);

        int finalSlots = arrangeMapper.selectById(AR_ID).getRemainingSlots();
        int actualOrders = getActualOrdersCount();
        assertEquals(INITIAL_SLOTS, finalSlots + actualOrders);
        assertEquals(INITIAL_SLOTS, successCount.get());
        assertEquals(THREAD_COUNT - INITIAL_SLOTS, failCount.get());
    }

    /**
     * 直接添加订单的方法，使用显式事务管理
     */
    public boolean addOrderDirectly(Integer pId, Integer dId, String oStart) {
        // 创建事务定义
        DefaultTransactionDefinition transactionDefinition = new DefaultTransactionDefinition();
        transactionDefinition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

        // 开始事务
        TransactionStatus status = transactionManager.getTransaction(transactionDefinition);

        try {
            // 使用ArrangeMapper中已有的悲观锁查询方法
            Arrange arrange = arrangeMapper.selectArrangeForUpdate(AR_ID);
            if (arrange == null) {
                throw new RuntimeException("排班信息不存在");
            }

            // 检查剩余号源
            if (arrange.getRemainingSlots() <= 0) {
                transactionManager.rollback(status);
                return false; // 号源已满
            }

            // 扣减号源（使用带有条件检查的方法）
            int updateCount = arrangeMapper.decreaseRemainingSlots(AR_ID);
            if (updateCount == 0) {
                transactionManager.rollback(status);
                return false; // 扣减失败，说明号源已被其他线程占用
            }

            // 创建订单并设置必填字段
            Orders order = new Orders();
            order.setPId(pId);
            order.setDId(dId);
            order.setOStart(oStart);
            order.setOState(0); // 待诊断状态
            order.setOPriceState(0); // 未缴费状态

            orderMapper.insert(order);

            // 提交事务
            transactionManager.commit(status);
            return true;
        } catch (Exception e) {
            // 回滚事务
            transactionManager.rollback(status);
            // 记录异常信息以便调试
            System.err.println("挂号失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 统计当前排班的订单数量（使用Lambda查询）
     */
    private int getActualOrdersCount() {
        List<Orders> orders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getDId, D_ID)
                .likeRight(Orders::getOStart, AR_TIME));
        return orders.size();
    }

    @AfterEach
    public void cleanup() {
        // 清理测试订单（使用Lambda查询）
        List<Orders> testOrders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getDId, D_ID)
                .likeRight(Orders::getOStart, AR_TIME));
        if (!testOrders.isEmpty()) {
            for (Orders order : testOrders) {
                orderMapper.deleteById(order.getOId());
            }
        }

        // 清理测试患者
        for (int i = 0; i < THREAD_COUNT; i++) {
            patientMapper.deleteById(1000 + i);
        }

        arrangeMapper.deleteById(AR_ID);
        slotCacheService.deleteSlot(AR_ID);
        doctorMapper.deleteById(D_ID);
    }
}