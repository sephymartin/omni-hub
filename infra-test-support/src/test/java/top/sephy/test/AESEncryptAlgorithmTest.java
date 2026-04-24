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

import java.util.Arrays;
import java.util.Properties;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.shardingsphere.encrypt.algorithm.standard.AESEncryptAlgorithm;
import org.apache.shardingsphere.encrypt.api.context.EncryptContext;

public class AESEncryptAlgorithmTest {

    // static {
    // BouncyCastleProvider provider = (BouncyCastleProvider) Security.getProvider("BC");
    // if (provider == null) {
    // provider = new BouncyCastleProvider();
    // Security.addProvider(provider);
    // }
    // }

    public static void main(String[] args) {

        System.out.println(Hex.encodeHexString(DigestUtils.sha1("ylfin.com")));

        System.out.println(Hex.encodeHexString(Arrays.copyOf(DigestUtils.sha1("ylfin.com"), 16)));

        AESEncryptAlgorithm algorithm = new AESEncryptAlgorithm();
        Properties props = new Properties();
        props.setProperty("aes-key-value", "ylfin.com");
        algorithm.init(props);
        String encrypted =
            algorithm.encrypt("18621043685", new EncryptContext("master", "jinfu_user_pro", "bank_card", "MOBILE_NO"));
        System.out.println(encrypted);
    }
}
