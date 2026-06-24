package com.hsc.hospital.common.exception;

import com.hsc.hospital.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public R<?> handleBusiness(BusinessException e) {
    if (log.isWarnEnabled()) {
      log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMsg());
    }
    return R.fail(e.getCode(), e.getMsg());
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
  public R<?> handleValidation(Exception e) {
    if (log.isWarnEnabled()) {
      log.warn("参数校验失败: {}", e.getMessage());
    }
    return R.fail(ErrorCode.BAD_REQUEST);
  }

  @ExceptionHandler(Exception.class)
  public R<?> handleUnknown(Exception e) {
    if (log.isErrorEnabled()) {
      log.error("系统异常", e);
    }
    return R.fail(ErrorCode.INTERNAL_ERROR);
  }
}
