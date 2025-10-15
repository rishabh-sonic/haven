package com.haven.service;

import com.haven.model.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opensearch.action.delete.DeleteRequest;
import org.opensearch.action.index.IndexRequest;
import org.opensearch.action.search.SearchRequest;
import org.opensearch.action.search.SearchResponse;
import org.opensearch.client.RequestOptions;
import org.opensearch.client.RestHighLevelClient;
import org.opensearch.index.query.MultiMatchQueryBuilder;
import org.opensearch.index.query.QueryBuilders;
import org.opensearch.search.SearchHit;
import org.opensearch.search.builder.SearchSourceBuilder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private static final String INDEX = "haven_posts";

    private final RestHighLevelClient client;

    public void indexPost(Post post) {
        try {
            Map<String, Object> doc = new HashMap<>();
            doc.put("id", post.getId());
            doc.put("title", post.getTitle());
            doc.put("body", post.getBody());
            doc.put("authorId", post.getAuthor().getId());
            doc.put("authorUsername", post.getAuthor().getUsername());
            doc.put("createdAt", post.getCreatedAt().toString());
            client.index(new IndexRequest(INDEX).id(post.getId().toString()).source(doc),
                    RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.warn("Failed to index post {}: {}", post.getId(), e.getMessage());
        }
    }

    public void deletePost(Long postId) {
        try {
            client.delete(new DeleteRequest(INDEX, postId.toString()), RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.warn("Failed to delete post {} from index: {}", postId, e.getMessage());
        }
    }

    public List<Map<String, Object>> search(String query) {
        try {
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(QueryBuilders.multiMatchQuery(query, "title", "body")
                    .type(MultiMatchQueryBuilder.Type.BEST_FIELDS)
                    .fuzziness("AUTO"));
            sourceBuilder.size(20);

            SearchRequest request = new SearchRequest(INDEX);
            request.source(sourceBuilder);

            SearchResponse response = client.search(request, RequestOptions.DEFAULT);
            List<Map<String, Object>> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                Map<String, Object> source = hit.getSourceAsMap();
                source.put("_score", hit.getScore());
                results.add(source);
            }
            return results;
        } catch (IOException e) {
            log.warn("Search failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
