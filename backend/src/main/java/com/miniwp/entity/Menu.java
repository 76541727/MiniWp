package com.miniwp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wp_menu")
public class Menu {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String url;

    private String target;

    private Integer sort;

    private Integer status;

    private Date createdAt;
}
