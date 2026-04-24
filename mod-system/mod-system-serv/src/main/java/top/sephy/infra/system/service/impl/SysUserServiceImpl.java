/*
 * Copyright 2022-2026 sephy.top
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package top.sephy.infra.system.service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import jakarta.annotation.Resource;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.exception.ServiceException;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.modelmapper.ModelMapperConversionService;
import top.sephy.infra.paging.PagingResult;
import top.sephy.infra.system.consts.UserStatusConstants;
import top.sephy.infra.system.dao.SysDeptDao;
import top.sephy.infra.system.dao.SysUserDao;
import top.sephy.infra.system.dao.SysUserDeptDao;
import top.sephy.infra.system.dao.SysUserPositionDao;
import top.sephy.infra.system.dao.SysUserRoleDao;
import top.sephy.infra.system.dto.AdminProfileDTO;
import top.sephy.infra.system.dto.SysUserDTO;
import top.sephy.infra.system.dto.cmd.CreateSysUserCmd;
import top.sephy.infra.system.dto.cmd.EditSysUserCmd;
import top.sephy.infra.system.dto.query.SysUserQuery;
import top.sephy.infra.system.entity.SysDeptDO;
import top.sephy.infra.system.entity.SysUserDO;
import top.sephy.infra.system.entity.SysUserDeptDO;
import top.sephy.infra.system.entity.SysUserPositionDO;
import top.sephy.infra.system.entity.SysUserRoleDO;
import top.sephy.infra.system.service.SysUserService;

/**
 * @author sephy
 * @date 2022-02-19 13:00
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserDao sysUserDao;

    private final SysDeptDao sysDeptDao;

    private final SysUserDeptDao sysUserDeptDao;

    private final SysUserPositionDao sysUserPositionDao;

    private final SysUserRoleDao sysUserRoleDao;

    private final PasswordEncoder passwordEncoder;

    private final ModelMapperConversionService modelMapperConversionService;

    @Lazy
    @Resource
    private SysUserService self;

    @Override
    public SysUserDO findByUsername(String username) {
        return sysUserDao.findByUsername(username);
    }

    @Override
    public AdminProfileDTO getAdminProfile(Long userId) {
        SysUserDO userDO = sysUserDao.selectById(userId);
        return modelMapperConversionService.convert(userDO, AdminProfileDTO.class);
    }

    @Override
    public SysUserDTO findSysUser(@NonNull Long userId) {
        SysUserDO userDO = sysUserDao.selectById(userId);
        if (userDO != null) {
            SysUserDTO userDTO = modelMapperConversionService.convert(userDO, SysUserDTO.class);
            List<Long> deptIds = sysUserDeptDao.selectDeptIdByUserId(userId);
            if (deptIds != null && deptIds.size() > 0) {
                userDTO.setDeptId(deptIds.get(0));
            }
            List<Long> positionIds = sysUserPositionDao.selectPositionIdByUserId(userId);
            userDTO.setPositionIds(positionIds);
            List<Long> roleIds = sysUserRoleDao.selectRoleIdsByUserId(userId);
            userDTO.setRoleIds(roleIds);
            return userDTO;
        }
        return null;
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUserDO sysUser = sysUserDao.selectById(userId);
        if (sysUser == null) {
            log.info("用户不存在: {}", userId);
            throw new SystemException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, sysUser.getPwd())) {
            log.info("旧密码错误: {}", userId);
            throw new SystemException("旧密码错误");
        }
        self.doChangePassword(userId, newPassword);
        log.info("用户修改密码完成");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void doChangePassword(Long userId, String newPassword) {
        SysUserDO update = new SysUserDO();
        update.setId(userId);
        update.setPwd(passwordEncoder.encode(newPassword));
        sysUserDao.updateById(update);
    }

    @Override
    public PagingResult<SysUserDTO> querySysUser(SysUserQuery query) {
        if (query.getDeptId() != null) {
            List<Long> deptIds =
                sysDeptDao.selectRecursiveByParentId(query.getDeptId()).stream().map(SysDeptDO::getId).toList();
            if (deptIds.isEmpty()) {
                return PagingResult.empty(query.getPageNum(), query.getPageSize());
            }
            query.setDeptIds(deptIds);
        }
        Page<SysUserDTO> mpPage = query.toMpPage();
        Page<SysUserDTO> result = sysUserDao.querySysUserDTO(mpPage, query);
        // 批量查询部门ID列表
        List<Long> userIds = result.getRecords().stream().map(SysUserDTO::getId).toList();
        Map<Long, List<Long>> userDeptMap = sysUserDeptDao.selectBatchByUserIds(userIds).stream().collect(Collectors
            .groupingBy(SysUserDeptDO::getUserId, Collectors.mapping(SysUserDeptDO::getDeptId, Collectors.toList())));
        result.getRecords().forEach(userDTO -> {
            List<Long> deptIds = userDeptMap.get(userDTO.getId());
            if (CollectionUtils.isNotEmpty(deptIds)) {
                userDTO.setDeptId(deptIds.get(0));
            }
        });
        return PagingResult.from(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addSysUser(CreateSysUserCmd cmd) {
        if (sysUserDao.isUsernameExists(cmd.getUsername())) {
            throw new ServiceException("用户名已存在");
        }
        SysUserDO userDO = new SysUserDO();
        userDO.setUsername(cmd.getUsername());
        if (!StringUtils.hasText(cmd.getPwd())) {
            String pwd = RandomStringUtils.randomAscii(16);
            log.info("生成随机密码: {}", pwd);
            cmd.setPwd(pwd);
        }
        userDO.setPwd(passwordEncoder.encode(cmd.getPwd()));
        userDO.setNickname(cmd.getNickname());
        userDO.setMobile(cmd.getMobile());
        userDO.setEmail(cmd.getEmail());
        userDO.setUserStatus(cmd.getUserStatus() == null ? UserStatusConstants.STATUS_ENABLED : cmd.getUserStatus());
        sysUserDao.insert(userDO);
        if (cmd.getDeptId() != null) {
            SysUserDeptDO userDeptDO = new SysUserDeptDO(userDO.getId(), cmd.getDeptId());
            // todo 判断部分是否存在
            sysUserDeptDao.insert(userDeptDO);
        }
        if (cmd.getPositionIds() != null && !cmd.getPositionIds().isEmpty()) {
            for (Long positionId : cmd.getPositionIds()) {
                // todo 判断职位是否存在
                sysUserPositionDao.insert(new SysUserPositionDO(userDO.getId(), positionId));
            }
        }
        if (cmd.getRoleIds() != null && !cmd.getRoleIds().isEmpty()) {
            for (Long roleId : cmd.getRoleIds()) {
                // todo 判断角色是否存在
                sysUserRoleDao.insert(new SysUserRoleDO(userDO.getId(), roleId));
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSysUser(EditSysUserCmd cmd) {
        SysUserDO userDO = new SysUserDO();
        userDO.setId(cmd.getId());
        userDO.setNickname(cmd.getNickname());
        userDO.setMobile(cmd.getMobile());
        userDO.setEmail(cmd.getEmail());
        sysUserDao.updateById(userDO);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteSysUsers(Collection<Long> userIds) {
        sysUserDao.deleteBatchIds(userIds);
        // todo 发布用户删除事件, 通知其他服务, 例如查找已登录的会话并踢出
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateUserStatus(Long userId, String userStatus) {
        SysUserDO userDO = new SysUserDO();
        userDO.setId(userId);
        userDO.setUserStatus(userStatus);
        sysUserDao.updateById(userDO);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateUserPwd(Long userId, String newPassword) {
        SysUserDO userDO = new SysUserDO();
        userDO.setId(userId);
        userDO.setPwd(passwordEncoder.encode(newPassword));
        sysUserDao.updateById(userDO);
    }
}
