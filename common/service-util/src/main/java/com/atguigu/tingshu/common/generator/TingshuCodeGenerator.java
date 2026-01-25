package com.atguigu.tingshu.common.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.converts.MySqlTypeConvert;
import com.baomidou.mybatisplus.generator.config.querys.MySqlQuery;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.*;

public class TingshuCodeGenerator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("================================================");
        System.out.println("        听书项目代码生成器 - MyBatis-Plus");
        System.out.println("================================================");
        System.out.println();

        System.out.print("请输入数据库URL (如: jdbc:mysql://localhost:3306/tingshu?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true): ");
        String url = scanner.nextLine();

        System.out.print("请输入数据库用户名: ");
        String username = scanner.nextLine();

        System.out.print("请输入数据库密码: ");
        String password = scanner.nextLine();

        System.out.print("请输入模块名 (如: point, user, album): ");
        String moduleName = scanner.nextLine();

        System.out.print("请输入表名，多个表用逗号分隔 (如: points_rule,points_record): ");
        String tableNamesStr = scanner.nextLine();
        String[] tableNames = tableNamesStr.split(",");

        System.out.print("请输入作者名: ");
        String author = scanner.nextLine();

        System.out.print("请输入生成路径 (直接回车使用默认路径): ");
        String outputDir = scanner.nextLine();
        if (outputDir == null || outputDir.trim().isEmpty()) {
            outputDir = System.getProperty("user.dir") + "/src/main/java";
        }

        System.out.println();
        System.out.println("正在生成代码，请稍候...");
        System.out.println();

        generateCode(url, username, password, moduleName, Arrays.asList(tableNames), author, outputDir);

        System.out.println();
        System.out.println("================================================");
        System.out.println("代码生成完成！");
        System.out.println("================================================");
        scanner.close();
    }

    private static void generateCode(String url, String username, String password, String moduleName,
                                      List<String> tableNames, String author, String outputDir) {
        String parentPackage = "com.atguigu.tingshu";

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
    }
}
