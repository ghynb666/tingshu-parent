// 文件路径：d:\develop\code\202512_project\tingshu\tingshu-parent\service\service-point\src\main\java\com\atguigu\tingshu\point\PointApplication.java

package com.atguigu.tingshu.point;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class PointApplication {
    public static void main(String[] args) {
        SpringApplication.run(PointApplication.class, args);
    }
}