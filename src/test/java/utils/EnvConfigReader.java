
package utils;

import aquality.selenium.core.utilities.ISettingsFile;
import aquality.selenium.core.utilities.JsonSettingsFile;
import models.EnvConfig;

public class EnvConfigReader {

    private static final String ENVIRONMENT_PATH =
            JsonUtils.RESOURCES_PATH + "environment/";

    private static final ISettingsFile ENVIRONMENT_CONFIG =
            new JsonSettingsFile("env.json");

    private static EnvConfig cachedEnvConfig;

    public static EnvConfig getEnvData() {
        if (cachedEnvConfig == null) {
            String envConfigPath = "%s%s.json".formatted(
                    ENVIRONMENT_PATH,
                    getCurrentEnvironment()
            );

            cachedEnvConfig = JsonUtils.deserializeJson(
                    envConfigPath,
                    EnvConfig.class
            );
        }

        return cachedEnvConfig;
    }

    private static String getCurrentEnvironment() {
        return ENVIRONMENT_CONFIG.getValue("/env").toString();
    }
}
