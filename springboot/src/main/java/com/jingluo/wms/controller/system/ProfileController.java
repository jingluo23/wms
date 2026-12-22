package com.jingluo.wms.controller.system;

import com.jingluo.wms.config.FastConfig;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.LoginUser;
import com.jingluo.wms.domain.SubmitPwdBody;
import com.jingluo.wms.domain.User;
import com.jingluo.wms.service.IUserService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 14:01
 * @Desc: 个人信息
 */
@RestController
@RequestMapping(BaseConstant.USER_PROFILE_PATH)
public class ProfileController extends BaseController {

    @Resource
    private IUserService userService;

    /**
     * 头像上传
     */
    @PostMapping(BaseConstant.USER_AVATAR_PATH)
    public AjaxResult avatar(@RequestParam(BaseConstant.UPLOAD_FILE_PARAM) MultipartFile file) throws IOException {
        //第一步: 检查用户是否上传了文件
        //这就像快递员先检查包裹里有没有东西
        //如果用户点击了上传但是没有选择文件, file就是空的
        if (!file.isEmpty()) {
            //第二步: 获取当前登录用户的信息
            //这就像快递员要问"这个包裹是谁寄的"
            LoginUser loginUser = SecurityUtils.getLoginUser();

            //第三步: 准备存放头像的文件夹
            //FastConfig.getProfile(): 从配置文件中获取基础的存储路径 比如./file
            //再加上/avatar: 在基础路径下创建avatar文件夹用来专门存放头像
            //完整路径: ./file/avatar
            String uploadDir = FastConfig.getProfile() + BaseConstant.AVATAR_DIR;

            //目录不存在时自动创建
            Files.createDirectories(Paths.get(uploadDir));

            //第四步: 为上传的文件生成一个唯一的文件名
            String extension = getExtension(file);

            //UUID.randomUUID() 生成一个uuid
            //去掉所有横线
            String uuid = UUID.randomUUID().toString().replace(BaseConstant.UUID_HYPHEN, StringUtils.EMPTY);

            //最终文件名 = uuid + 拓展名
            //例如: 545as45ads45asd4a5sd4ads5.jpg
            String uniqueFilename = uuid + extension;

            //第五步: 将文件保存到服务器的硬盘上
            Path filePath = Paths.get(uploadDir, uniqueFilename);
            Files.write(filePath, file.getBytes());

            //第六步: 构建头像的访问路径(给前端用的地址)
            String avatar = BaseConstant.PROFILE_AVATAR_URL_PREFIX + uniqueFilename;

            //第七步: 更新数据库中的用户头像信息
            if (userService.updateUserAvatar(loginUser.getUserId(), avatar) > 0) {
                //第八步: 准备返回给前端的成功响应
                AjaxResult ajax = AjaxResult.success();

                //在响应数据中添加头像地址, 前端可以通过data.imgUrl获取到这个地址
                ajax.put(BaseConstant.RESULT_IMG_URL_KEY, avatar);

                //第九步: 更新缓存中的用户头像信息
                loginUser.getUser().setAvatar(avatar);

                //第十步: 返回成功响应给前端
                return ajax;
            }
        }

        //第十一步: 如果上传失败, 返回错误信息
        //有两种情况会走到这里:
        //1.用户没有选择文件(没有上传文件)
        //2.文件保存成功, 但是数据库更新失败
        return error(BaseConstant.AVATAR_UPLOAD_FAIL_MSG);
    }

    /**
     * 获取上传文件的扩展名(含点号), 无扩展名返回空字符串
     *
     * @param file 上传的文件
     * @return 文件扩展名
     */
    private static String getExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isNotBlank(originalFilename) && originalFilename.contains(BaseConstant.FILE_EXTENSION_SEPARATOR)) {
            return originalFilename.substring(originalFilename.lastIndexOf(BaseConstant.FILE_EXTENSION_SEPARATOR));
        }

        return StringUtils.EMPTY;
    }

    /**
     * 修改个人信息
     */
    @PutMapping
    public AjaxResult updateProfile(@RequestBody User user) {
        //获取当前用户数据
        LoginUser loginUser = SecurityUtils.getLoginUser();

        //提取用户信息
        User currentUser = loginUser.getUser();

        //设置要更新的用户信息
        currentUser.setUserName(user.getUserName());
        currentUser.setSex(user.getSex());
        // 如果传了头像 URL，一并保存
        if (StringUtils.isNotBlank(user.getAvatar())) {
            currentUser.setAvatar(user.getAvatar());
        }

        //调用服务层更新用户信息
        return toAjax(userService.updateUser(currentUser));
    }

    /**
     * 重置密码
     */
    @PutMapping(BaseConstant.USER_UPDATE_PWD_PATH)
    public AjaxResult updatePwd(@RequestBody SubmitPwdBody submitPwdBody) {
        //用户输入的老密码
        String oldPassword = submitPwdBody.getOldPassword();
        //用户输入的新密码
        String newPassword = submitPwdBody.getNewPassword();

        //当前用户信息
        LoginUser loginUser = SecurityUtils.getLoginUser();
        User user = loginUser.getUser();

        //用户密码修改前的密码
        String password = user.getPassword();
        if (newPassword.equals(password)) {
            return error(BaseConstant.PASSWORD_SAME_MSG);
        }

        if (!oldPassword.equals(password)) {
            return error(BaseConstant.OLD_PASSWORD_ERROR_MSG);
        }

        //修改该用户的密码
        if (userService.resetUserPwd(user.getUserId(), newPassword) > 0) {
            //更新缓存用户密码
            loginUser.getUser().setPassword(newPassword);
            return success();
        }

        return error(BaseConstant.PASSWORD_RESET_FAIL_MSG);
    }
}
