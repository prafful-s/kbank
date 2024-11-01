package com.adobe.kbank.core.models;

import com.adobe.kbank.core.services.QueryComponent;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Map;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ArticlesList {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private ArrayList<Map<String, String>> objectList = new ArrayList<Map<String, String>>();

    @Inject
    @Default(values = {"/content/kbank/language-masters/en/"})
    private String parentPage;

    @Inject
    @Default(values = {"desc"})
    private String sortOrder;

    @Inject
    @Default(values = {"-1"})
    private String maxItems;

    @Inject
    private String articleTag;

    @OSGiService
    QueryComponent queryComponent;

    @Self
    Resource resource;

    @PostConstruct
    protected void post() {
        log.info("parentPage path value {}", parentPage);
        log.info("sortOrder value {}", sortOrder);
        log.info("maxItems value {}", maxItems);
        log.info("articleTag value {}", articleTag);
        if (null != articleTag)
            objectList = queryComponent.getArticlesListBasedOnTags(parentPage, maxItems, sortOrder, articleTag, resource.getPath());
        else
            objectList = queryComponent.getArticlesList(parentPage, maxItems, sortOrder, resource.getPath());
        for (Map<String, String> indMap : objectList) {
            log.info("Map received {}", indMap);
        }
    }

    public ArrayList<Map<String, String>> getObjectList() {
        return objectList;
    }
}
