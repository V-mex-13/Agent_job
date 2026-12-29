package com.placemant_team.agent_system.service;

import tools.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;


@Service
public class Search_Engin {



    private final RestClient restClient;

    public Search_Engin(RestClient.Builder restClient) {
        this.restClient = restClient.build();
    }


    public String searchCompany(String company) {
        JsonNode root = restClient.post()
                .uri("https://api.tavily.com/search")
                .header("Authorization", "Bearer " + System.getenv("TAVILY_API_KEY"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", company + " company what they do", "max_results", 1))
                .retrieve()
                .body(JsonNode.class);

        if (root == null) return "";
        String text = root.path("results").path(0).path("content").asText("");
        return text.length() > 500 ? text.substring(0, 500) : text;
    }






    public String getHtmlByName(String name) {
        String url = "https://" + name.trim().toLowerCase();

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);
    }











}
