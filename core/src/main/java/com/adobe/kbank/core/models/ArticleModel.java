package com.adobe.kbank.core.models;

import com.day.cq.tagging.TagManager;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;

import javax.inject.Inject;
import javax.inject.Named;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.util.Date;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ArticleModel {

    @Inject
    private String publishDate;

    @Inject
    private String fileReference;

    @Inject
    @Named("jcr:description")
    private String description;

    @Inject
    @Named("jcr:title")
    private String title;

    @Inject
    private String articleTag;

    @Inject
    private String articleReadTime;

    @Inject
    private String hashTagList;

    @Inject
    private String showHashTag;

    @Inject
    private String showArticleTag;

    @SlingObject
    ResourceResolver resolver;

    public String getFileReference() {
        return fileReference;
    }

    public void setFileReference(String fileReference) {
        this.fileReference = fileReference;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArticleTag() {
        String tag = null;
        if(null != articleTag){
            TagManager tagManager = resolver.adaptTo(TagManager.class);
            tag = tagManager.resolve(articleTag).getTitle();
        }
        return tag;
    }

    public void setArticleTag(String articleTag) {
        this.articleTag = articleTag;
    }

    public String getPublishDate() {
        String modifiedPublishDate = null;
        SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat format2 = new SimpleDateFormat("dd-MMM-yyyy");
        if(null != publishDate){
            try {
                Date convertedEndDate = format1.parse(OffsetDateTime.parse(publishDate).toLocalDate().toString());
                modifiedPublishDate = format2.format(convertedEndDate).replace("-", " ");
            } catch (ParseException e) {
            }
        }
        return modifiedPublishDate;
    }

    public void setPublishDate(String publishDate) {
        this.publishDate = publishDate;
    }

    public String getHashTagList() {
        return hashTagList;
    }

    public void setHashTagList(String hashTagList) {
        this.hashTagList = hashTagList;
    }

    public String getArticleReadTime() {
        return articleReadTime;
    }

    public void setArticleReadTime(String articleReadTime) {
        this.articleReadTime = articleReadTime;
    }

    public String getShowHashTag() {
        return showHashTag;
    }

    public void setShowHashTag(String showHashTag) {
        this.showHashTag = showHashTag;
    }

    public String getShowArticleTag() {
        return showArticleTag;
    }

    public void setShowArticleTag(String showArticleTag) {
        this.showArticleTag = showArticleTag;
    }
}
