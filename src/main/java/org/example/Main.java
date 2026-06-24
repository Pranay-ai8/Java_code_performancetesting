package org.example;

import org.apache.jmeter.control.LoopController;
import org.apache.jmeter.engine.StandardJMeterEngine;
import org.apache.jmeter.protocol.http.control.CookieManager;
import org.apache.jmeter.protocol.http.control.Header;
import org.apache.jmeter.protocol.http.control.HeaderManager;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;
import org.apache.jmeter.reporters.ResultCollector;
import org.apache.jmeter.reporters.Summariser;
import org.apache.jmeter.samplers.SampleSaveConfiguration;
import org.apache.jmeter.testelement.TestPlan;
import org.apache.jmeter.threads.ThreadGroup;
import org.apache.jmeter.util.JMeterUtils;
import org.apache.jorphan.collections.HashTree;
import org.apache.jorphan.collections.ListedHashTree;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    private static final int USERS = 50;
    private static final int LOOP_COUNT = 1;
    private static final int RAMP_UP_SECONDS = 1;

    private static final String DOMAIN = "petstore.octoperf.com";
    private static final String PROTOCOL = "https";

    private static final String DEFAULT_RESULT_FILE =
            "C:\\Users\\Pranay\\pranay_results.jtl";

    public static void main(String[] args) {

        String resultFile =
                args.length > 0 && !args[0].isBlank()
                        ? args[0]
                        : DEFAULT_RESULT_FILE;

        initJMeter();

        StandardJMeterEngine engine = new StandardJMeterEngine();

        HashTree testPlanTree = new ListedHashTree();

        TestPlan testPlan = new TestPlan("PetStore Login Load Test");
        testPlan.setFunctionalMode(false);
        testPlan.setSerialized(false);

        testPlanTree.add(testPlan);

        // Cookie Manager
        CookieManager cookieManager = new CookieManager();
        testPlanTree.add(testPlan, cookieManager);

        // Thread Group
        ThreadGroup threadGroup = buildThreadGroup();
        HashTree threadGroupTree =
                testPlanTree.add(testPlan, threadGroup);

        // Login Request
        HTTPSamplerProxy loginSampler = buildLoginSampler();
        HashTree loginTree = threadGroupTree.add(loginSampler);

        loginTree.add(buildLoginHeaders());

        // Result Collector
        testPlanTree.add(
                testPlan,
                buildResultCollector(resultFile)
        );

        engine.configure(testPlanTree);

        System.out.println("Starting load test...");
        engine.run();
        System.out.println("Load test completed.");
    }

    private static void initJMeter() {

        JMeterUtils.setJMeterHome(System.getProperty("user.dir"));

        JMeterUtils.loadJMeterProperties(
                Paths.get(
                        "src",
                        "main",
                        "resources",
                        "jmeter.properties"
                ).toString()
        );

        JMeterUtils.initLocale();
    }

    private static ThreadGroup buildThreadGroup() {

        LoopController loopController = new LoopController();
        loopController.setLoops(LOOP_COUNT);
        loopController.setContinueForever(false);
        loopController.initialize();

        ThreadGroup threadGroup = new ThreadGroup();

        threadGroup.setName("Thread Group");
        threadGroup.setNumThreads(USERS);
        threadGroup.setRampUp(RAMP_UP_SECONDS);

        threadGroup.setSamplerController(loopController);

        threadGroup.setProperty(
                "ThreadGroup.same_user_on_next_iteration",
                true
        );

        threadGroup.setProperty(
                "ThreadGroup.on_sample_error",
                "continue"
        );

        return threadGroup;
    }

    private static HTTPSamplerProxy buildLoginSampler() {

        HTTPSamplerProxy sampler = new HTTPSamplerProxy();

        sampler.setName("PetStore Login");

        sampler.setDomain(DOMAIN);
        sampler.setPort(443);
        sampler.setProtocol(PROTOCOL);

        sampler.setPath("/actions/Account.action");

        sampler.setMethod("POST");

        sampler.setFollowRedirects(true);
        sampler.setUseKeepAlive(true);

        sampler.addArgument("username", "Pranay123");
        sampler.addArgument("password", "Pranay123");
        sampler.addArgument("signon", "Login");

        // Values copied from curl
        sampler.addArgument(
                "_sourcePage",
                "P5qjqvE_1C5BvIVrfLsqYiog3li28FMao12deS1ySX1N_ZMVqpV-wj440AoQDX2tZlkk0xRFFVHX2OgPTQ_9ZbLKALZkyBiLxEYf2phl3i8="
        );

        sampler.addArgument(
                "__fp",
                "Yv80acSZbZpCGOM6PjRWihx7P3A6B8huf5VPDk3T9xmarTSncxNwnkPo6AquqRb7"
        );

        return sampler;
    }

    private static HeaderManager buildLoginHeaders() {

        HeaderManager headers = new HeaderManager();

        headers.add(new Header(
                "Content-Type",
                "application/x-www-form-urlencoded"
        ));

        headers.add(new Header(
                "Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
        ));

        headers.add(new Header(
                "Accept-Language",
                "en-IN,en-US;q=0.9,en;q=0.8"
        ));

        headers.add(new Header(
                "Origin",
                "https://petstore.octoperf.com"
        ));

        headers.add(new Header(
                "Referer",
                "https://petstore.octoperf.com/actions/Account.action?signonForm="
        ));

        headers.add(new Header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/149.0.0.0 Safari/537.36"
        ));

        return headers;
    }

    private static ResultCollector buildResultCollector(
            String resultFile) {

        SampleSaveConfiguration saveConfig =
                new SampleSaveConfiguration();

        saveConfig.setTime(true);
        saveConfig.setLatency(true);
        saveConfig.setTimestamp(true);
        saveConfig.setSuccess(true);
        saveConfig.setLabel(true);
        saveConfig.setCode(true);
        saveConfig.setMessage(true);
        saveConfig.setThreadName(true);
        saveConfig.setBytes(true);
        saveConfig.setThreadCounts(true);
        saveConfig.setSampleCount(true);
        saveConfig.setHostname(true);

        Summariser summariser =
                new Summariser("summary");

        ResultCollector collector =
                new ResultCollector(summariser);

        collector.setSaveConfig(saveConfig);

        collector.setFilename(
                Path.of(resultFile).toString()
        );

        return collector;
    }
}