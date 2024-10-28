package com.adobe.kbank.core.services;

import com.google.gson.JsonArray;

import java.util.ArrayList;
import java.util.Map;

public interface QueryComponent {

    ArrayList<Map<String, String>> getArticlesList (String parentPage, String limit, String oderBy);

    String getArticlesResourcePath(String parentPage);

    ArrayList<Map<String, String>> getArticlesListBasedOnTags (String parentPage, String limit, String oderBy, String articleTag);

    JsonArray getRecommendedArticlesList(String parentPage, String limit, String tag);
}
