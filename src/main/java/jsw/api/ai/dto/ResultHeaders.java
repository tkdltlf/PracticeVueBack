package jsw.api.ai.dto;

import java.util.Map;

public class ResultHeaders {

    public enum H {
        SOURCE_ORG("데이터출처코드(코드명)"),
        STUDY_ID("통합연구번호"),
        AGE_BAND("연령대"),
        BIRTH_YM("생년월"),
        VISIT_NO("내원번호"),
        SEX_CD("성별구분코드(코드명)"),
        BLOOD_TYPE("혈액형구분코드(코드명)"),
        VISIT_TYPE("내원구분코드(코드명)"),
        DISEASE_TYPE("질환종류코드(코드명)"),
        TEST_DATE("검사일자"),
        SPECIMEN_CD("검체코드"),
        SPECIMEN_NM("검체코드(코드명)"),
        TEST_CODE("검사코드"),
        TEST_NAME("검사코드(코드명)"),
        RESULT_VAL("검사결과"),
        RESULT_UNIT("결과단위"),
        REF_RANGE("검사참고치"),
        EDI_CODE("EDI코드");

        private final String key;
        H(String key) { this.key = key; }
        public String key() { return key; }
    }

    public static String get(Map<String, String> row, H h) {
        if (row == null) return "";
        String v = row.get(h.key());   // 또는 h.getKey() 네 구현에 맞게
        return v == null ? "" : v.trim();
    }
}
