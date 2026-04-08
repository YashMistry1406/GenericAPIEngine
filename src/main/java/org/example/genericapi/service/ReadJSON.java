package org.example.genericapi.service;

import org.example.genericapi.model.TeamConfig;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ReadJSON{

    private final Map<String, TeamConfig> registry = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private  final String configPath  = "/home/thermodynamics/Downloads/GenericAPI/src/main/java/org/example/genericapi/config/";

    public void loadConfigs(String configDirPath) throws Exception {
        File dir = new File(configDirPath);

        for (File file : dir.listFiles((d, name) -> name.endsWith(".json"))) {
            TeamConfig team = objectMapper.readValue(file, TeamConfig.class);
            registry.put(team.getId(), team);
        }
    }
    public void loadSpecificConfig(String teamName) throws Exception
    {
        File file = new File(configPath,teamName+".json");
        TeamConfig team = objectMapper.readValue(file,TeamConfig.class);
        registry.put(team.getId(),team);
    }


    public TeamConfig getTeamConfig(String teamId) {
        return registry.get(teamId);
    }
}