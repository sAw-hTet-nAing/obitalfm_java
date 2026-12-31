package com.saw.orbitalfm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.saw.orbitalfm.mapper")
public class OrbitalfmApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrbitalfmApplication.class, args);
    }

}
