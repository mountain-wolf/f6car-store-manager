-- 会员卡表
-- card_type: 1=计次卡  2=年卡  3=储值卡
-- status:    0=正常    1=已用完/已过期（逻辑状态，查询时动态计算）
CREATE TABLE IF NOT EXISTS `member_card` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `card_name`     VARCHAR(64)  NOT NULL                COMMENT '卡名称，如 SUV10次洗车',
  `card_type`     TINYINT      NOT NULL DEFAULT 1       COMMENT '卡类型 1计次卡 2年卡 3储值卡',
  `owner_name`    VARCHAR(32)  NOT NULL DEFAULT ''      COMMENT '车主姓名',
  `phone`         VARCHAR(20)  NOT NULL DEFAULT ''      COMMENT '手机号',
  `plate_number`  VARCHAR(20)  NOT NULL DEFAULT ''      COMMENT '车牌号',
  -- 计次卡专用
  `total_times`   INT          NULL                     COMMENT '计次卡总次数',
  `used_times`    INT          NOT NULL DEFAULT 0       COMMENT '计次卡已用次数',
  -- 年卡专用
  `expire_date`   DATE         NULL                     COMMENT '年卡有效期截止日',
  -- 储值卡专用
  `balance`       DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '储值卡余额',
  -- 公共字段
  `remark`        VARCHAR(255) NOT NULL DEFAULT ''      COMMENT '备注',
  `isdeleted`     TINYINT      NOT NULL DEFAULT 0       COMMENT '逻辑删除 0正常 1已删除',
  `create_time`   DATETIME     NOT NULL                 COMMENT '开卡时间',
  `update_time`   DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone`        (`phone`),
  KEY `idx_plate_number` (`plate_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡表';
