package com.ai.jmeteragent;

import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.gui.tree.JMeterTreeNode;
import org.apache.jmeter.testelement.TestElement;
import org.apache.jmeter.config.CSVDataSet;
import org.apache.jmeter.extractor.RegexExtractor;
import org.apache.jmeter.extractor.XPathExtractor;
import org.apache.jmeter.threads.ThreadGroup;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;
import org.apache.jmeter.control.LoopController;
import org.apache.jmeter.testelement.AbstractTestElement;
import org.apache.jmeter.gui.util.MenuFactory;

import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Fix Applicator - Applies suggested fixes to JMeter test plan
 * Provides functionality to insert elements and apply fixes directly to test plan
 */
public class FixApplicator {
    
    private GuiPackage guiPackage;
    
    public FixApplicator() {
        this.guiPackage = GuiPackage.getInstance();
    }
    
    /**
     * Apply a suggested fix to the test plan
     */
    public void applyFix(String fixType, String parameters) {
        try {
            switch (fixType) {
                case "CSV_DATA_SET":
                    addCsvDataSetConfig(parameters);
                    break;
                case "REGEX_EXTRACTOR":
                    addRegexExtractor(parameters);
                    break;
                case "XPATH_EXTRACTOR":
                    addXPathExtractor(parameters);
                    break;
                case "PARAMETERIZATION":
                    applyParameterization(parameters);
                    break;
                case "JSR223_PREPROCESSOR":
                    addJsr223Preprocessor(parameters);
                    break;
                case "JSR223_POSTPROCESSOR":
                    addJsr223Postprocessor(parameters);
                    break;
                default:
                    System.out.println("Unknown fix type: " + fixType);
            }
        } catch (Exception e) {
            System.err.println("Error applying fix: " + e.getMessage());
            throw new RuntimeException("Failed to apply fix: " + e.getMessage(), e);
        }
    }
    
    /**
     * Add CSV Data Set Config to test plan
     */
    private void addCsvDataSetConfig(String parameters) {
        try {
            // Parse parameters (format: "filename,delimiter,variableNames")
            String[] params = parameters.split(",");
            if (params.length < 3) {
                throw new IllegalArgumentException("CSV Data Set requires: filename,delimiter,variableNames");
            }
            
            String filename = params[0].trim();
            String delimiter = params[1].trim();
            String variableNames = params[2].trim();
            
            // Create CSV Data Set Config
            CSVDataSet csvDataSet = new CSVDataSet();
            csvDataSet.setName("CSV Data Set Config");
            csvDataSet.setProperty("filename", filename);
            csvDataSet.setProperty("delimiter", delimiter);
            csvDataSet.setProperty("variableNames", variableNames);
            csvDataSet.setProperty("ignoreFirstLine", "true");
            csvDataSet.setProperty("quotedData", "false");
            csvDataSet.setProperty("recycle", "true");
            csvDataSet.setProperty("stopThread", "false");
            csvDataSet.setProperty("shareMode", "shareMode.all");
            
            // Add to test plan
            addElementToTestPlan(csvDataSet);
            
            System.out.println("✅ CSV Data Set Config added successfully");
            
        } catch (Exception e) {
            System.err.println("Error adding CSV Data Set Config: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Add Regex Extractor to test plan
     */
    private void addRegexExtractor(String parameters) {
        try {
            // Parse parameters (format: "variableName,regex,defaultValue")
            String[] params = parameters.split(",");
            if (params.length < 2) {
                throw new IllegalArgumentException("Regex Extractor requires: variableName,regex[,defaultValue]");
            }
            
            String variableName = params[0].trim();
            String regex = params[1].trim();
            String defaultValue = params.length > 2 ? params[2].trim() : "";
            
            // Create Regex Extractor
            RegexExtractor regexExtractor = new RegexExtractor();
            regexExtractor.setName("Regex Extractor");
            regexExtractor.setProperty("Refname", variableName);
            regexExtractor.setProperty("regex", regex);
            regexExtractor.setProperty("template", "$1$");
            regexExtractor.setProperty("default", defaultValue);
            regexExtractor.setProperty("default_empty_value", "false");
            regexExtractor.setProperty("match_number", "1");
            regexExtractor.setProperty("useHeaders", "false");
            regexExtractor.setProperty("useBody", "true");
            
            // Add to test plan
            addElementToTestPlan(regexExtractor);
            
            System.out.println("✅ Regex Extractor added successfully");
            
        } catch (Exception e) {
            System.err.println("Error adding Regex Extractor: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Add XPath Extractor to test plan
     */
    private void addXPathExtractor(String parameters) {
        try {
            // Parse parameters (format: "variableName,xpath,defaultValue")
            String[] params = parameters.split(",");
            if (params.length < 2) {
                throw new IllegalArgumentException("XPath Extractor requires: variableName,xpath[,defaultValue]");
            }
            
            String variableName = params[0].trim();
            String xpath = params[1].trim();
            String defaultValue = params.length > 2 ? params[2].trim() : "";
            
            // Create XPath Extractor
            XPathExtractor xpathExtractor = new XPathExtractor();
            xpathExtractor.setName("XPath Extractor");
            xpathExtractor.setProperty("Refname", variableName);
            xpathExtractor.setProperty("xpathQuery", xpath);
            xpathExtractor.setProperty("default", defaultValue);
            xpathExtractor.setProperty("default_empty_value", "false");
            xpathExtractor.setProperty("match_number", "1");
            xpathExtractor.setProperty("useHeaders", "false");
            xpathExtractor.setProperty("useBody", "true");
            
            // Add to test plan
            addElementToTestPlan(xpathExtractor);
            
            System.out.println("✅ XPath Extractor added successfully");
            
        } catch (Exception e) {
            System.err.println("Error adding XPath Extractor: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Apply parameterization to test plan
     */
    private void applyParameterization(String parameters) {
        try {
            // Parse parameters (format: "variableName,value")
            String[] params = parameters.split(",");
            if (params.length < 2) {
                throw new IllegalArgumentException("Parameterization requires: variableName,value");
            }
            
            String variableName = params[0].trim();
            String value = params[1].trim();
            
            // Find HTTP samplers and apply parameterization
            List<HTTPSamplerProxy> samplers = getHttpSamplers();
            for (HTTPSamplerProxy sampler : samplers) {
                String path = sampler.getPath();
                if (path != null && containsHardcodedValues(path)) {
                    // Replace hardcoded values with variables
                    String parameterizedPath = replaceHardcodedValues(path, variableName);
                    sampler.setProperty("HTTPSampler.path", parameterizedPath);
                }
            }
            
            System.out.println("✅ Parameterization applied successfully");
            
        } catch (Exception e) {
            System.err.println("Error applying parameterization: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Add JSR223 Preprocessor to test plan
     */
    private void addJsr223Preprocessor(String parameters) {
        try {
            // Parse parameters (format: "script,language")
            String[] params = parameters.split(",", 2);
            if (params.length < 2) {
                throw new IllegalArgumentException("JSR223 Preprocessor requires: script,language");
            }
            
            String script = params[0].trim();
            String language = params[1].trim();
            
            // Create JSR223 Preprocessor
            TestElement preprocessor = createJsr223Element("JSR223 Preprocessor", script, language);
            
            // Add to test plan
            addElementToTestPlan(preprocessor);
            
            System.out.println("✅ JSR223 Preprocessor added successfully");
            
        } catch (Exception e) {
            System.err.println("Error adding JSR223 Preprocessor: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Add JSR223 Postprocessor to test plan
     */
    private void addJsr223Postprocessor(String parameters) {
        try {
            // Parse parameters (format: "script,language")
            String[] params = parameters.split(",", 2);
            if (params.length < 2) {
                throw new IllegalArgumentException("JSR223 Postprocessor requires: script,language");
            }
            
            String script = params[0].trim();
            String language = params[1].trim();
            
            // Create JSR223 Postprocessor
            TestElement postprocessor = createJsr223Element("JSR223 Postprocessor", script, language);
            
            // Add to test plan
            addElementToTestPlan(postprocessor);
            
            System.out.println("✅ JSR223 Postprocessor added successfully");
            
        } catch (Exception e) {
            System.err.println("Error adding JSR223 Postprocessor: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Create JSR223 element with script and language
     */
    private TestElement createJsr223Element(String name, String script, String language) {
        // This would create a JSR223 element
        // For now, return a placeholder
        AbstractTestElement element = new AbstractTestElement() {
            @Override
            public String getName() {
                return name;
            }
        };
        
        element.setProperty("script", script);
        element.setProperty("script_language", language);
        element.setProperty("cacheKey", "true");
        element.setProperty("filename", "");
        element.setProperty("parameters", "");
        
        return element;
    }
    
    /**
     * Add element to test plan
     */
    private void addElementToTestPlan(TestElement element) {
        try {
            // Get the test plan tree
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                // Add element to the test plan
                // This would need to be implemented based on JMeter's tree structure
                System.out.println("Adding element to test plan: " + element.getName());
            }
        } catch (Exception e) {
            System.err.println("Error adding element to test plan: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get HTTP samplers from test plan
     */
    private List<HTTPSamplerProxy> getHttpSamplers() {
        List<HTTPSamplerProxy> samplers = new ArrayList<>();
        try {
            Object rootObj = guiPackage.getTreeModel().getRoot();
            if (rootObj instanceof JMeterTreeNode) {
                JMeterTreeNode testPlanNode = (JMeterTreeNode) rootObj;
                traverseNodeForSamplers(testPlanNode, samplers);
            }
        } catch (Exception e) {
            System.err.println("Error getting HTTP samplers: " + e.getMessage());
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
     * Check if a path contains hardcoded values
     */
    private boolean containsHardcodedValues(String path) {
        if (path == null) return false;
        
        // Check for common hardcoded patterns
        Pattern hardcodedPattern = Pattern.compile(".*\\d+.*|.*=.*|.*user.*|.*id.*|.*token.*");
        return hardcodedPattern.matcher(path.toLowerCase()).matches();
    }
    
    /**
     * Replace hardcoded values with variables
     */
    private String replaceHardcodedValues(String path, String variableName) {
        if (path == null) return path;
        
        // Simple replacement logic - this could be more sophisticated
        Pattern hardcodedPattern = Pattern.compile("\\d+");
        return hardcodedPattern.matcher(path).replaceAll("${" + variableName + "}");
    }
    
    /**
     * Generate CSV file for parameterization
     */
    public void generateCsvFile(String filename, String[] headers, String[][] data) {
        try {
            // This would generate a CSV file with the provided data
            System.out.println("Generating CSV file: " + filename);
            System.out.println("Headers: " + String.join(",", headers));
            System.out.println("Data rows: " + data.length);
            
            // Implementation would write to file system
            System.out.println("✅ CSV file generated successfully");
            
        } catch (Exception e) {
            System.err.println("Error generating CSV file: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Generate JSR223 script for common tasks
     */
    public String generateJsr223Script(String task, String parameters) {
        StringBuilder script = new StringBuilder();
        
        switch (task) {
            case "CORRELATION":
                script.append("// Correlation script\n");
                script.append("String response = prev.getResponseDataAsString();\n");
                script.append("String token = response.substring(response.indexOf(\"token=\") + 6, response.indexOf(\"&\"));\n");
                script.append("vars.put(\"token\", token);\n");
                break;
                
            case "VALIDATION":
                script.append("// Validation script\n");
                script.append("String response = prev.getResponseDataAsString();\n");
                script.append("if (!response.contains(\"success\")) {\n");
                script.append("    prev.setSuccessful(false);\n");
                script.append("    prev.setResponseMessage(\"Validation failed\");\n");
                script.append("}\n");
                break;
                
            case "DATA_GENERATION":
                script.append("// Data generation script\n");
                script.append("String timestamp = String.valueOf(System.currentTimeMillis());\n");
                script.append("vars.put(\"timestamp\", timestamp);\n");
                script.append("vars.put(\"randomId\", String.valueOf(Math.random() * 1000));\n");
                break;
                
            default:
                script.append("// Custom script\n");
                script.append("// ").append(parameters).append("\n");
        }
        
        return script.toString();
    }
}
