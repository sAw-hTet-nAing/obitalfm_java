package com.saw.obitalfm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.saw.obitalfm.mapper")
public class ObitalfmApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObitalfmApplication.class, args);
    }

}
