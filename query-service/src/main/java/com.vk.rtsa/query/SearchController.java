package com.vk.rtsa.query;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/search")
public class SearchController {

    private final ElasticsearchClient es;

    public SearchController(ElasticsearchClient es) {
        this.es = es;
    }

    @GetMapping
    public Object search(@RequestParam("q") String q) throws IOException {
        SearchResponse<Map> resp = es.search(s -> s
                .index("logs")
                .query(QueryStringQuery.of(t -> t.query(q))._toQuery())
                .size(50), Map.class);
        return resp.hits().hits();
    }
}
