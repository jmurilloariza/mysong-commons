package com.mysong.commons.config;

import com.mysong.commons.aspect.ControllerLoggingAspect;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public ControllerLoggingAspect controllerLoggingAspect() {
    return new ControllerLoggingAspect();
  }

}
