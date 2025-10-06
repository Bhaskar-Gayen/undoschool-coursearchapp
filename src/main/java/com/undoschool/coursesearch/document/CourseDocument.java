package com.undoschool.coursesearch.document;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDocument {

    private String id;
    private String title;
    private String description;
    private String category;
    private String type;
    private String gradeRange;
    private Integer minAge;
    private Integer maxAge;
    private Double price;

    @JsonProperty("nextSessionDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private Instant nextSessionDate;

    private SuggestField suggest;

    public void setTitle(String title) {
        this.title = title;
        this.suggest = new SuggestField(title);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuggestField {
        private String input;
    }
}
