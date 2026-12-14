package com.gamecommunity;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.gamecommunity.mapper")
@EnableScheduling
public class GameCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameCommunityApplication.class, args);
    }
}
