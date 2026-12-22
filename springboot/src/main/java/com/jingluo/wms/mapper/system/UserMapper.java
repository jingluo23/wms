package com.jingluo.wms.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:36
 * @Desc: 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    /**
     * 通过用户ID查询用户信息（关联查询角色）
     *
     * @param userId 用户ID
     * @return 用户对象信息
     */
    User selectUserByUserId(Long userId);

    /**
     * 查询用户列表（关联查询角色）
     *
     * @param user 查询参数
     * @return 用户列表数据
     */
    List<User> selectUserList(@Param(BaseConstant.MAPPER_PARAM_USER) User user);

    /**
     * 分页查询用户列表（MyBatis Plus 分页）
     *
     * @param page 分页对象
     * @param user 查询参数
     * @return 分页结果
     */
    Page<User> selectUserListByPage(@Param(BaseConstant.MAPPER_PARAM_PAGE) Page<User> page,
                                    @Param(BaseConstant.MAPPER_PARAM_USER) User user);
}
