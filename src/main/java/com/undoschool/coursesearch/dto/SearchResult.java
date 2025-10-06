package com.undoschool.coursesearch.dto;

import com.undoschool.coursesearch.document.CourseDocument;
import lombok.Data;

import java.util.List;

@Data
public class SearchResult {
    private final long total;
    private final List<CourseDocument> courses;
}