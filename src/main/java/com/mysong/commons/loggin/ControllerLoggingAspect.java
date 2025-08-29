package com.mysong.commons.loggin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class ControllerLoggingAspect {

  @Around("within(@org.springframework.web.bind.annotation.RestController *)")
  public Object logController(ProceedingJoinPoint pjp) throws Throwable {
    long start = System.currentTimeMillis();
    Instant timestamp = Instant.now();

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    HttpServletRequest request = attrs != null ? attrs.getRequest() : null;
    HttpServletResponse response = attrs != null ? attrs.getResponse() : null;

    String methodName = pjp.getSignature().toShortString();
    Object[] args = pjp.getArgs();

    if (request != null) {
      log.info("[{}] {} {} at {} | Args: {}",
          request.getMethod(),
          request.getRequestURI(),
          methodName,
          timestamp,
          Arrays.toString(args));
    }

    try {
      Object result = pjp.proceed();

      long elapsed = System.currentTimeMillis() - start;

      if (response != null) {
        log.info("[{}] {} completed in {} ms | Response status: {} | Result: {}",
            request.getMethod(),
            methodName,
            elapsed,
            response.getStatus(),
            result);
      } else {
        log.info("{} completed in {} ms | Result: {}",
            methodName,
            elapsed,
            result);
      }

      return result;
    } catch (Throwable t) {
      long elapsed = System.currentTimeMillis() - start;
      log.error("Error in {} after {} ms: {}", methodName, elapsed, t.getMessage(), t);
      throw t;
    }
  }

}
