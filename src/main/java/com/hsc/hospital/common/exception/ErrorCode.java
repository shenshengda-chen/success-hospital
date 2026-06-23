package com.hsc.hospital.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // 通用 10xxx
    BAD_REQUEST(10001, "请求参数错误"),
    NOT_FOUND(10002, "资源不存在"),
    RATE_LIMITED(10003, "接口调用过于频繁，请稍后再试"),

    // 挂号 / 排班 20xxx
    ARRANGE_NOT_FOUND(20001, "排班信息不存在"),
    SLOT_EXHAUSTED(20002, "号源已满"),
    DUPLICATE_ORDER(20003, "当前时间段存在未诊断的挂号单"),
    ORDER_SAVE_FAILED(20004, "挂号单保存失败"),

    // 医生 / 通用业务 30xxx
    DOCTOR_NOT_FOUND(30001, "医生不存在"),
    OPERATION_FAILED(30002, "操作失败"),

    // 系统 50xxx
    INTERNAL_ERROR(50000, "系统繁忙，请稍后重试");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
