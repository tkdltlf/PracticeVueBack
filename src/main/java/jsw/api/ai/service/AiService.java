package jsw.api.ai.service;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface AiService {

    List<Document> inspectionResult(MultipartFile file);
}
