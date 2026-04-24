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
package top.sephy.security;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import top.sephy.infra.auth.AuthenticationInfo;
import top.sephy.infra.exception.SystemException;
import top.sephy.infra.security.CustomSecurityUser;
import top.sephy.infra.system.consts.UserStatusConstants;
//import top.sephy.member.api.AppUserApi;
//import top.sephy.member.consts.UserConstants;
//import top.sephy.member.dto.AppUserDTO;
//import top.sephy.member.dto.WechatUserDTO;

/**
 * 微信授权登录
 */
//@Slf4j
//// @Component
//@AllArgsConstructor
//public class WechatCodeAuthenticationProvider implements AuthenticationProvider {
//
//    private final WxMaService wxMaService;
//
//    private final AppUserApi appUserApi;
//
//    // private final CustomUserDetailsService customUserDetailsService;
//
//    @Override
//    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
//        WechatCodeAuthenticationToken authenticationToken = (WechatCodeAuthenticationToken)authentication;
//        // todo 多公众号支持改造
//        try {
//            // todo 改为和域名绑定
//            String appId = "wx87717324a93713d2";
//            WxMaUserService userService = wxMaService.getUserService();
//            String authCode = authenticationToken.authCode;
//            WxMaJscode2SessionResult sessionInfo = userService.getSessionInfo(authCode);
//            // WxOAuth2AccessToken accessToken =
//            // wxOAuth2Service.getAccessToken(appId, wechatConfig.getSecret(), authenticationToken.getAuthCode());
//            // WxOAuth2UserInfo userInfo = wxOAuth2Service.getUserInfo(accessToken, null);
//
//            WechatUserDTO wechatUserDTO = new WechatUserDTO();
//            wechatUserDTO.setWechatAppId(appId);
//            wechatUserDTO.setWechatOpenId(sessionInfo.getOpenid());
//            wechatUserDTO.setWechatUnionId(sessionInfo.getUnionid());
//            // wechatUserDTO.setWechatScope(accessToken.getScope());
//            // wechatUserDTO.setWechatAccessToken(accessToken.getAccessToken());
//            // wechatUserDTO.setWechatRefreshToken(accessToken.getRefreshToken());
//            // wechatUserDTO.setTokenExpiresTime(LocalDateTime.now().plusSeconds(accessToken.getExpiresIn()));
//            // wechatUserDTO.setNickname(userInfo.getNickname());
//            // wechatUserDTO.setSex(userInfo.getSex());
//            // wechatUserDTO.setProvince(userInfo.getProvince());
//            // wechatUserDTO.setCity(userInfo.getCity());
//            // wechatUserDTO.setCountry(userInfo.getCountry());
//            // wechatUserDTO.setHeadImgUrl(userInfo.getHeadImgUrl());
//            // wechatUserDTO.setPrivilege(StringUtils.joinWith(",", userInfo.getPrivileges()));
//
//            Long userId = appUserApi.tryToAutoBind(wechatUserDTO);
//
//            AppUserDTO appUser = appUserApi.findAppUser(userId);
//            if (appUser == null) {
//                log.info("用户不存在: {}", userId);
//                throw new UsernameNotFoundException("username not found");
//            }
//            UserDetails userDetails = toAppUser(appUser, sessionInfo.getOpenid());
//
//            // Ensure we return the original credentials the user supplied,
//            // so subsequent attempts are successful even with encoded passwords.
//            // Also ensure we return the original getDetails(), so that future
//            // authentication events after cache expiry contain the details
//            WechatCodeAuthenticationToken result = WechatCodeAuthenticationToken.authenticated(authCode,
//                UserConstants.USER_TYPE_APP, authentication.getCredentials(), userDetails.getAuthorities());
//            result.setDetails(authentication.getDetails());
//            return result;
//
//        } catch (WxErrorException e) {
//            throw new SystemException("微信授权失败");
//        }
//    }
//
//    private UserDetails toAppUser(AppUserDTO appUser, String openId) throws UsernameNotFoundException {
//        Map<String, Object> otherInfo = new HashMap<>();
//        if (appUser.getId() != null) {
//            otherInfo.put(AuthenticationInfo.KEY_USER_ID, appUser.getId());
//        }
//
//        if (appUser.getId() != null) {
//            otherInfo.put(AuthenticationInfo.KEY_NICKNAME, appUser.getNickname());
//        }
//
//        return new CustomSecurityUser(StringUtils.isBlank(appUser.getMobile()) ? openId : appUser.getMobile(),
//            appUser.getPwd(), true, true, true, !UserStatusConstants.STATUS_DISABLED.equals(appUser.getUserStatus()),
//            Collections.emptyList(), otherInfo);
//    }
//
//    @Override
//    public boolean supports(Class<?> authentication) {
//        return (WechatCodeAuthenticationToken.class.isAssignableFrom(authentication));
//    }
//}
