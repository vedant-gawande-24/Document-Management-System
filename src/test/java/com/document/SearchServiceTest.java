package com.document;

import com.document.dto.SearchDto;
import com.document.model.Document;
import com.document.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SearchServiceTest {

    @Autowired private SearchService searchService;

    @Test
    void findsSeededDocumentByKeyword() {
        SearchDto dto = new SearchDto();
        dto.setKeyword("Security");
        List<Document> results = searchService.search(dto);
        assertThat(results).isNotEmpty();
    }
}
