package com.undoschool.coursesearch.dto;

import com.undoschool.coursesearch.document.CourseDocument;
import lombok.Data;

import java.util.List;

@Data
public class SearchParams {
    private String q;
    private Integer minAge;
    private Integer maxAge;
    private String category;
    private String type;
    private Double minPrice;
    private Double maxPrice;
    private String startDate;
    private String sort;
    private Integer page = 0;
    private Integer size = 10;
}

