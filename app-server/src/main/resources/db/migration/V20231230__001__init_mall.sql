create table `mall_brand`
(
    `id`            bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `brand_name_en` varchar(20)      NOT NULL COMMENT '品牌名称(英文)',
    `brand_name_cn` varchar(20)      NOT NULL COMMENT '属性名称(中文)',
    `brand_logo`    varchar(255)     NOT NULL COMMENT '属性logo',
    `brand_desc`    varchar(255)     NOT NULL COMMENT '属性介绍',
    `visible`       tinyint          NOT NULL DEFAULT '1' COMMENT '是否显示',
    `sort`          int                       DEFAULT '0' COMMENT '排序',
    `created_by`    bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`    bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`       int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-品牌';

create table `mall_goods_category`
(
    `id`           bigint unsigned   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `pid`          bigint unsigned   NOT NULL COMMENT '上级类目主键',
    `cage_level`   smallint unsigned NOT NULL COMMENT '类目级别',
    `cate_code`    varchar(10)       NOT NULL COMMENT '类目编码',
    `cate_name`    varchar(32)       NOT NULL COMMENT '类目名称',
    `seo_title`    varchar(32)                DEFAULT NULL COMMENT 'SEO标题',
    `seo_keyword`  varchar(255)               DEFAULT NULL COMMENT 'SEO关键字',
    `seo_desc`     varchar(255)               DEFAULT NULL COMMENT 'SEO描述',
    `tree_path`    varchar(255)               DEFAULT NULL COMMENT '树形遍历路径',
    `sort`         int               NOT NULL DEFAULT '0' COMMENT '排序',
    `created_by`   bigint                     DEFAULT '0' COMMENT '创建人',
    `created_time` datetime          NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                     DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime          NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned  NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int               NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_parent_id` (`pid`) COMMENT '父级索引'
) COMMENT ='商城-类目';

create table `mall_attr_group`
(
    `id`              bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `attr_group_name` varchar(20)      NOT NULL COMMENT '分组名称',
    `attr_group_desc` varchar(255)     NOT NULL COMMENT '描述',
    `sort`            int              NOT NULL DEFAULT '0' COMMENT '排序',
    `attr_group_icon` varchar(255)     NOT NULL DEFAULT '' COMMENT '图标',
    `created_by`      bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time`    datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`      bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time`    datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`         int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-属性分组';

create table `mall_attribute`
(
    `id`            bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `attr_name`     varchar(20)      NOT NULL COMMENT '属性名称',
    `attr_type`     varchar(20)      NOT NULL COMMENT '属性类型: basic-基本属性, sell-销售属性',
    `value_type`    varchar(20)      NOT NULL COMMENT '值类型: single-单选, multiple-多选, text-文本框',
    `enable`        tinyint          NOT NULL DEFAULT '1' COMMENT '是否启用',
    `attr_icon`     varchar(255)     NOT NULL DEFAULT '' COMMENT '属性图标',
    `searchable`    tinyint          NOT NULL DEFAULT 0 COMMENT '是否搜索',
    `value_options` varchar(255)              DEFAULT '' COMMENT '可选值列表, 单选或者多选时需要设值',
    `created_by`    bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`    bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`       int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-属性';

create table `mall_attr_grp_rela`
(
    `id`            bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `attr_id`       bigint           NOT NULL COMMENT '属性id',
    `attr_group_id` bigint           NOT NULL COMMENT '分组id',
    `sort`          int                       DEFAULT '0' COMMENT '排序',
    `created_by`    bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`    bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time`  datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`       int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-属性分组关系';

create table `mall_spu_info`
(
    `id`           bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `cate_code`    varchar(10)      NOT NULL COMMENT '类目编码',
    `brand_id`     bigint           NOT NULL COMMENT '品牌',
    `spu_name`     varchar(32)      NOT NULL COMMENT 'SPU名称',
    `spu_desc`     varchar(255)              DEFAULT '' COMMENT 'SPU描述',
    `list_status`  tinyint          NOT NULL DEFAULT '0' COMMENT '上下架状态: 0-下架, 1-上架',
    `created_by`   bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SPU信息';

create table `mall_spu_attr_value`
(
    `id`           bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `spu_id`       bigint           NOT NULL COMMENT 'SPU id',
    `attr_id`      bigint           NOT NULL COMMENT '属性 id',
    `attr_name`    varchar(32)      NOT NULL COMMENT '属性名称(冗余)',
    `attr_value`   varchar(32)      NOT NULL COMMENT '属性值',
    `created_by`   bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SPU属性';

create table `mall_spu_image`
(
    `id`           bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `spu_id`       bigint           NOT NULL COMMENT 'SPU id',
    `sort`         int              NOT NULL DEFAULT '0' COMMENT '排序',
    `img_url`      varchar(255)     NOT NULL COMMENT '图片路径',
    `default_img`  tinyint                   DEFAULT '0' COMMENT '是否主图',
    `created_by`   bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SPU图片';

create table `mall_sku_info`
(
    `id`                  bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `spu_id`              bigint           NOT NULL COMMENT 'SPU id',
    `sku_name`            varchar(32)      NOT NULL COMMENT 'SKU名称',
    `sku_title`           varchar(32)               DEFAULT '' COMMENT 'SKU 标题',
    `sku_sub_title`       varchar(32)               DEFAULT '' COMMENT 'SKU 副标题',
    `show_original_price` tinyint          NOT NULL DEFAULT 0 COMMENT '是否显示原始价格',
    `original_price`      decimal(10, 2)   NOT NULL COMMENT '原始价格',
    `price`               decimal(10, 2)   NOT NULL COMMENT '销售价格',
    `created_by`          bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time`        datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`          bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time`        datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`             int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SKU信息';

create table `mall_sku_sale_attr_value`
(
    `id`           bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `sku_id`       bigint           NOT NULL COMMENT 'SKU id',
    `attr_id`      bigint           NOT NULL COMMENT '属性 id',
    `attr_name`    varchar(32)      NOT NULL COMMENT '属性名称(冗余)',
    `attr_value`   varchar(32)      NOT NULL COMMENT '属性值',
    `created_by`   bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SKU销售属性';

create table `mall_sku_image`
(
    `id`           bigint           NOT NULL AUTO_INCREMENT COMMENT '主键',
    `sku_id`       bigint           NOT NULL COMMENT 'SKU id',
    `sort`         int              NOT NULL DEFAULT '0' COMMENT '排序',
    `img_url`      varchar(255)     NOT NULL COMMENT '图片路径',
    `default_img`  tinyint                   DEFAULT '0' COMMENT '是否主图',
    `created_by`   bigint                    DEFAULT '0' COMMENT '创建人',
    `created_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by`   bigint                    DEFAULT '0' COMMENT '修改人',
    `updated_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      tinyint unsigned NOT NULL DEFAULT '0' COMMENT '逻辑删除',
    `version`      int              NOT NULL DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE
) COMMENT ='商城-SKU图片';
