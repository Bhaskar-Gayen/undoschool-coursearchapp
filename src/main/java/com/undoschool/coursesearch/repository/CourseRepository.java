package com.undoschool.coursesearch.repository;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.*;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import com.undoschool.coursesearch.document.CourseDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class CourseRepository {

    private static final String INDEX_NAME = "courses";
    private final ElasticsearchClient client;

    public void createIndexIfNotExists() throws IOException {
        boolean exists = client.indices()
                .exists(ExistsRequest.of(e -> e.index(INDEX_NAME)))
                .value();

        if (!exists) {
            TypeMapping typeMapping = TypeMapping.of(tm -> tm
                    .properties("id", Property.of(p -> p.keyword(KeywordProperty.of(k -> k))))
                    .properties("title", Property.of(p -> p.text(TextProperty.of(t -> t))))
                    .properties("description", Property.of(p -> p.text(TextProperty.of(t -> t))))
                    .properties("category", Property.of(p -> p.keyword(KeywordProperty.of(k -> k))))
                    .properties("type", Property.of(p -> p.keyword(KeywordProperty.of(k -> k))))
                    .properties("gradeRange", Property.of(p -> p.keyword(KeywordProperty.of(k -> k))))
                    .properties("minAge", Property.of(p -> p.integer(IntegerNumberProperty.of(i -> i))))
                    .properties("maxAge", Property.of(p -> p.integer(IntegerNumberProperty.of(i -> i))))
                    .properties("price", Property.of(p -> p.double_(DoubleNumberProperty.of(d -> d))))
                    .properties("nextSessionDate", Property.of(p -> p.date(DateProperty.of(d -> d))))
                    .properties("suggest", Property.of(p -> p.completion(CompletionProperty.of(c -> c))))
            );

            CreateIndexRequest createIndexRequest = CreateIndexRequest.of(c -> c
                    .index(INDEX_NAME)
                    .mappings(typeMapping)
            );

            client.indices().create(createIndexRequest);
        }
    }

    public void bulkIndexCourses(List<CourseDocument> courses) throws IOException {
        BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();

        for (CourseDocument course : courses) {
            bulkBuilder.operations(op -> op
                    .index(idx -> idx
                            .index(INDEX_NAME)
                            .id(course.getId())
                            .document(course)
                    )
            );
        }

        BulkResponse response = client.bulk(bulkBuilder.build());

        if (response.errors()) {
            throw new RuntimeException("Bulk indexing had errors: " +
                    response.items().stream()
                            .filter(i -> i.error() != null)
                            .map(i -> i.error().reason())
                            .collect(Collectors.joining(", ")));
        }
    }

    public SearchResponse<CourseDocument> search(co.elastic.clients.elasticsearch.core.SearchRequest request)
            throws IOException {
        return client.search(request, CourseDocument.class);
    }

    public List<String> getSuggestions(String prefix) throws IOException {
        var response = client.search(s -> s
                        .index(INDEX_NAME)
                        .suggest(suggest -> suggest
                                .suggesters("course-suggest", suggester -> suggester
                                        .prefix(prefix)
                                        .completion(c -> c
                                                .field("suggest")
                                                .size(10)
                                                .skipDuplicates(true)
                                        )
                                )
                        ),
                CourseDocument.class
        );

        List<String> suggestions = new ArrayList<>();
        List<Suggestion<CourseDocument>> courseSuggest = response.suggest().get("course-suggest");

        if (courseSuggest != null && !courseSuggest.isEmpty()) {
            for (Suggestion<CourseDocument> suggestion : courseSuggest) {
                if (suggestion.isCompletion()) {
                    for (CompletionSuggestOption<CourseDocument> option : suggestion.completion().options()) {
                        suggestions.add(option.text());
                    }
                }
            }
        }

        return suggestions;
    }

    public String getIndexName() {
        return INDEX_NAME;
    }
}