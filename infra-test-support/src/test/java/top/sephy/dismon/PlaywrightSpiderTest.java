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
package top.sephy.dismon;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * @author sephy
 * @date 2021-07-24 12:39
 */
public class PlaywrightSpiderTest {

    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            final BrowserType chromium = playwright.chromium();
            final Path executorPath = Paths.get("/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge");
            Path userDataDir = Paths.get("/Users/sephy/Documents/playwright");
            Path storageStatePath = Paths.get("/Users/sephy/Documents/playwright.json");
            BrowserContext browserContext = chromium.launchPersistentContext(userDataDir,
                new BrowserType.LaunchPersistentContextOptions().setHeadless(false).setSlowMo(100D)
                    .setExecutablePath(executorPath).setUserAgent(
                        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/92.0.4515.107 Safari/537.36 Edg/92.0.902.62"));
            browserContext.storageState(new BrowserContext.StorageStateOptions().setPath(storageStatePath));

            // final Browser browser = chromium.launch(new BrowserType.LaunchOptions()
            // .setExecutablePath(Paths.get("/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"))
            // .setHeadless(false).setSlowMo(100));

            final Page page = browserContext.newPage();
            // final Page page = browser.newPage();
            // page.navigate("https://www.amazon.com/-/zh/dp/B09622N253");
            page.navigate("https://item.jd.com/100021411796.html");
            final ElementHandle elementHandle = page.querySelector("#InitCartUrl");
            final ElementHandle btnNotify = page.querySelector("#btn-notify");
            if (btnNotify != null) {
                System.out.println(btnNotify.isHidden());
            }

            TimeUnit.MINUTES.sleep(30);
            page.close();
            browserContext.close();
        } catch (Exception e) {

        }
    }
}
