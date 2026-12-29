package com.miniwp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wp_media")
public class Media {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;

    private String originalName;

    private String url;

    private String mime;

    private Long size;

    private Integer width;

    private Integer height;

    private Long uploadedBy;

    private Date createdAt;
}
