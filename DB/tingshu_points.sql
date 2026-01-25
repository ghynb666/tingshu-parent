/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80040 (8.0.40)
 Source Host           : localhost:3306
 Source Schema         : tingshu_points

 Target Server Type    : MySQL
 Target Server Version : 80040 (8.0.40)
 File Encoding         : 65001

 Date: 25/01/2026 21:30:49
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for points_record
-- ----------------------------
DROP TABLE IF EXISTS `points_record`;
CREATE TABLE `points_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `order_id` bigint NULL DEFAULT NULL COMMENT '订单ID（关联业务订单）',
  `points_change` bigint NOT NULL COMMENT '积分变动量（正数为增加，负数为减少）',
  `before_balance` bigint NOT NULL COMMENT '变动前余额',
  `after_balance` bigint NOT NULL COMMENT '变动后余额',
  `points_type` tinyint NOT NULL COMMENT '积分类型（1：消费返还，2：积分兑换，3：活动奖励）',
  `business_type` tinyint NOT NULL COMMENT '业务类型（1：商品购买，2：订阅，3：打赏）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE COMMENT '用户ID索引',
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE COMMENT '订单ID索引',
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE COMMENT '创建时间索引',
  INDEX `idx_user_points_type`(`user_id` ASC, `points_type` ASC) USING BTREE COMMENT '用户ID和积分类型组合索引',
  INDEX `idx_user_business_type`(`user_id` ASC, `business_type` ASC) USING BTREE COMMENT '用户ID和业务类型组合索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分变动记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for points_rule
-- ----------------------------
DROP TABLE IF EXISTS `points_rule`;
CREATE TABLE `points_rule`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `rule_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '规则名称',
  `rule_type` tinyint NOT NULL DEFAULT 1 COMMENT '规则类型（1：固定比例，2：阶梯比例）',
  `ratio` decimal(5, 4) NOT NULL COMMENT '返还比例',
  `min_amount` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT '最小金额',
  `max_amount` decimal(12, 2) NOT NULL COMMENT '最大金额',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_rule_name`(`rule_name` ASC) USING BTREE COMMENT '规则名称唯一索引',
  INDEX `idx_points_rule_status`(`status` ASC) USING BTREE,
  INDEX `idx_points_rule_type`(`rule_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user_points_balance
-- ----------------------------
DROP TABLE IF EXISTS `user_points_balance`;
CREATE TABLE `user_points_balance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `points_balance` bigint NOT NULL DEFAULT 0 COMMENT '积分余额',
  `last_update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE COMMENT '用户ID唯一索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户积分余额表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
