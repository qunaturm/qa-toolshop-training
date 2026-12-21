package qa.toolshop.backend;

import qa.toolshop.api.BaseApiTest;
import qa.toolshop.config.TestConfig;

public abstract class LocalApiTestBase extends BaseApiTest {

    @Override
    protected String apiBaseUrl() {
        return TestConfig.apiLocalUrl();
    }
}
