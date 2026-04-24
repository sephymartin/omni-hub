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
package top.sephy.leecode;

public class PalindromeNumber {

    static class Solution1 {
        public static boolean isPalindrome(int x) {
            String str = String.valueOf(x);
            char[] chars = str.toCharArray();
            int i = 0;
            int j = chars.length - 1;
            while (i < j) {
                if (chars[i] != chars[j]) {
                    return false;
                }
                i++;
                j--;
            }
            return chars[i] == chars[j];
        }
    }

    static class Solution2 {
        public static boolean isPalindrome(int x) {
            if (x < 0) {
                return false;
            }

            int y = x;
            int n = 0;

            while (y > 0) {
                int lastDigit = y % 10;
                n = n * 10 + lastDigit;
                y /= 10;
            }
            return n == x;
        }
    }

    public static void main(String[] args) {}
}
