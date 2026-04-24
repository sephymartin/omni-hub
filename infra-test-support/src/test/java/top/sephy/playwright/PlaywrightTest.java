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
package top.sephy.playwright;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Proxy;

/**
 * @author sephy
 * @date 2022-02-06 15:38
 */
public class PlaywrightTest {

    public static void test() {
        String userAgent =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/97.0.4692.99 Safari/537.36 Edg/97.0.1072.69";

        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions();
            launchOptions.setProxy(new Proxy("per-context"));
            launchOptions.setHeadless(false);
            Browser browser = playwright.chromium().launch(launchOptions);
            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
            contextOptions.setUserAgent(userAgent);
            contextOptions.setViewportSize(1920, 1080);
            contextOptions.setHasTouch(false);

            contextOptions.setProxy(new Proxy("socks5://192。168.50.3:7890"));
            BrowserContext context = browser.newContext(contextOptions);

            Page page = context.newPage();
            page.onConsoleMessage(msg -> System.out.println(msg.text()));
            page.navigate("https://www.v2ex.com/");
            page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("example.png")));
        }
    }

    public static void test2() throws Exception {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions();
            launchOptions.setHeadless(false);
            Browser browser = playwright.chromium().launch(launchOptions);
            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
            contextOptions.setViewportSize(1920, 1080);
            contextOptions.setHasTouch(false);
            BrowserContext context = browser.newContext(contextOptions);

            Page page = context.newPage();
            page.addInitScript(
                Paths.get("/Users/sephy/workspace/sephy-app/sephy-admin/src/main/resources/js/stealth.min.js"));
            page.onConsoleMessage(msg -> System.out.println(msg.text()));
            page.navigate("https://client.arbexpress.cn/#/login");
            page.fill("css=[placeholder='输入您的账号']", "zhanglili@xinyunlian.com");

            TimeUnit.MILLISECONDS.sleep(200L);

            page.fill("css=[placeholder='输入您的登录密码']", "123987");

            TimeUnit.MILLISECONDS.sleep(200L);
            page.click("#btn_login");

            TimeUnit.MILLISECONDS.sleep(3000L);

            page.navigate("https://client.arbexpress.cn/#/paperWorkMg");

            TimeUnit.MILLISECONDS.sleep(3000L);

            // 分页调整
            page.querySelector("span.el-pagination__sizes").click();
            TimeUnit.MILLISECONDS.sleep(1000L);

            // 分页调整
            page.querySelector("span.el-pagination__sizes").click();
            TimeUnit.MILLISECONDS.sleep(1000L);
            // page.querySelector("span:text('40条/页')").click();
            // TimeUnit.MILLISECONDS.sleep(2000L);

            Page.WaitForDownloadOptions downloadOp = new Page.WaitForDownloadOptions();
            downloadOp.setTimeout(30 * 1000L);

            int i = 1;
            do {
                if (i > 1) {
                    ElementHandle elementHandle = page.querySelector(
                        "#app > div > div.content > section > div > div > div > div.page-content.fl > div > div.panel > div.border_wrapper > div > div.table_panel > div > div.ctable_foot > div > span.el-pagination__jump > div > input");
                    elementHandle.focus();
                    elementHandle.fill(String.valueOf(i));
                    elementHandle.press("Enter");

                    TimeUnit.MILLISECONDS.sleep(2000L);

                }

                // 勾选所有
                page.querySelector(
                    "#app > div > div.content > section > div > div > div > div.page-content.fl > div > div.panel > div.border_wrapper > div > div.table_panel > div > div.el-table.el-table--fit.el-table--striped.el-table--border.el-table--enable-row-hover.el-table--enable-row-transition > div.el-table__header-wrapper > table > thead > tr > th.el-table_1_column_1.el-table-column--selection.is-leaf.noclick > div > label > span > span")
                    .click();
                TimeUnit.MILLISECONDS.sleep(1000L);

                // Wait for the download to start

                Download download = page.waitForDownload(downloadOp, () -> {
                    // Perform the action that initiates download
                    page.locator("span:text('批量下载')").click();
                });

                // Wait for the download process to complete
                Path path = download.path();
                System.out.println(download.path());
                // Save downloaded file somewhere
                download.saveAs(Paths.get("~/Downloads/cases", path.toString()));

                i++;
            } while (i < 127);

        }
    }

    public static void main(String[] args) throws Exception {
        test2();
    }
}
