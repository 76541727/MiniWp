package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.miniwp.common.BizException;
import com.miniwp.entity.Media;
import com.miniwp.mapper.MediaMapper;
import com.miniwp.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class MediaService {

    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "bmp");

    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Autowired
    private MediaMapper mediaMapper;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${app.upload.url-prefix:/uploads}")
    private String urlPrefix;

    public Page<Media> page(int page, int size) {
        return mediaMapper.selectPage(new Page<>(page, size), new QueryWrapper<Media>().orderByDesc("created_at"));
    }

    public Media upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        if (original.contains("..") || original.contains("/") || original.contains("\\")) {
            throw new BizException("文件名不合法");
        }
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            ext = original.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BizException("仅支持图片格式：" + String.join("、", ALLOWED_EXT));
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException("图片不能超过 5MB");
        }

        String month = new SimpleDateFormat("yyyyMM").format(new Date());
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(month);
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = dir.resolve(storedName);
        try {
            Files.createDirectories(dir);
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BizException("文件保存失败：" + e.getMessage());
        }

        Media media = new Media();
        media.setFileName(month + "/" + storedName);
        media.setOriginalName(original);
        media.setUrl(urlPrefix + "/" + month + "/" + storedName);
        media.setMime(file.getContentType() == null ? "" : file.getContentType());
        media.setSize(file.getSize());
        media.setWidth(0);
        media.setHeight(0);
        int[] size = readImageSize(target.toFile());
        if (size != null) {
            media.setWidth(size[0]);
            media.setHeight(size[1]);
        }
        media.setUploadedBy(UserContext.get().getUid());
        mediaMapper.insert(media);
        // 回查一次，拿到数据库默认生成的创建时间
        return mediaMapper.selectById(media.getId());
    }

    public void remove(Long id) {
        Media media = mediaMapper.selectById(id);
        if (media == null) {
            throw new BizException("文件不存在");
        }
        mediaMapper.deleteById(id);
        Path path = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(media.getFileName());
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // 记录已删除，磁盘文件清理失败不阻塞
        }
    }

    private int[] readImageSize(File file) {
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                return null;
            }
            return new int[]{image.getWidth(), image.getHeight()};
        } catch (Exception e) {
            return null;
        }
    }
}
