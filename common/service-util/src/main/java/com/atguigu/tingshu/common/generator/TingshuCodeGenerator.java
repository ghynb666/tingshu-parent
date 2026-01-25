package com.atguigu.tingshu.common.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.converts.MySqlTypeConvert;
import com.baomidou.mybatisplus.generator.config.querys.MySqlQuery;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.*;

public class TingshuCodeGenerator {

    public static void main(String[] args) {
        generateCode();
    }

    private static void generateCode() {
        String parentPackage = "com.atguigu.tingshu";

        //  根据实际情况修改数据库连接配置
        String url = "jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "your_password";
        //  根据实际情况修改模块名
        String moduleName = "point";
        //  根据实际情况修改作者名
        String author = "YourName";
        //  根据实际情况修改输出目录
        String outputDir = System.getProperty("user.dir") + "/src/main/java";

        //根据实际情况修改需要生成代码的表名
        String[] tableNames = {"points_rule", "points_record"};

        System.out.println("================================================");
        System.out.println("        听书项目代码生成器 - MyBatis-Plus");
        System.out.println("================================================");
        System.out.println();
        System.out.println("模块名: " + moduleName);
        System.out.println("表名: " + Arrays.toString(tableNames));
        System.out.println("作者: " + author);
        System.out.println();
        System.out.println("正在生成代码，请稍候...");
        System.out.println();

        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> builder
                        .author(author)
                        .dateType(DateType.ONLY_DATE)
                        .commentDate("yyyy-MM-dd")
                        .enableSwagger()
                        .outputDir(outputDir)
                )
                .dataSourceConfig(builder -> builder
                        .dbQuery(new MySqlQuery())
                        .typeConvert(new MySqlTypeConvert())
                )
                .packageConfig(builder -> builder
                        .parent(parentPackage)
                        .entity("model." + moduleName)
                        .mapper(moduleName + ".mapper")
                        .service(moduleName + ".service")
                        .serviceImpl(moduleName + ".service.impl")
                        .controller(moduleName + ".api")
                        .xml("src/main/resources/mapper/" + moduleName)
                )
                .strategyConfig(builder -> builder
                        .addTablePrefix("tingshu_", "sys_")
                        .entityBuilder()
                        .superClass("com.atguigu.tingshu.model.base.BaseEntity")
                        .addSuperEntityColumns("id", "create_time", "update_time", "is_deleted")
                        .enableLombok()
                        .enableTableFieldAnnotation()
                        .controllerBuilder()
                        .superClass(parentPackage + ".common.base.BaseController")
                        .enableRestStyle()
                        .enableHyphenStyle()
                        .mapperBuilder()
                        .superClass(parentPackage + ".common.base.BaseMapper")
                        .enableMapperAnnotation()
                )
                .templateConfig(builder -> builder
                        .entity("templates/entity.java")
                        .mapper("templates/mapper.java")
                        .service("templates/service.java")
                        .serviceImpl("templates/serviceImpl.java")
                        .controller("templates/controller.java")
                        .xml(null)
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();

        System.out.println();
        System.out.println("================================================");
        System.out.println("代码生成完成！");
        System.out.println("================================================");
    }
}
