package com.jingluo.wms.controller.system;

import com.jingluo.wms.config.FastConfig;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 14:04
 * @Desc: 文件相关
 */
@RestController
@RequestMapping(BaseConstant.FILE_CONTROLLER_PATH)
public class FileController extends BaseController {

    /**
     * 文件上传接口
     * 这是一个HTTP POST接口，用于接收用户上传的文件
     *
     * 接口地址：POST /file/upload
     * 请求参数：file - 要上传的文件（通过表单的file字段上传）
     * 返回结果：包含文件访问URL和其他信息的JSON对象
     *
     * @param file Spring自动绑定的上传文件对象，来自表单的"file"字段
     *             MultipartFile封装了文件的所有信息：文件名、大小、内容等
     * @return AjaxResult 统一的API响应格式，包含成功/失败的信息
     */
    @PostMapping(BaseConstant.FILE_UPLOAD_PATH)
    public AjaxResult uploadFile(@RequestParam(BaseConstant.UPLOAD_FILE_PARAM) MultipartFile file) {
        // 使用try-catch捕获可能出现的IO异常，防止程序崩溃
        try {
            // ==================== 第一步：准备上传目录 ====================

            // 从配置文件获取上传的基础路径
            String uploadDir = FastConfig.getProfile() + BaseConstant.UPLOAD_DIR;

            // 目录不存在时自动创建（包括所有不存在的父目录）
            Files.createDirectories(Paths.get(uploadDir));

            // ==================== 第二步：生成唯一的文件名 ====================

            // 获取用户上传文件的原始文件名，比如：avatar.jpg
            String originalFilename = StringUtils.defaultIfBlank(file.getOriginalFilename(), BaseConstant.DEFAULT_FILE_NAME);

            // 生成一个唯一的文件名，防止文件名冲突
            // UUID.randomUUID() 生成类似 "550e8400-e29b-41d4-a716-446655440000" 的字符串
            // 去掉UUID中的横线，得到32位纯字符串
            // 组合：UUID + "_" + 原始文件名，例如：550e8400e29b41d4a716446655440000_avatar.jpg
            String uniqueFilename = UUID.randomUUID().toString().replace(BaseConstant.UUID_HYPHEN, StringUtils.EMPTY) +
                    BaseConstant.UPLOAD_NAME_SEPARATOR + originalFilename;

            // ==================== 第三步：保存文件到服务器 ====================

            // 构建完整的文件保存路径
            Path filePath = Paths.get(uploadDir, uniqueFilename);

            // 将上传的文件内容写入到指定路径
            Files.write(filePath, file.getBytes());

            // ==================== 第四步：构建返回结果 ====================

            // 创建返回给前端的结果Map
            Map<String, Object> result = new HashMap<>();

            // 计算文件的访问URL
            String fileUrl = BaseConstant.PROFILE_UPLOAD_URL_PREFIX + uniqueFilename;

            // 返回给前端的信息
            result.put(BaseConstant.RESULT_URL_KEY, fileUrl);            // 文件的完整访问URL
            result.put(BaseConstant.RESULT_FILE_NAME_KEY, fileUrl);       // 文件名（和url相同，前端可能需要这个字段）
            result.put(BaseConstant.RESULT_NEW_FILE_NAME_KEY, uniqueFilename); // 服务器保存的新文件名
            result.put(BaseConstant.RESULT_ORIGINAL_FILENAME_KEY, originalFilename); // 用户上传的原始文件名

            // 返回成功响应，AjaxResult.success() 通常包含：code=200, msg="操作成功", data=result
            return AjaxResult.success(result);

        } catch (IOException e) {
            // 捕获IO异常（文件读写异常）
            // 例如：磁盘空间不足、没有写入权限、文件过大等

            // 返回错误响应，AjaxResult.error() 通常包含：code=500, msg=错误信息
            return AjaxResult.error(BaseConstant.FILE_UPLOAD_FAIL_MSG + e.getMessage());
        }
    }
}
