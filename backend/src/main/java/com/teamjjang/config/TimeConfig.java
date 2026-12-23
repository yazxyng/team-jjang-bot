package com.teamjjang.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class TimeConfig {
    /** 마감일과 "오늘"은 한국 시간을 기준으로 판단한다. */
    @Bean
    public Clock clock() { return Clock.system(ZoneId.of("Asia/Seoul")); }
}
