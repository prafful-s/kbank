package com.adobe.kbank.core.models;

import com.adobe.kbank.core.services.QueryComponent;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class}, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class RMArticleModel {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @OSGiService
    QueryComponent queryComponent;

    @SlingObject
    SlingHttpServletRequest slingRequest;

    private String resourcePath;

    @PostConstruct
    protected void post() {
        if (null != slingRequest) {
            String queryString = slingRequest.getQueryString();
            log.info("queryString {}", queryString);
            String currentPagePath = slingRequest.getPathInfo();
            log.info("currentPagePath {}", currentPagePath);
            if (queryString.split("=").length > 1) {
                String mainArticlePath = queryString.split("=")[1];
                log.info("mainArticlePath {}", mainArticlePath);
                resourcePath = queryComponent.getArticlesResourcePath(mainArticlePath);
            }
        }
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public void setResourcePath(String resourcePath) {
        this.resourcePath = resourcePath;
    }
}
