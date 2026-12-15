package utils;

import models.EmailData;

public class TestDataReader {

    private static final String TEST_DATA_PATH =
            JsonUtils.RESOURCES_PATH + "testData/";

    private static final String EMAIL_DATA_FILE_PATH =
            TEST_DATA_PATH + "emailData.json";

    public static EmailData getEmailData() {
        return JsonUtils.deserializeJson(
                EMAIL_DATA_FILE_PATH,
                EmailData.class
        );
    }
}
