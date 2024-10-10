package com.adobe.kbank.core.services;

import java.util.ArrayList;
import java.util.Map;

public interface QueryComponent {

    ArrayList<Map<String, String>> getArticlesList (String parentPage, String limit, String oderBy);

    ArrayList<Map<String, String>> getArticlesListBasedOnTags (String parentPage, String limit, String oderBy, String articleTag);

}
