package com.ai.jmeteragent;

import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.gui.tree.JMeterTreeNode;
import org.apache.jmeter.testelement.TestElement;
import org.apache.jmeter.testelement.TestPlan;
import org.apache.jmeter.control.LoopController;
import org.apache.jmeter.threads.ThreadGroup;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;
import org.apache.jmeter.control.Controller;
import org.apache.jmeter.timers.Timer;
import org.apache.jmeter.config.CSVDataSet;
import org.apache.jmeter.extractor.RegexExtractor;
import org.apache.jmeter.extractor.XPathExtractor;
import org.apache.jmeter.assertions.Assertion;
import org.apache.jmeter.config.ConfigTestElement;
import org.apache.jmeter.visualizers.Visualizer;
import org.apache.jmeter.testelement.AbstractTestElement;
import org.apache.jmeter.config.Arguments;
import org.apache.jmeter.protocol.http.util.HTTPArgument;

import java.util.List;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Test Plan Analyzer - Reads and analyzes current JMeter test plan
 * Provides detailed analysis of test plan structure and elements
 */
public class TestPlanAnalyzer {
    
    private GuiPackage guiPackage;
    
    public TestPlanAnalyzer() {
        this.guiPackage = GuiPackage.getInstance();
    }
    
    /**
     * Get the current test plan from JMeter
     */
    public TestPlan getCurrentTestPlan() {
        try {
            if (guiPackage != null) {
                // Get test plan from the tree model
                Object rootObj = guiPackage.getTreeModel().getRoot();
                if (rootObj instanceof JMeterTreeNode) {
                    JMeterTreeNode root = (JMeterTreeNode) rootObj;
                    TestElement element = root.getTestElement();
                    if (element instanceof TestPlan) {
                        return (TestPlan) element;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting current test plan: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all HTTP samplers from the current test plan
     */
    public List<HTTPSamplerProxy> getHttpSamplers() {
        List<HTTPSamplerProxy> samplers = new ArrayList<>();
        try {
            TestPlan testPlan = getCurrentTestPlan();
            if (testPlan != null) {
                samplers = traverseTestPlanForSamplers(testPlan);
            }
        } catch (Exception e) {
            System.err.println("Error getting HTTP samplers: " + e.getMessage());
        }
        return samplers;
    }
    
    /**
     * Traverse test plan to find HTTP samplers
     */
    private List<HTTPSamplerProxy> traverseTestPlanForSamplers(TestPlan testPlan) {
        List<HTTPSamplerProxy> samplers = new ArrayList<>();
        try {
            // Get the test plan tree node
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForSamplers(testPlanNode, samplers);
            }
        } catch (Exception e) {
            System.err.println("Error traversing test plan: " + e.getMessage());
        }
        return samplers;
    }
    
    /**
     * Recursively traverse nodes to find HTTP samplers
     */
    private void traverseNodeForSamplers(JMeterTreeNode node, List<HTTPSamplerProxy> samplers) {
        try {
            if (node != null) {
                TestElement element = node.getTestElement();
                if (element instanceof HTTPSamplerProxy) {
                    samplers.add((HTTPSamplerProxy) element);
                }
                
                // Traverse children
                Enumeration<?> children = node.children();
                while (children.hasMoreElements()) {
                    Object child = children.nextElement();
                    if (child instanceof JMeterTreeNode) {
                        traverseNodeForSamplers((JMeterTreeNode) child, samplers);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error traversing node: " + e.getMessage());
        }
    }
    
    /**
     * Get all thread groups from the test plan
     */
    public List<ThreadGroup> getThreadGroups() {
        List<ThreadGroup> threadGroups = new ArrayList<>();
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForThreadGroups(testPlanNode, threadGroups);
            }
        } catch (Exception e) {
            System.err.println("Error getting thread groups: " + e.getMessage());
        }
        return threadGroups;
    }
    
    /**
     * Recursively traverse nodes to find thread groups
     */
    private void traverseNodeForThreadGroups(JMeterTreeNode node, List<ThreadGroup> threadGroups) {
        try {
            if (node != null) {
                TestElement element = node.getTestElement();
                if (element instanceof ThreadGroup) {
                    threadGroups.add((ThreadGroup) element);
                }
                
                // Traverse children
                Enumeration<?> children = node.children();
                while (children.hasMoreElements()) {
                    Object child = children.nextElement();
                    if (child instanceof JMeterTreeNode) {
                        traverseNodeForThreadGroups((JMeterTreeNode) child, threadGroups);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error traversing node for thread groups: " + e.getMessage());
        }
    }
    
    /**
     * Get all CSV data sets from the test plan
     */
    public List<CSVDataSet> getCsvDataSets() {
        List<CSVDataSet> csvDataSets = new ArrayList<>();
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForCsvDataSets(testPlanNode, csvDataSets);
            }
        } catch (Exception e) {
            System.err.println("Error getting CSV data sets: " + e.getMessage());
        }
        return csvDataSets;
    }
    
    /**
     * Recursively traverse nodes to find CSV data sets
     */
    private void traverseNodeForCsvDataSets(JMeterTreeNode node, List<CSVDataSet> csvDataSets) {
        try {
            if (node != null) {
                TestElement element = node.getTestElement();
                if (element instanceof CSVDataSet) {
                    csvDataSets.add((CSVDataSet) element);
                }
                
                // Traverse children
                Enumeration<?> children = node.children();
                while (children.hasMoreElements()) {
                    Object child = children.nextElement();
                    if (child instanceof JMeterTreeNode) {
                        traverseNodeForCsvDataSets((JMeterTreeNode) child, csvDataSets);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error traversing node for CSV data sets: " + e.getMessage());
        }
    }
    
    /**
     * Get all regex extractors from the test plan
     */
    public List<RegexExtractor> getRegexExtractors() {
        List<RegexExtractor> regexExtractors = new ArrayList<>();
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForRegexExtractors(testPlanNode, regexExtractors);
            }
        } catch (Exception e) {
            System.err.println("Error getting regex extractors: " + e.getMessage());
        }
        return regexExtractors;
    }

    /**
     * Get all assertions from the test plan
     */
    public List<Assertion> getAssertions() {
        List<Assertion> assertions = new ArrayList<>();
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForAssertions(testPlanNode, assertions);
            }
        } catch (Exception e) {
            System.err.println("Error getting assertions: " + e.getMessage());
        }
        return assertions;
    }

    /**
     * Recursively traverse nodes to find assertions
     */
    private void traverseNodeForAssertions(JMeterTreeNode node, List<Assertion> assertions) {
        try {
            if (node != null) {
                TestElement element = node.getTestElement();
                if (element instanceof Assertion) {
                    assertions.add((Assertion) element);
                }

                Enumeration<?> children = node.children();
                while (children.hasMoreElements()) {
                    Object child = children.nextElement();
                    if (child instanceof JMeterTreeNode) {
                        traverseNodeForAssertions((JMeterTreeNode) child, assertions);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error traversing node for assertions: " + e.getMessage());
        }
    }
    
    /**
     * Recursively traverse nodes to find regex extractors
     */
    private void traverseNodeForRegexExtractors(JMeterTreeNode node, List<RegexExtractor> regexExtractors) {
        try {
            if (node != null) {
                TestElement element = node.getTestElement();
                if (element instanceof RegexExtractor) {
                    regexExtractors.add((RegexExtractor) element);
                }
                
                // Traverse children
                Enumeration<?> children = node.children();
                while (children.hasMoreElements()) {
                    Object child = children.nextElement();
                    if (child instanceof JMeterTreeNode) {
                        traverseNodeForRegexExtractors((JMeterTreeNode) child, regexExtractors);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error traversing node for regex extractors: " + e.getMessage());
        }
    }
    
    /**
     * Analyze test plan for potential issues
     */
    public String analyzeTestPlanIssues() {
        StringBuilder issues = new StringBuilder();
        
        try {
            // Check for missing thread groups
            List<ThreadGroup> threadGroups = getThreadGroups();
            if (threadGroups.isEmpty()) {
                issues.append("⚠️ No Thread Groups found in test plan\n");
            }
            
            // Check for HTTP samplers without assertions
            List<HTTPSamplerProxy> samplers = getHttpSamplers();
            for (HTTPSamplerProxy sampler : samplers) {
                if (!hasAssertions(sampler)) {
                    issues.append("⚠️ HTTP Sampler '").append(sampler.getName())
                          .append("' has no assertions\n");
                }
            }
            
            // Check for hardcoded values
            for (HTTPSamplerProxy sampler : samplers) {
                String path = sampler.getPath();
                if (path != null && containsHardcodedValues(path)) {
                    issues.append("⚠️ Hardcoded values detected in '").append(sampler.getName())
                          .append("': ").append(path).append("\n");
                }
            }
            
            // Check for missing CSV data sets when parameterization is needed
            List<CSVDataSet> csvDataSets = getCsvDataSets();
            if (csvDataSets.isEmpty() && hasParameterizationNeeds(samplers)) {
                issues.append("💡 Consider adding CSV Data Set Config for parameterization\n");
            }
            
        } catch (Exception e) {
            issues.append("❌ Error analyzing test plan: ").append(e.getMessage()).append("\n");
        }
        
        return issues.toString();
    }
    
    /**
     * Check if a sampler has assertions
     */
    private boolean hasAssertions(HTTPSamplerProxy sampler) {
        // This would need to traverse the sampler's children to find assertions
        // For now, return false as a placeholder
        return false;
    }
    
    /**
     * Check if a path contains hardcoded values
     */
    private boolean containsHardcodedValues(String path) {
        if (path == null) return false;
        
        // Check for common hardcoded patterns
        Pattern hardcodedPattern = Pattern.compile(".*\\d+.*|.*=.*|.*user.*|.*id.*|.*token.*");
        return hardcodedPattern.matcher(path.toLowerCase()).matches();
    }
    
    /**
     * Check if samplers need parameterization
     */
    private boolean hasParameterizationNeeds(List<HTTPSamplerProxy> samplers) {
        for (HTTPSamplerProxy sampler : samplers) {
            String path = sampler.getPath();
            if (path != null && containsHardcodedValues(path)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get test plan statistics
     */
    public String getTestPlanStatistics() {
        StringBuilder stats = new StringBuilder();
        
        try {
            List<ThreadGroup> threadGroups = getThreadGroups();
            List<HTTPSamplerProxy> samplers = getHttpSamplers();
            List<CSVDataSet> csvDataSets = getCsvDataSets();
            List<RegexExtractor> regexExtractors = getRegexExtractors();
            
            stats.append("📊 Test Plan Statistics\n");
            stats.append("=" .repeat(30) + "\n");
            stats.append("Thread Groups: ").append(threadGroups.size()).append("\n");
            stats.append("HTTP Samplers: ").append(samplers.size()).append("\n");
            stats.append("CSV Data Sets: ").append(csvDataSets.size()).append("\n");
            stats.append("Regex Extractors: ").append(regexExtractors.size()).append("\n");
            
        } catch (Exception e) {
            stats.append("❌ Error getting statistics: ").append(e.getMessage()).append("\n");
        }
        
        return stats.toString();
    }

    /**
     * Build a readable summary of the current test plan including
     * Thread Groups, Samplers, Controllers, Timers, Assertions,
     * Config Elements, and Listeners.
     */
    public String buildReadableSummary() {
        StringBuilder summary = new StringBuilder();
        try {
            JMeterTreeNode root = (JMeterTreeNode) guiPackage.getTreeModel().getRoot();
            if (root == null) {
                return "❌ No test plan loaded";
            }

            summary.append("🗂 Test Plan Summary\n");
            summary.append("".repeat(0));

            List<ThreadGroup> threadGroups = new ArrayList<>();
            List<HTTPSamplerProxy> httpSamplers = new ArrayList<>();
            List<Controller> controllers = new ArrayList<>();
            List<Timer> timers = new ArrayList<>();
            List<Assertion> assertions = new ArrayList<>();
            List<ConfigTestElement> configs = new ArrayList<>();
            List<Visualizer> listeners = new ArrayList<>();

            traverseAll(root, threadGroups, httpSamplers, controllers, timers, assertions, configs, listeners);

            // Thread Groups
            summary.append("\nThread Groups (" + threadGroups.size() + ")\n");
            for (ThreadGroup tg : threadGroups) {
                LoopController lc = tg.getSamplerController() instanceof LoopController ? (LoopController) tg.getSamplerController() : null;
                summary.append("- " + tg.getName() + " | threads=" + tg.getNumThreads() + ", rampUp=" + tg.getRampUp() + (lc != null ? ", loops=" + lc.getLoops() : "") + "\n");
            }

            // Controllers
            summary.append("\nControllers (" + controllers.size() + ")\n");
            for (Controller c : controllers) {
                // Skip internal LoopController within Thread Groups from summary
                if (c instanceof LoopController) {
                    continue;
                }
                if (c instanceof TestElement) {
                    summary.append("- " + ((TestElement) c).getName() + "\n");
                }
            }

            // Samplers
            summary.append("\nHTTP Samplers (" + httpSamplers.size() + ")\n");
            for (HTTPSamplerProxy s : httpSamplers) {
                summary.append("- " + s.getName() + " | " + s.getMethod() + " " + s.getDomain() + s.getPath() + "\n");
            }

            // Timers
            summary.append("\nTimers (" + timers.size() + ")\n");
            for (Timer t : timers) {
                if (t instanceof TestElement) {
                    summary.append("- " + ((TestElement) t).getName() + "\n");
                }
            }

            // Assertions
            summary.append("\nAssertions (" + assertions.size() + ")\n");
            for (Assertion a : assertions) {
                if (a instanceof TestElement) {
                    summary.append("- " + ((TestElement) a).getName() + "\n");
                }
            }

            // Config Elements
            summary.append("\nConfig Elements (" + configs.size() + ")\n");
            for (ConfigTestElement ce : configs) {
                summary.append("- " + ce.getName() + "\n");
            }

            // Listeners
            summary.append("\nListeners (" + listeners.size() + ")\n");
            for (Visualizer v : listeners) {
                if (v instanceof TestElement) {
                    summary.append("- " + ((TestElement) v).getName() + "\n");
                }
            }

            return summary.toString();
        } catch (Exception e) {
            return "❌ Error building summary: " + e.getMessage();
        }
    }

    private void traverseAll(JMeterTreeNode node,
                             List<ThreadGroup> threadGroups,
                             List<HTTPSamplerProxy> httpSamplers,
                             List<Controller> controllers,
                             List<Timer> timers,
                             List<Assertion> assertions,
                             List<ConfigTestElement> configs,
                             List<Visualizer> listeners) {
        try {
            TestElement element = node.getTestElement();
            if (element != null) {
                if (element instanceof ThreadGroup) {
                    threadGroups.add((ThreadGroup) element);
                }
                if (element instanceof HTTPSamplerProxy) {
                    httpSamplers.add((HTTPSamplerProxy) element);
                }
                if (element instanceof Controller) {
                    controllers.add((Controller) element);
                }
                if (element instanceof Timer) {
                    timers.add((Timer) element);
                }
                if (element instanceof Assertion) {
                    assertions.add((Assertion) element);
                }
                if (element instanceof ConfigTestElement) {
                    configs.add((ConfigTestElement) element);
                }
                if (element instanceof Visualizer) {
                    listeners.add((Visualizer) element);
                }
            }
            for (int i = 0; i < node.getChildCount(); i++) {
                Object childObj = node.getChildAt(i);
                if (childObj instanceof JMeterTreeNode) {
                    traverseAll((JMeterTreeNode) childObj, threadGroups, httpSamplers, controllers, timers, assertions, configs, listeners);
                }
            }
        } catch (Exception ignored) {
        }
    }










    // === New: Find dynamic values by comparing two recorded thread groups ===
    public String findDynamicValuesByComparingThreadGroups() {
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (!(rootObj instanceof JMeterTreeNode)) {
                return "❌ No test plan loaded.";
            }
            JMeterTreeNode root = (JMeterTreeNode) rootObj;

            List<ThreadGroup> tgs = getThreadGroups();
            if (tgs.size() < 2) {
                return "ℹ️ Record the same user flow twice under two Thread Groups to detect correlation candidates.";
            }

            ThreadGroup tg1 = tgs.get(0);
            ThreadGroup tg2 = tgs.get(1);

            JMeterTreeNode tg1Node = findNodeForElement(root, tg1);
            JMeterTreeNode tg2Node = findNodeForElement(root, tg2);
            if (tg1Node == null || tg2Node == null) {
                return "❌ Could not locate Thread Group nodes for comparison.";
            }

            List<HTTPSamplerProxy> s1 = collectSamplersUnderNode(tg1Node);
            List<HTTPSamplerProxy> s2 = collectSamplersUnderNode(tg2Node);
            if (s1.isEmpty() || s2.isEmpty()) {
                return "ℹ️ One of the Thread Groups has no HTTP samplers to compare.";
            }

            StringBuilder out = new StringBuilder();
            out.append("🔗 Correlation Candidates (TG1 vs TG2)\n");
            out.append("".repeat(0));
            out.append(compareSamplers(s1, s2));

            return out.toString();
        } catch (Exception e) {
            return "❌ Correlation analysis error: " + e.getMessage();
        }
    }

    // === New helpers ===
    private JMeterTreeNode findNodeForElement(JMeterTreeNode node, TestElement target) {
        try {
            if (node.getTestElement() == target) {
                return node;
            }
            for (int i = 0; i < node.getChildCount(); i++) {
                Object child = node.getChildAt(i);
                if (child instanceof JMeterTreeNode) {
                    JMeterTreeNode found = findNodeForElement((JMeterTreeNode) child, target);
                    if (found != null) return found;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    private List<HTTPSamplerProxy> collectSamplersUnderNode(JMeterTreeNode node) {
        List<HTTPSamplerProxy> samplers = new ArrayList<>();
        try {
            // depth-first traversal
            TestElement el = node.getTestElement();
            if (el instanceof HTTPSamplerProxy) {
                samplers.add((HTTPSamplerProxy) el);
            }
            for (int i = 0; i < node.getChildCount(); i++) {
                Object child = node.getChildAt(i);
                if (child instanceof JMeterTreeNode) {
                    samplers.addAll(collectSamplersUnderNode((JMeterTreeNode) child));
                }
            }
        } catch (Exception ignored) {}
        return samplers;
    }

    private String compareSamplers(List<HTTPSamplerProxy> s1, List<HTTPSamplerProxy> s2) {
        int count = Math.min(s1.size(), s2.size());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            HTTPSamplerProxy a = s1.get(i);
            HTTPSamplerProxy b = s2.get(i);

            String aName = a.getName();
            String bName = b.getName();
            String title = (aName != null ? aName : ("#" + (i + 1)));

            // Extract unified param maps (path segments, query, body form)
            java.util.Map<String, String> pa = extractSamplerParams(a);
            java.util.Map<String, String> pb = extractSamplerParams(b);

            java.util.List<String> diffs = diffParams(pa, pb);
            if (!diffs.isEmpty()) {
                sb.append("- ").append(title).append(":\n");
                for (String k : diffs) {
                    String va = pa.get(k);
                    String vb = pb.get(k);
                    boolean dynamicLikely = looksDynamic(va) || looksDynamic(vb);
                    sb.append("   • ").append(k).append(": '").append(va).append("' vs '").append(vb).append("'")
                      .append(dynamicLikely ? "  ➜ candidate for correlation\n" : "\n");
                }
            }
        }
        if (sb.length() == 0) {
            sb.append("No differing values found in aligned sampler sequence.\n");
            sb.append("Tips: Ensure both recordings follow the same steps and order.\n");
        }
        return sb.toString();
    }

    private java.util.Map<String, String> extractSamplerParams(HTTPSamplerProxy s) {
        java.util.Map<String, String> map = new java.util.LinkedHashMap<>();

        // Method, domain, path
        safePut(map, "method", s.getMethod());
        safePut(map, "domain", s.getDomain());
        safePut(map, "path", s.getPath());

        // Query params from path
        String path = s.getPath();
        map.putAll(parseQueryParams(path));

        // Body form params (for POST/PUT with form data)
        try {
            org.apache.jmeter.config.Arguments args = s.getArguments();
            if (args != null) {
                for (int i = 0; i < args.getArgumentCount(); i++) {
                    Object obj = args.getArgument(i);
                    if (obj instanceof org.apache.jmeter.protocol.http.util.HTTPArgument) {
                        org.apache.jmeter.protocol.http.util.HTTPArgument ha = (org.apache.jmeter.protocol.http.util.HTTPArgument) obj;
                        String name = ha.getName();
                        String value = ha.getValue();
                        if (name != null) {
                            map.put("body:" + name, value != null ? value : "");
                        }
                    } else if (obj instanceof org.apache.jmeter.config.Argument) {
                        org.apache.jmeter.config.Argument ar = (org.apache.jmeter.config.Argument) obj;
                        String name = ar.getName();
                        String value = ar.getValue();
                        if (name != null) {
                            map.put("body:" + name, value != null ? value : "");
                        }
                    }
                }

                // Attempt to parse raw body (e.g., JSON) when present
                try {
                    boolean isRaw = s.getPostBodyRaw();
                    if (isRaw) {
                        StringBuilder rawBody = new StringBuilder();
                        for (int i = 0; i < args.getArgumentCount(); i++) {
                            Object obj = args.getArgument(i);
                            if (obj instanceof org.apache.jmeter.protocol.http.util.HTTPArgument) {
                                org.apache.jmeter.protocol.http.util.HTTPArgument ha = (org.apache.jmeter.protocol.http.util.HTTPArgument) obj;
                                String name = ha.getName();
                                if (name == null || name.isEmpty()) {
                                    String value = ha.getValue();
                                    if (value != null) rawBody.append(value);
                                }
                            } else if (obj instanceof org.apache.jmeter.config.Argument) {
                                org.apache.jmeter.config.Argument ar = (org.apache.jmeter.config.Argument) obj;
                                String name = ar.getName();
                                if (name == null || name.isEmpty()) {
                                    String value = ar.getValue();
                                    if (value != null) rawBody.append(value);
                                }
                            }
                        }
                        String bodyStr = rawBody.toString();
                        if (!bodyStr.isEmpty()) {
                            java.util.regex.Pattern p = java.util.regex.Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"|\\\"([^\\\"]+)\\\"\\s*:\\s*(\\d+)|\\\"([^\\\"]+)\\\"\\s*:\\s*true|\\\"([^\\\"]+)\\\"\\s*:\\s*false");
                            java.util.regex.Matcher m = p.matcher(bodyStr);
                            while (m.find()) {
                                String k = null;
                                String v = null;
                                if (m.group(1) != null) { k = m.group(1); v = m.group(2); }
                                else if (m.group(3) != null) { k = m.group(3); v = m.group(4); }
                                else if (m.group(5) != null) { k = m.group(5); v = "true"; }
                                else if (m.group(6) != null) { k = m.group(6); v = "false"; }
                                if (k != null) {
                                    map.put("json:" + k, v != null ? v : "");
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}

        // Path dynamic segment hints (split by '/')
        try {
            if (path != null) {
                String[] segs = path.split("/");
                for (int i = 0; i < segs.length; i++) {
                    String seg = segs[i];
                    if (!seg.isEmpty() && !seg.contains("?")) {
                        map.put("path_seg_" + i, seg);
                    }
                }
            }
        } catch (Throwable ignored) {}

        return map;
    }

    private java.util.Map<String, String> parseQueryParams(String path) {
        java.util.Map<String, String> params = new java.util.LinkedHashMap<>();
        if (path == null) return params;
        int qi = path.indexOf('?');
        if (qi < 0) return params;
        String qs = path.substring(qi + 1);
        for (String pair : qs.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String k = pair.substring(0, eq);
                String v = pair.substring(eq + 1);
                params.put("query:" + k, v);
            } else {
                params.put("query:" + pair, "");
            }
        }
        return params;
    }

    private java.util.List<String> diffParams(java.util.Map<String, String> a, java.util.Map<String, String> b) {
        java.util.Set<String> keys = new java.util.LinkedHashSet<>();
        keys.addAll(a.keySet());
        keys.addAll(b.keySet());
        java.util.List<String> diffs = new java.util.ArrayList<>();
        for (String k : keys) {
            String va = a.getOrDefault(k, "");
            String vb = b.getOrDefault(k, "");
            if (!java.util.Objects.equals(va, vb)) {
                diffs.add(k);
            }
        }
        return diffs;
    }

    private boolean looksDynamic(String v) {
        if (v == null || v.isEmpty()) return false;
        String lower = v.toLowerCase();

        // Common dynamic patterns: GUID/UUID, numeric IDs, tokens, timestamps
        boolean guid = lower.matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
        boolean longNumber = v.matches("^\\d{6,}$"); // long numeric ID
        boolean tokenLike = lower.matches("^(bearer\\s+)?[a-z0-9\\-_]{20,}$");
        boolean base64ish = v.matches("^[A-Za-z0-9+/=]{16,}$");
        boolean isoDateTime = v.matches("^\\d{4}-\\d{2}-\\d{2}([ t]?)\\d{2}:\\d{2}:\\d{2}.*$");

        return guid || longNumber || tokenLike || base64ish || isoDateTime;
    }

    private void safePut(java.util.Map<String, String> map, String k, String v) {
        if (k != null) map.put(k, v != null ? v : "");
    }

    // ... existing code ...
}
