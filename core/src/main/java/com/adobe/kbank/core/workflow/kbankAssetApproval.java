package com.adobe.kbank.core.workflow;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.day.cq.commons.jcr.JcrConstants;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

@Component(service = WorkflowProcess.class, property = {
        "process.label = kbank Asset Approval Workflow"
})
public class kbankAssetApproval implements WorkflowProcess {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Reference
    ResourceResolverFactory resolverFactory;

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) {
        String payload = workItem.getWorkflowData().getPayload().toString();
        String processingArgs = metaDataMap.get("PROCESS_ARGS", String.class);
        try {
            ResourceResolver resolver = resolverFactory.getServiceResourceResolver(Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "read-write-service"));
            Resource resource = resolver.getResource(payload);
            Resource smartTagParent = resource.getChild(JcrConstants.JCR_CONTENT).getChild("metadata");
            for(Resource individualResource : smartTagParent.getChildren()){
                if(individualResource.getName().equalsIgnoreCase("predictedTags") && null != processingArgs)
                    for(Resource individualTagResource : individualResource.getChildren()){
                        if(processingArgs.contains(individualTagResource.getValueMap().get("name").toString())){
                            workItem.getWorkflowData().getMetaDataMap().put("specificTeamAssignment", Boolean.TRUE);
                        }
                    }
            }
        } catch (LoginException e) {
            log.error("Login Exception has occurred.");
        }
    }
}
