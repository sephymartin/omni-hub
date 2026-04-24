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

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

public class DefaultCookieManager implements CookieManager {

    private final Map<String, Map<String, Map<String, HttpCookie>>> cookies = new TreeMap<>();

    private final transient ReadWriteLock lock;

    public DefaultCookieManager() {
        this(null);
    }

    public DefaultCookieManager(Collection<HttpCookie> cookies) {
        this.lock = new ReentrantReadWriteLock();
        if (cookies != null) {
            for (HttpCookie cookie : cookies) {
                addCookie(cookie);
            }
        }
    }

    @Override
    public void addCookie(HttpCookie cookie) {
        if (cookie != null) {
            lock.writeLock().lock();
            try {
                // first remove any old cookie that is equivalent
                remove(cookie.getDomain(), cookie.getPath(), cookie.getName());
                // if (cookie.getExpiry() != null && cookie.getExpiry().before(new Date())) {
                add(cookie.getDomain(), cookie.getPath(), cookie.getName(), cookie);
                // }
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    private void remove(String domain, String path, String name) {
        Map<String, Map<String, HttpCookie>> domainMap = cookies.get(domain);
        if (domainMap != null) {
            Map<String, HttpCookie> pathMap = domainMap.get(path);
            if (pathMap != null) {
                pathMap.remove(name);
                if (pathMap.isEmpty()) {
                    domainMap.remove(path);
                    if (domainMap.isEmpty()) {
                        cookies.remove(domain);
                    }
                }
            }
        }
    }

    private void add(String domain, String path, String name, HttpCookie cookieWrapper) {
        Map<String, Map<String, HttpCookie>> domainMap = cookies.computeIfAbsent(domain, d -> new TreeMap<>());
        Map<String, HttpCookie> pathMap = domainMap.computeIfAbsent(path, p -> new TreeMap<>());
        pathMap.put(name, cookieWrapper);
    }

    @Override
    public List<HttpCookie> getCookies() {
        lock.readLock().lock();
        try {
            return cookies.values().stream() // => Map<String, Map<String, HttpCookie>>
                .map(Map::values) // => Collection<Map<String, HttpCookie>>>
                .flatMap(Collection::stream) // => Map<String, HttpCookie>>
                .map(Map::values) // => Collection<HttpCookie>
                .flatMap(Collection::stream).collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean clearExpired(Date date) {
        if (date == null) {
            return false;
        }
        lock.writeLock().lock();
        try {
            boolean removed = false;
            for (HttpCookie cookie : getCookies()) {
                if (cookie.getExpiry() != null && date.after(cookie.getExpiry())) {
                    remove(cookie.getDomain(), cookie.getPath(), cookie.getName());
                    removed = true;
                }
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            cookies.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }
}
