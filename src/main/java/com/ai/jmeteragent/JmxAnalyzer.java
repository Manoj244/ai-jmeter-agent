package com.ai.jmeteragent;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;

public class JmxAnalyzer {

    public static String analyze(String jmxContent) {
        if (jmxContent == null || jmxContent.trim().isEmpty()) {
            return "❌ Error: JMX content is null or empty. Please provide valid JMX content.";
        }
        
        StringBuilder report = new StringBuilder();
        try {
            // Parse JMX XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setValidating(false);
            
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream is = new ByteArrayInputStream(jmxContent.getBytes("UTF-8"));
            Document doc = builder.parse(is);

            NodeList httpSamplers = doc.getElementsByTagName("HTTPSamplerProxy");
            if (httpSamplers.getLength() == 0) {
                return "❌ No HTTP samplers found. Please check your script.";
            }

            report.append("✅ Found " + httpSamplers.getLength() + " HTTP samplers.\n");

            // Loop through samplers
            for (int i = 0; i < httpSamplers.getLength(); i++) {
                Element sampler = (Element) httpSamplers.item(i);
                if (sampler == null) continue;
                
                String name = sampler.getAttribute("testname");
                if (name == null || name.trim().isEmpty()) {
                    name = "Unnamed Sampler";
                }
                
                NodeList stringProps = sampler.getElementsByTagName("stringProp");
                String path = "";
                if (stringProps.getLength() > 0 && stringProps.item(0) != null) {
                    path = stringProps.item(0).getTextContent();
                }

                report.append("\n--- Sampler: " + name + " ---\n");
                if (path != null && (path.contains("=") || path.matches(".*\\d+.*"))) {
                    report.append("⚠️ Possible hardcoded values in path: " + path + "\n");
                    report.append("💡 Suggest parameterization using CSV DataSet.\n");
                }
            }

            // Send summary to AI for deeper insights
            String aiPrompt = "You are a JMeter expert. Analyze this summary and suggest improvements:\n" + report.toString();
            AiService aiService = AiService.getInstance();
            String aiResponse = aiService.getSuggestions(aiPrompt, false);

            return report.toString() + "\n\n🧠 AI Suggestions:\n" + aiResponse;

        } catch (Exception e) {
            return "❌ Error analyzing JMX: " + e.getMessage() + 
                   "\n\nPlease ensure:\n1. The content is valid JMX XML\n2. The file is not corrupted\n3. The XML is properly formatted";
        }
    }
}
