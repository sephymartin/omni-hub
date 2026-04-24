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
package top.sephy.infra.system.controller;

import static top.sephy.infra.consts.URLConstants.API_PREFIX;

import java.awt.Font;
import java.util.UUID;

import org.redisson.api.RedissonClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pig4cloud.captcha.GifCaptcha;
import com.pig4cloud.captcha.base.Captcha;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import top.sephy.infra.system.vo.CaptchaVO;

@RestController
@RequestMapping(API_PREFIX)
public class CaptchaController {

    @Resource
    private RedissonClient redissonClient;

    @PermitAll
    @GetMapping("/captcha/img")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 三个参数分别为宽、高、位数
        GifCaptcha specCaptcha = gifCaptcha();

        // 设置请求头为输出图片类型
        response.setContentType(specCaptcha.getContentType());
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 验证码存入session
        request.getSession().setAttribute("captcha", specCaptcha.text().toLowerCase());

        // 输出图片流
        specCaptcha.out(response.getOutputStream());
    }

    @PermitAll
    @GetMapping("/captcha/base64")
    public CaptchaVO getCaptcha() {
        GifCaptcha gifCaptcha = gifCaptcha();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        redissonClient.getBucket("newbeemall:captcha:" + uuid).set(gifCaptcha.text().toLowerCase());
        return new CaptchaVO("captcha", gifCaptcha.toBase64());
    }

    GifCaptcha gifCaptcha() {
        // 三个参数分别为宽、高、位数
        GifCaptcha specCaptcha = new GifCaptcha(140, 45, 4);
        // 设置字体
        specCaptcha.setFont(new Font("Verdana", Font.PLAIN, 32)); // 有默认字体，可以不用设置
        // 设置类型，纯数字、纯字母、字母数字混合
        specCaptcha.setCharType(Captcha.TYPE_ONLY_NUMBER);

        return specCaptcha;
    }

}
