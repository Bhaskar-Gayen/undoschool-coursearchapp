package com.undoschool.coursesearch.controller;

import com.undoschool.coursesearch.service.CourseSearchService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.undoschool.coursesearch.dto.SearchResult;
import com.undoschool.coursesearch.dto.SearchParams;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class CourseSearchController {

    private final CourseSearchService searchService;

    @GetMapping
    public ResponseEntity<SearchResult> searchCourses(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false, defaultValue = "upcoming") String sort,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size
    ) {
        SearchParams params = new SearchParams();
        params.setQ(q);
        params.setMinAge(minAge);
        params.setMaxAge(maxAge);
        params.setCategory(category);
        params.setType(type);
        params.setMinPrice(minPrice);
        params.setMaxPrice(maxPrice);
        params.setStartDate(startDate);
        params.setSort(sort);
        params.setPage(page);
        params.setSize(size);

        SearchResult result = searchService.searchCourses(params);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/suggest")
    public ResponseEntity<SuggestionResponse> getAutocompleteSuggestions(
            @RequestParam String q
    ) {
        List<String> suggestions = searchService.getAutocompleteSuggestions(q);
        return ResponseEntity.ok(new SuggestionResponse(suggestions));
    }

    @Data
    @AllArgsConstructor
    public static class SuggestionResponse {
        private List<String> suggestions;
    }
}