package com.adobe.kbank.core.services.Impl;

import com.adobe.kbank.core.models.ArticleModel;
import com.adobe.kbank.core.services.QueryComponent;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.*;

@Component(immediate = true, service = QueryComponent.class)
public class QueryComponentImpl implements QueryComponent {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Reference
    QueryBuilder builder;

    @Reference
    ResourceResolverFactory resourceResolverFactory;

    @Override
    public ArrayList<Map<String, String>> getArticlesList (String parentPage, String limit, String oderBy) {
        ArrayList<Map<String, String>> list = new ArrayList<>();
        try {
            log.info("getArticlesList method started");
            ResourceResolver resolver = resourceResolverFactory.getServiceResourceResolver(Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "read-write-service"));
            Map<String, String> map = new HashMap<>();
            map.put("path", parentPage);
            map.put("type", "nt:unstructured");
            map.put("1_property", "sling:resourceType");
            map.put("1_property.value", "kbank/components/article");
            map.put("2_property", "excludeFromList");
            map.put("2_property.value", "no");
            map.put("orderby", "@jcr:lastModified");
            map.put("orderby.sort", oderBy);
            map.put("p.limit", limit);
            log.info("map value check {}", map);
            Query query = builder.createQuery(PredicateGroup.create(map), resolver.adaptTo(Session.class));
            SearchResult result = query.getResult();
            int hitsPerPage = result.getHits().size();
            log.info("getEventsList method ends with hits count {}", hitsPerPage);
            for(Hit hit : result.getHits()){
                log.info("individual hit path {}", hit.getPath());
                HashMap<String, String> objMap = new HashMap<>();
                Resource resource = resolver.getResource(hit.getPath());
                ArticleModel articleModel = resource.adaptTo(ArticleModel.class);
                objMap.put("title", articleModel.getTitle());
                objMap.put("description", articleModel.getDescription());
                objMap.put("fileReference", articleModel.getFileReference());
                if(null != articleModel.getPublishDate()){
                    objMap.put("publishDate", articleModel.getPublishDate());
                }
                if(null != articleModel.getArticleTag() ){
                    objMap.put("tag", articleModel.getArticleTag());
                }
                if(null != articleModel.getHashTagList() ){
                    objMap.put("hashTagList", articleModel.getHashTagList());
                }
                PageManager pageManager = resolver.adaptTo(PageManager.class);
                Page currentPage = pageManager.getContainingPage(resource);
                objMap.put("pagePath", currentPage.getPath());
                log.info("map associated with article {}", objMap);
                list.add(objMap);
            }
        } catch (LoginException | RepositoryException e) {
            log.error("Login Exception has occurred {}", e.getMessage());
        }
        return list;
    }

    @Override
    public ArrayList<Map<String, String>> getArticlesListBasedOnTags(String parentPage, String limit, String oderBy, String tag) {
        ArrayList<Map<String, String>> list = new ArrayList<>();
        try {
            log.info("getArticlesListBasedOnTags method started");
            ResourceResolver resolver = resourceResolverFactory.getServiceResourceResolver(Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "read-write-service"));
            Map<String, String> map = new HashMap<>();
            map.put("path", parentPage);
            map.put("type", "nt:unstructured");
            map.put("1_property", "sling:resourceType");
            map.put("1_property.value", "kbank/components/article");
            map.put("2_property", "articleTag");
            map.put("2_property.value", tag);
            map.put("3_property", "excludeFromList");
            map.put("3_property.value", "no");
            map.put("orderby", "@jcr:lastModified");
            map.put("orderby.sort", oderBy);
            map.put("p.limit", limit);
            log.info("map value check {}", map);
            Query query = builder.createQuery(PredicateGroup.create(map), resolver.adaptTo(Session.class));
            SearchResult result = query.getResult();
            int hitsPerPage = result.getHits().size();
            log.info("getEventsList method ends with hits count {}", hitsPerPage);
            for(Hit hit : result.getHits()){
                log.info("individual hit path {}", hit.getPath());
                HashMap<String, String> objMap = new HashMap<>();
                Resource resource = resolver.getResource(hit.getPath());
                ArticleModel articleModel = resource.adaptTo(ArticleModel.class);
                objMap.put("title", articleModel.getTitle());
                objMap.put("description", articleModel.getDescription());
                objMap.put("fileReference", articleModel.getFileReference());
                if(null != articleModel.getPublishDate()){
                    objMap.put("publishDate", articleModel.getPublishDate());
                }
                if(null != articleModel.getArticleTag()){
                    objMap.put("tag", articleModel.getArticleTag());
                }
                if(null != articleModel.getHashTagList() ){
                    objMap.put("hashTagList", articleModel.getHashTagList());
                }
                PageManager pageManager = resolver.adaptTo(PageManager.class);
                Page currentPage = pageManager.getContainingPage(resource);
                objMap.put("pagePath", currentPage.getPath());
                log.info("map associated with article {}", objMap);
                list.add(objMap);
            }
        } catch (LoginException | RepositoryException e) {
            log.error("Login Exception has occurred {}", e.getMessage());
        }
        return list;
    }
}
