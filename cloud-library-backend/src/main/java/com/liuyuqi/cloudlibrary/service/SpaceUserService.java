package com.liuyuqi.cloudlibrary.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.liuyuqi.cloudlibrary.model.dto.space.SpaceAddRequest;
import com.liuyuqi.cloudlibrary.model.dto.space.SpaceQueryRequest;
import com.liuyuqi.cloudlibrary.model.dto.spaceuser.SpaceUserAddRequest;
import com.liuyuqi.cloudlibrary.model.dto.spaceuser.SpaceUserQueryRequest;
import com.liuyuqi.cloudlibrary.model.entity.Space;
import com.liuyuqi.cloudlibrary.model.entity.SpaceUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.liuyuqi.cloudlibrary.model.entity.User;
import com.liuyuqi.cloudlibrary.model.vo.SpaceUserVO;
import com.liuyuqi.cloudlibrary.model.vo.SpaceVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @description 针对表【space_user(空间用户关联)】的数据库操作Service
 * @createDate 2025-01-02 20:07:15
 */
public interface SpaceUserService extends IService<SpaceUser> {

    /**
     * 创建空间成员
     *
     * @param spaceUserAddRequest
     * @return
     */
    long addSpaceUser(SpaceUserAddRequest spaceUserAddRequest);

    /**
     * 校验空间成员
     *
     * @param spaceUser
     * @param add       是否为创建时检验
     */
    void validSpaceUser(SpaceUser spaceUser, boolean add);

    /**
     * 获取空间成员包装类（单条）
     *
     * @param spaceUser
     * @param request
     * @return
     */
    SpaceUserVO getSpaceUserVO(SpaceUser spaceUser, HttpServletRequest request);

    /**
     * 获取空间成员包装类（列表）
     *
     * @param spaceUserList
     * @return
     */
    List<SpaceUserVO> getSpaceUserVOList(List<SpaceUser> spaceUserList);

    /**
     * 获取查询对象
     *
     * @param spaceUserQueryRequest
     * @return
     */
    QueryWrapper<SpaceUser> getQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest);
}
