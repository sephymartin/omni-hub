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

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Date;
import java.util.List;

import org.apache.commons.dbutils.DbUtils;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.io.FileUtils;
import org.springframework.util.ResourceUtils;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.JsonNode;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.utils.DateTimeUtils;
import top.sephy.infra.utils.JacksonUtils;

@Slf4j
public class TempTest1 {

    public static void main(String[] args) throws Exception {
        String json =
            FileUtils.readFileToString(ResourceUtils.getFile("classpath:tmp/仲裁通数据.json"), StandardCharsets.UTF_8);
        JsonNode root = JacksonUtils.jsonToTree(json);
        JsonNode result = root.path("result");
        List<Case> cases = JacksonUtils.jsonToList(result.toString(), Case.class);

        if (DbUtils.loadDriver("com.mysql.cj.jdbc.Driver")) {

            try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://192.168.50.21:3306/sephy_app?useFastDateParsing=false&zeroDateTimeBehavior=convertToNull&useSSL=false",
                "root", "EKyy7BRWxQM98K")) {

                String sql =
                    "insert into ylfin_case_doc(case_no, province, city, court_id, court_name, doc_type, doc_url, loan_bill_no, res_phone, respondents, create_time) values (?,?,?,?,?,?,?,?,?,?,?)";

                Object[][] params = new Object[cases.size()][11];

                for (int i = 0; i < cases.size(); i++) {
                    int j = 0;
                    Case c = cases.get(i);
                    params[i][j++] = c.getCaseNo();
                    params[i][j++] = c.getProvince();
                    params[i][j++] = c.getCity();
                    params[i][j++] = c.getCourtId();
                    params[i][j++] = c.getCourtName();

                    params[i][j++] = c.getDocType();
                    params[i][j++] = c.getDocUrl();
                    params[i][j++] = c.getLoanBillNo();
                    params[i][j++] = c.getResPhone();
                    params[i][j++] = c.getRespondents();

                    params[i][j++] = c.getCreateTime();
                }

                QueryRunner queryRunner = new QueryRunner();

                int[] batch = queryRunner.batch(connection, sql, params);
            }
        }

    }

    @Data
    public static class Case {

        private String caseNo;

        private String province;

        private String city;

        private String courtId;

        private String courtName;

        private Integer docType;

        private String docUrl;

        private String loanBillNo;

        private String resPhone;

        private String respondents;

        @JsonFormat(pattern = DateTimeUtils.PATTERN_YYYY_MM_DD, timezone = DateTimeUtils.TIME_ZONE_BEIJING)
        private Date createTime;
    }
}
