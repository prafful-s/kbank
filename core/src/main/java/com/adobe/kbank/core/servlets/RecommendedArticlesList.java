package com.adobe.kbank.core.servlets;

import com.adobe.kbank.core.services.QueryComponent;
import com.google.gson.JsonArray;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = {Servlet.class})
@SlingServletResourceTypes(
        resourceTypes = "kbank/components/recommendedarticleslist",
        methods = HttpConstants.METHOD_GET
)
public class RecommendedArticlesList extends SlingSafeMethodsServlet {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Reference
    QueryComponent queryComponent;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) throws IOException {
        String parentPath = req.getParameter("parentPath");
        String tag = req.getParameter("tag");
        String max = req.getParameter("max");
        JsonArray responseJson = queryComponent.getRecommendedArticlesList(parentPath, max, tag);
        resp.setContentType("application/json");
        resp.getWriter().write(responseJson.toString());
    }
}
