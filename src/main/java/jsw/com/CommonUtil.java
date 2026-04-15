package jsw.com;

import org.apache.commons.csv.CSVRecord;
import org.springframework.ai.document.Document;

import java.util.*;

import static java.lang.Double.parseDouble;

import static jsw.api.ai.dto.ResultHeaders.get;
import static  jsw.api.ai.dto.ResultHeaders.H;

public final class CommonUtil {

    public static Document toDocument(Map<String, String> row) {
        String testName = get(row, H.TEST_NAME);
        String resultVal = get(row, H.RESULT_VAL);

        // 노이즈 방지: 최소 필수값 없으면 스킵
        if (isBlank(testName) || isBlank(resultVal)) return null;

        String content = """
            [검사결과]
            출처: %s
            통합연구번호: %s
            연령대: %s / 생년월: %s
            성별: %s / 혈액형: %s
            내원: %s (내원번호 %s)
            질환: %s
            검사일자: %s
            
            검사명: %s
            검사코드: %s (EDI %s)
            검체: %s (%s)
            결과: %s %s
            참고치: %s
            """.formatted(
                nvl(get(row, H.SOURCE_ORG)),
                nvl(get(row, H.STUDY_ID)),
                nvl(get(row, H.AGE_BAND)),
                nvl(get(row, H.BIRTH_YM)),
                nvl(get(row, H.SEX_CD)),
                nvl(get(row, H.BLOOD_TYPE)),
                nvl(get(row, H.VISIT_TYPE)),
                nvl(get(row, H.VISIT_NO)),
                nvl(get(row, H.DISEASE_TYPE)),
                formatDate(get(row, H.TEST_DATE)),
                nvl(testName),
                nvl(get(row, H.TEST_CODE)),
                nvl(get(row, H.EDI_CODE)),
                nvl(get(row, H.SPECIMEN_NM)),
                nvl(get(row, H.SPECIMEN_CD)),
                nvl(resultVal),
                nvl(get(row, H.RESULT_UNIT)),
                nvl(get(row, H.REF_RANGE))
        );

        Map<String, Object> meta = new HashMap<>();

        meta.put("source_org", get(row, H.SOURCE_ORG));
        meta.put("study_id", get(row, H.STUDY_ID));
        meta.put("age_band", get(row, H.AGE_BAND));
        meta.put("birth_ym", get(row, H.BIRTH_YM));

        meta.put("sex_cd", get(row, H.SEX_CD));
        meta.put("blood_type", get(row, H.BLOOD_TYPE));

        meta.put("visit_type", get(row, H.VISIT_TYPE));
        meta.put("visit_no", get(row, H.VISIT_NO));
        meta.put("disease_type", get(row, H.DISEASE_TYPE));

        meta.put("test_date", formatDate(get(row, H.TEST_DATE)));
        meta.put("test_code", get(row, H.TEST_CODE));
        meta.put("test_name", get(row, H.TEST_NAME));
        meta.put("edi_code", get(row, H.EDI_CODE));

        meta.put("specimen_code", get(row, H.SPECIMEN_CD));
        meta.put("specimen_name", get(row, H.SPECIMEN_NM));

        meta.put("result_unit", get(row, H.RESULT_UNIT));
        parseDouble(resultVal).ifPresent(v -> meta.put("result_value_num", v));

        // 참고치 raw도 저장(나중에 ref_low/ref_high 파싱 추가 가능)
        meta.put("ref_range", get(row, H.REF_RANGE));

        return new Document(content, meta);
    }

    public static Map<String, String> normalizeHeaderMap(List<String> originalHeaders) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String h : originalHeaders) {
            if (h == null) continue;
            String normalized = h.replace("\uFEFF", "").trim();
            map.put(normalized, h);
        }
        return map;
    }

    public static String safeGet(CSVRecord record, String header) {
        try {
            return record.isMapped(header) ? record.get(header) : null;
        } catch (Exception e) {
            return null;
        }
    }

    // =========================
    // util
    // =========================

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static String formatDate(String yyyymmdd) {
        if (yyyymmdd == null) return "";
        String s = yyyymmdd.trim();
        if (s.length() != 8) return s;
        return s.substring(0, 4) + "-" + s.substring(4, 6) + "-" + s.substring(6, 8);
    }

    private static Optional<Double> parseDouble(String value) {
        try {
            if (value == null) return Optional.empty();
            return Optional.of(Double.parseDouble(value.trim()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
