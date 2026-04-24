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
package top.sephy.test;

/**
 * 针对 前端的 pako.js 压缩和解压插件 的发送、推送的数据处理 目标是使和Java 的zlib 压缩解压交互方便
 * 
 * @see http://nodeca.github.io/pako/#inflate
 * @author jx
 *
 */
public class PakoUtil {

    /**
     * 从 Pako.js 中接受的数据
     * 
     * @param arrStr 形如： 123,2,09, 字符串是由无符号整数构成，逗号分隔
     * @return
     */
    public static byte[] receive(String arrInt) {

        /**
         * 将数字字符串 -> byte[]
         */
        String[] a = arrInt.split(",");
        byte[] clientBytes = new byte[a.length];
        int i = 0;
        for (String e : a) {
            clientBytes[i] = Integer.valueOf(e).byteValue();

            i++;
        }
        return clientBytes;
    }

    /**
     * 发送给 Pako 的数据格式
     * 
     * @param bytes 服务端生成的字节数组
     * @return String 发送给 pako.js 的数据格式
     */
    public static String send(byte[] bytes) {
        String[] ints = new String[bytes.length];
        int j = 0;
        for (byte e : bytes) {
            int t = e;
            if (t < 0) {
                t += 256;
            }
            ints[j++] = String.valueOf(t);

        }

        return String.join(",", ints);
    }

}
