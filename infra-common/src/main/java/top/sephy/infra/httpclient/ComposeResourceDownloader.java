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
package top.sephy.infra.httpclient;

/**
 * @author sephy
 * @date 2022-05-01 14:49
 */
public class ComposeResourceDownloader implements ResourceDownloader {

    private HttpClientResourceDownloader httpClientResourceDownloader;

    private PlaywrightResourceDownloader playwrightResourceDownloader;

    public ComposeResourceDownloader(HttpClientResourceDownloader httpClientResourceDownloader,
        PlaywrightResourceDownloader playwrightResourceDownloader) {
        this.httpClientResourceDownloader = httpClientResourceDownloader;
        this.playwrightResourceDownloader = playwrightResourceDownloader;
    }

    @Override
    public TextResource downloadText(DownloadRequest request) {
        if (request.getDownloaderType() == DownloaderType.HTTPCLIENT) {
            return httpClientResourceDownloader.downloadText(request);
        } else if (request.getDownloaderType() == DownloaderType.PLAYWRIGHT) {
            return playwrightResourceDownloader.downloadText(request);
        }
        return null;
    }

    @Override
    public BinaryResource downloadBinary(DownloadRequest request) {
        return null;
    }
}
