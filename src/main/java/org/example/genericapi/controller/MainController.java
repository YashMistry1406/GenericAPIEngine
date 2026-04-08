package org.example.genericapi.controller;


import org.example.genericapi.enums.Status;
import org.example.genericapi.model.ExecutionContext;
import org.example.genericapi.model.ApiConfig;
import org.example.genericapi.model.TeamConfig;
import org.example.genericapi.service.APIExecutor;
import org.example.genericapi.service.APIExecutorWithContext;
import org.example.genericapi.service.ReadJSON;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/apiengine")
@RestController
public class MainController {


    private final APIExecutorWithContext apiExecutorWithContext;

    public MainController(APIExecutorWithContext executor) {
        this.apiExecutorWithContext = executor;
    }

    @PostMapping("/api/v1/{teamName}")
    public String runWorkflow(@PathVariable String teamName) throws Exception {
        String requestId = UUID.randomUUID().toString();

        ReadJSON reader = new ReadJSON();
        reader.loadSpecificConfig(teamName);
        TeamConfig teamConfig = reader.getTeamConfig(teamName);

        apiExecutorWithContext.executeWorkFlow(requestId, teamConfig.getId(), teamConfig, Status.PENDING);

        return "Workflow executed with Request ID: " + requestId;
    }

    @GetMapping("/api/v1/allrequest")
    public void fetchAllRequest(){
        apiExecutorWithContext.fetchAllRequest();
    }

}