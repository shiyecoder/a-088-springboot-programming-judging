package com.oj.service;

import com.oj.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传服务（要求5：保存到 D:/OnlineJudgeSystem）
 */
@Service
public class FileService {

    @Value("${oj.upload-dir}")
    private String uploadDir;

    /**
     * 保存上传文件，返回可访问的相对路径（/uploads/xxx）
     */
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件为空");
        }
        // 按日期分目录存储
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        File dir = new File(uploadDir, dateDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String original = file.getOriginalFilename();
        String suffix = original != null && original.contains(".")
                ? original.substring(original.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        File dest = new File(dir, fileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败：" + e.getMessage());
        }
        // 返回访问路径
        return "/uploads/" + dateDir + "/" + fileName;
    }
}
