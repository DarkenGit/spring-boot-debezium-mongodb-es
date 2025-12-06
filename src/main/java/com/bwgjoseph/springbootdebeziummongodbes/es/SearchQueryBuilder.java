package com.bwgjoseph.springbootdebeziummongodbes.es;

import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;

public class SearchQueryBuilder {

    private SearchQueryBuilder() {}

    public static NativeQuery buildMultiMatchQuery(final SearchRequest searchRequest, final Pageable pageable) {

        // 1. Build the MultiMatchQuery DSL object using the new builder pattern
        MultiMatchQuery multiMatchQuery = MultiMatchQuery.of(m -> {
            // Set the search term (query)
            m.query(searchRequest.searchTerm());

            // Set the type (equivalent to MultiMatchQueryBuilder.Type.CROSS_FIELDS)
            m.type(TextQueryType.CrossFields);

            // Set the fields. The new client uses a list, so we map and collect them.
            m.fields(searchRequest.fields().stream().toList());

            return m;
        });

        // 2. Wrap the DSL query into the standard QueryDsl object
        // This is necessary because the NativeQuery.builder() expects the QueryDsl type.
        Query queryDsl = Query.of(q -> q.multiMatch(multiMatchQuery));

        // 3. Build the final Spring Data Query using the NativeQuery builder
        return NativeQuery.builder()
                .withQuery(queryDsl)
                .withPageable(pageable)
                .build();
    }
}
