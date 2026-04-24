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

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * @author sephy
 * @date 2021-07-24 12:39
 */
public class PlaywrightActiveMQTest {

    private static final String[] ARRAY = new String[] {"UC0000282700", "UC0000230733", "UC0000314812", "UC0000165301",
        "UC0000280407", "UC0000326783", "UC0000326135", "UC0000322851", "UC0000314966", "UC0000232439", "UC0000326903",
        "UC0000326970", "UC0000327463", "UC0000104817", "UC0000328115", "UC0000326572", "UC0000096478", "UC0000326898",
        "UC0000327602", "UC0000233309", "UC0000319167", "UC0000250853", "UC0000095109", "UC0000173533", "UC0000247165",
        "UC0000315167", "UC0000327472", "UC0000231844", "UC0000309519", "UC0000147981", "UC0000329329", "UC0000215396",
        "UC0000322712", "UC0000195007", "UC0000327026", "UC0000233685", "UC0000330102", "UC0000229187", "UC0000232151",
        "UC0000229720", "UC0000094358", "UC0000330697", "UC0000225986", "UC0000226597", "UC0000331059", "UC0000327804",
        "UC0000331337", "UC0000235696", "UC0000235816", "UC0000317187", "UC0000315133", "UC0000309460", "UC0000080866",
        "UC0000331758", "UC0000166405", "UC0000164781", "UC0000233454", "UC0000331736", "UC0000231813", "UC0000333044",
        "UC0000332252", "UC0000333260", "UC0000319795", "UC0000212219", "UC0000333980", "UC0000323919", "UC0000166334",
        "UC0000334773", "UC0000335056", "UC0000183524", "UC0000335494", "UC0000328065", "UC0000218784", "UC0000105304",
        "UC0000335968", "UC0000335118", "UC0000231861", "UC0000336297", "UC0000234979", "UC0000098955", "UC0000304686",
        "UC0000336709", "UC0000228754", "UC0000239944", "UC0000337214", "UC0000226069", "UC0000336995", "UC0000266214",
        "UC0000224421", "UC0000337342", "UC0000337383", "UC0000336912"};

    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            final BrowserType chromium = playwright.chromium();
            final Path executorPath = Paths.get("/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge");
            Path userDataDir = Paths.get("/Users/sephy/Documents/playwright");
            Path storageStatePath = Paths.get("/Users/sephy/Documents/playwright.json");
            BrowserType.LaunchPersistentContextOptions options = new BrowserType.LaunchPersistentContextOptions();
            options.setHeadless(false).setSlowMo(100D).setExecutablePath(executorPath).setHttpCredentials("admin",
                "ylfin@prod");
            BrowserContext browserContext = chromium.launchPersistentContext(userDataDir, options);
            browserContext.storageState(new BrowserContext.StorageStateOptions().setPath(storageStatePath));

            final Page page = browserContext.newPage();
            for (String id : ARRAY) {
                page.navigate(
                    "http://mq-ali.ylfin.com/admin/send.jsp?JMSDestination=USER_SMOKE_ACCOUNT_INCR&JMSDestinationType=queue");
                final String msg = String.format(
                    "{\"fundCode\":\"CCB\",\"loanState\":0,\"fundName\":\"中国建设银行\n" + "\",\"userId\":\"%s\"}", id);
                System.out.println(msg);
                page.fill("#headers > tbody > tr:nth-child(11) > td > textarea", msg);
                page.click("#headers > tbody > tr:nth-child(9) > td > input[type=submit]:nth-child(1)");
            }

            page.close();
            browserContext.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
