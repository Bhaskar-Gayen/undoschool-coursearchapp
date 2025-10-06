package com.undoschool.coursesearch.service;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.undoschool.coursesearch.document.CourseDocument;
import com.undoschool.coursesearch.dto.SearchParams;
import com.undoschool.coursesearch.dto.SearchResult;
import com.undoschool.coursesearch.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseSearchService {

    private final CourseRepository repository;
    private final ObjectMapper objectMapper;

    @Value("classpath:sample-courses.json")
    private Resource sampleDataResource;

    @PostConstruct
    public void initializeIndex() {
        try {
            log.info("Creating Elasticsearch index if not exists...");
            repository.createIndexIfNotExists();

            log.info("Loading sample courses from JSON...");
            CourseDocument[] courses = objectMapper.readValue(
                    sampleDataResource.getInputStream(),
                    CourseDocument[].class
            );

            log.info("Bulk indexing {} courses...", courses.length);
            repository.bulkIndexCourses(Arrays.asList(courses));

            log.info("Successfully indexed {} courses", courses.length);
        } catch (IOException e) {
            log.error("Failed to initialize index and load data", e);
            throw new RuntimeException("Failed to initialize Elasticsearch index", e);
        }
    }

    public SearchResult searchCourses(SearchParams params) {
        try {
            List<Query> mustQueries = new ArrayList<>();


            if (params.getQ() != null && !params.getQ().isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .multiMatch(m -> m
                                .query(params.getQ())
                                .fields("title^2", "description")
                                .fuzziness("AUTO")
                        )
                ));
            }


            if (params.getCategory() != null && !params.getCategory().isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .term(t -> t
                                .field("category")
                                .value(params.getCategory())
                        )
                ));
            }

            // Type filter
            if (params.getType() != null && !params.getType().isEmpty()) {
                mustQueries.add(Query.of(q -> q
                        .term(t -> t
                                .field("type")
                                .value(params.getType())
                        )
                ));
            }


            if (params.getMinAge() != null) {
                mustQueries.add(Query.of(q -> q
                        .range(r -> r
                                .number(n -> n
                                        .field("maxAge")
                                        .gte(Double.valueOf(params.getMinAge()))
                                )
                        )
                ));
            }


            if (params.getMaxAge() != null) {
                mustQueries.add(Query.of(q -> q
                        .range(r -> r
                                .number(n -> n
                                        .field("minAge")
                                        .lte(Double.valueOf(params.getMaxAge()))
                                )
                        )
                ));
            }


            if (params.getMinPrice() != null || params.getMaxPrice() != null) {
                mustQueries.add(Query.of(q -> q
                        .range(r -> r
                                .number(n -> {
                                    if (params.getMinPrice() != null) {
                                        n.field("price").gte(params.getMinPrice());
                                    }
                                    if (params.getMaxPrice() != null) {
                                        n.field("price").lte(params.getMaxPrice());
                                    }
                                    return n.field("price");
                                })
                        )
                ));
            }


            if (params.getStartDate() != null) {
                mustQueries.add(Query.of(q -> q
                        .range(r -> r
                                .date(d -> d
                                        .field("nextSessionDate")
                                        .gte(params.getStartDate())
                                )
                        )
                ));
            }


            BoolQuery boolQuery = BoolQuery.of(b -> {
                if (!mustQueries.isEmpty()) {
                    b.must(mustQueries);
                }
                return b;
            });


            SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                    .index(repository.getIndexName())
                    .query(Query.of(q -> q.bool(boolQuery)))
                    .from(params.getPage() * params.getSize())
                    .size(params.getSize());


            String sort = params.getSort() != null ? params.getSort() : "upcoming";
            switch (sort.toLowerCase()) {
                case "priceasc":
                    searchBuilder.sort(s -> s.field(f -> f.field("price").order(SortOrder.Asc)));
                    break;
                case "pricedesc":
                    searchBuilder.sort(s -> s.field(f -> f.field("price").order(SortOrder.Desc)));
                    break;
                case "upcoming":
                default:
                    searchBuilder.sort(s -> s.field(f -> f.field("nextSessionDate").order(SortOrder.Asc)));
                    break;
            }

            SearchResponse<CourseDocument> response = repository.search(searchBuilder.build());

            List<CourseDocument> courses = response.hits().hits().stream()
                    .map(Hit::source)
                    .collect(Collectors.toList());

            long total = response.hits().total() != null ? response.hits().total().value() : 0;

            return new SearchResult(total, courses);

        } catch (IOException e) {
            log.error("Error executing search", e);
            throw new RuntimeException("Failed to execute search", e);
        }
    }

    public List<String> getAutocompleteSuggestions(String prefix) {
        try {
            return repository.getSuggestions(prefix);
        } catch (IOException e) {
            log.error("Error getting suggestions", e);
            throw new RuntimeException("Failed to get suggestions", e);
        }
    }


}