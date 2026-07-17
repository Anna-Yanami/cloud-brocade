package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.UserProfile;
import java.util.List;

public interface UserProfileService extends IService<UserProfile> {
    /**
     * 获取用户的个人信息列表
     */
    List<UserProfile> listByUserId(Long userId);

    /**
     * 获取用户的默认个人信息
     */
    UserProfile getDefaultProfile(Long userId);

    /**
     * 添加个人信息
     */
    UserProfile addProfile(UserProfile profile);

    /**
     * 更新个人信息
     */
    boolean updateProfile(UserProfile profile);

    /**
     * 删除个人信息
     */
    boolean deleteProfile(Long id, Long userId);

    /**
     * 设为默认
     */
    boolean setDefault(Long id, Long userId);
}
