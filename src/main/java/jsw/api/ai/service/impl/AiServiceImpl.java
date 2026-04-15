package jsw.api.ai.service.impl;

import jsw.api.ai.service.AiService;
import jsw.com.CommonUtil;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.csv.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service("AiService")
public class AiServiceImpl implements AiService {
    @Override
    public List<Document> inspectionResult(MultipartFile file) {

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreSurroundingSpaces(true)
                .setTrim(true)
                .setQuote('"')
                .build();
        List<Document> docs = new ArrayList<>();

        try (
                Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
                CSVParser parser = format.parse(reader)
        ) {
            // normalizedHeader -> originalHeader
            Map<String, String> headerMap = CommonUtil.normalizeHeaderMap(parser.getHeaderNames());

            for (CSVRecord record : parser) {
                Map<String, String> row = new LinkedHashMap<>();
                for (Map.Entry<String, String> e : headerMap.entrySet()) {
                    String normalizedHeader = e.getKey();
                    String originalHeader = e.getValue();
                    row.put(normalizedHeader, CommonUtil.safeGet(record, originalHeader));
                }

                Document doc = CommonUtil.toDocument(row);
                if (doc != null) docs.add(doc);
            }

            return docs;

        } catch (IOException e) {
            throw new RuntimeException("CSV 파일 읽기 실패", e);
        }
    }
}
