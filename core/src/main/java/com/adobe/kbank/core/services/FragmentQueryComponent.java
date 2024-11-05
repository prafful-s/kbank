package com.adobe.kbank.core.services;

import com.google.gson.JsonArray;

public interface FragmentQueryComponent {
    JsonArray getRecommendedFragmentListBasedOnTags(String parentPage, String limit, String oderBy, String articleTag);
}
