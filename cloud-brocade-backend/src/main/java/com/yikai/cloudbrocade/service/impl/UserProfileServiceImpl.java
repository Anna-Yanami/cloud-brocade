package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.UserProfile;
import com.yikai.cloudbrocade.mapper.UserProfileMapper;
import com.yikai.cloudbrocade.service.UserProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileServiceImpl extends ServiceImpl<UserProfileMapper, UserProfile> implements UserProfileService {

    @Override
    public List<UserProfile> listByUserId(Long userId) {
        LambdaQueryWrapper<UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserProfile::getUserId, userId)
               .orderByDesc(UserProfile::getIsDefault)
               .orderByDesc(UserProfile::getCreateTime);
        return list(wrapper);
    }

    @Override
    public UserProfile getDefaultProfile(Long userId) {
        LambdaQueryWrapper<UserProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserProfile::getUserId, userId)
               .eq(UserProfile::getIsDefault, 1);
        return getOne(wrapper);
    }

    @Override
    @Transactional
    public UserProfile addProfile(UserProfile profile) {
        // 检查数量限制（每人最多10个）
        long count = count(new LambdaQueryWrapper<UserProfile>()
                .eq(UserProfile::getUserId, profile.getUserId()));
        if (count >= 10) {
            throw new RuntimeException("最多只能创建10个个人信息");
        }

        // 如果是第一个，自动设为默认
        if (count == 0) {
            profile.setIsDefault(1);
        } else if (profile.getIsDefault() == null) {
            profile.setIsDefault(0);
        }

        // 如果设为默认，先取消其他默认
        if (profile.getIsDefault() != null && profile.getIsDefault() == 1) {
            clearDefault(profile.getUserId());
        }

        save(profile);
        return profile;
    }

    @Override
    @Transactional
    public boolean updateProfile(UserProfile profile) {
        // 验证归属
        UserProfile existing = getById(profile.getId());
        if (existing == null || !existing.getUserId().equals(profile.getUserId())) {
            return false;
        }

        // 如果设为默认，先取消其他默认
        if (profile.getIsDefault() != null && profile.getIsDefault() == 1) {
            clearDefault(profile.getUserId());
        }

        return updateById(profile);
    }

    @Override
    @Transactional
    public boolean deleteProfile(Long id, Long userId) {
        // 验证归属
        UserProfile profile = getById(id);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return false;
        }

        boolean deleted = removeById(id);

        // 如果删除的是默认，将第一个设为默认
        if (deleted && profile.getIsDefault() == 1) {
            UserProfile first = getOne(new LambdaQueryWrapper<UserProfile>()
                    .eq(UserProfile::getUserId, userId)
                    .orderByAsc(UserProfile::getCreateTime)
                    .last("LIMIT 1"));
            if (first != null) {
                first.setIsDefault(1);
                updateById(first);
            }
        }

        return deleted;
    }

    @Override
    @Transactional
    public boolean setDefault(Long id, Long userId) {
        // 验证归属
        UserProfile profile = getById(id);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return false;
        }

        // 取消所有默认
        clearDefault(userId);

        // 设置新的默认
        profile.setIsDefault(1);
        return updateById(profile);
    }

    /**
     * 清除用户所有默认标记
     */
    private void clearDefault(Long userId) {
        LambdaUpdateWrapper<UserProfile> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserProfile::getUserId, userId)
               .set(UserProfile::getIsDefault, 0);
        update(wrapper);
    }
}
