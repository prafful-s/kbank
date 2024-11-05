package com.adobe.kbank.core.services.Impl;

import com.adobe.kbank.core.models.ArticleModel;
import com.adobe.kbank.core.services.FragmentQueryComponent;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component(immediate = true, service = FragmentQueryComponent.class)
public class FragmentQueryComponentImpl implements FragmentQueryComponent {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Reference
    QueryBuilder builder;

    @Reference
    ResourceResolverFactory resourceResolverFactory;

    @Override
    public JsonArray getRecommendedFragmentListBasedOnTags(String parentPage, String limit, String oderBy, String tag) {
        JsonArray list = new JsonArray();
        try {
            log.info("getListBasedOnTags method started");
            ResourceResolver resolver = resourceResolverFactory.getServiceResourceResolver(Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "read-write-service"));
            Map<String, String> map = new HashMap<>();
            map.put("path", parentPage);
            map.put("type", "dam:AssetContent");
            map.put("1_property", "contentFragment");
            map.put("1_property.value", "true");
            if (null != tag) {
                map.put("2_property", "articleTag");
                map.put("2_property.value", tag);
            }
            map.put("orderby", "@jcr:lastModified");
            map.put("orderby.sort", oderBy);
            map.put("p.limit", limit);
            log.info("map value check for getListBasedOnTags {}", map);
            Query query = builder.createQuery(PredicateGroup.create(map), resolver.adaptTo(Session.class));
            SearchResult result = query.getResult();
            int hitsPerPage = result.getHits().size();
            log.info("hits count for getListBasedOnTags {}", hitsPerPage);
            for (Hit hit : result.getHits()) {
                log.info("individual hit path {}", hit.getPath());
                JsonObject jsonObj = new JsonObject();
                Resource resource = resolver.getResource(hit.getPath()+"/data/master");
                ArticleModel articleModel = resource.adaptTo(ArticleModel.class);
                jsonObj.addProperty("title", articleModel.getTitle());
                jsonObj.addProperty("description", articleModel.getDescription());
                jsonObj.addProperty("fileReference", articleModel.getFileReference());
                if (null != articleModel.getArticleTag()) {
                    jsonObj.addProperty("tag", articleModel.getArticleTag());
                }
                if (null != articleModel.getHashTagList()) {
                    jsonObj.addProperty("hashTagList", articleModel.getHashTagList());
                }
                jsonObj.addProperty("pagePath", "/content/rm-intranet/language-masters/en/fragment-details.html?refFragment="+hit.getPath().replace("/jcr:content", StringUtils.EMPTY));
                log.info("map associated with article {}", jsonObj);
                list.add(jsonObj);
            }
        } catch (LoginException | RepositoryException e) {
            log.error("Exception has occurred {}", e.getMessage());
        }
        return list;
    }

}
