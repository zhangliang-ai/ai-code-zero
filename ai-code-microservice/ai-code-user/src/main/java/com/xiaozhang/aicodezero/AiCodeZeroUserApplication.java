package com.xiaozhang.aicodezero;

//import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
//@EnableDubbo
@MapperScan("com.xiaozhang.aicodezero.mapper")
@ComponentScan("com.xiaozhang")
public class AiCodeZeroUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiCodeZeroUserApplication.class, args);
    }
}