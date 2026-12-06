package com.shop.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 扫描 Mapper 接口，具体 SQL 均位于 resources/mapper/*.xml。
 */
@Configuration
@MapperScan("com.shop.mapper")
public class MyBatisConfig {
}
