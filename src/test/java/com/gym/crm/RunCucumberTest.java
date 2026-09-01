package com.gym.crm;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber") // Forces JUnit 5 to run Cucumber
@SelectClasspathResource("features") // Scans for .feature files in src/test/resources/features
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "com.gym.crm") // Glue path for step definitions
public class RunCucumberTest {
    // Left blank. Acts strictly as the entry-point runner for the JUnit 5 suite.
}