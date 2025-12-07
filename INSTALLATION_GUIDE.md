# 🚀 AI JMeter Agent - Installation & Usage Guide

## 📋 **What You've Built**

You now have a **fully integrated AI-powered JMeter plugin** with advanced features:

### **✅ Core Features:**
- **🔍 Intelligent Test Plan Analysis** - AI-powered analysis of your JMeter test plans
- **⚡ One-Click Fix Application** - Apply AI suggestions directly to your test plan
- **🔒 Privacy Controls** - Choose between OpenAI API or local LLM (Ollama)
- **🛠️ Code Generation** - Generate JSR223 scripts and JMX snippets
- **📊 Real-time Monitoring** - Live analysis of test plan structure
- **🎨 Professional UI** - Modern, intuitive interface

### **✅ Advanced Capabilities:**
- **Parameterization Detection** - Identifies hardcoded values and suggests CSV Data Sets
- **Correlation Assistance** - Detects dynamic values and suggests Regex/XPath Extractors
- **Script Corrections** - Finds missing elements and invalid configurations
- **Code Generation** - Creates ready-to-insert JMX snippets and JSR223 scripts
- **Secure Configuration** - Encrypted API key storage and management

## 📦 **Generated Files**

Your build created **3 JAR files**:

1. **`ai-jmeter-agent-1.0.0.jar`** (49 KB) - Core plugin JAR
2. **`ai-jmeter-agent-plugin.jar`** (70 MB) - JMeter plugin with dependencies

## 🛠️ **Installation Steps**

### **Step 1: Install the Plugin in JMeter**

1. **Copy the plugin JAR to JMeter:**
   ```bash
   # Copy the main plugin JAR to JMeter's lib/ext directory
   copy "target\ai-jmeter-agent-1.0.0.jar" "C:\path\to\jmeter\lib\ext\"
   ```

2. **Restart JMeter** to load the plugin

3. **Verify Installation:**
   - Open JMeter
   - Look for **"Tools"** menu
   - You should see **"AI Assistant"** and **"AI Configuration"** menu items

### **Step 2: Configure the Plugin**

1. **Open Configuration:**
   - In JMeter: **Tools → AI Configuration**

2. **Set up API Keys:**
   - **OpenAI API Key**: Get from https://platform.openai.com/api-keys
   - **Local LLM Endpoint**: For Ollama (e.g., `http://localhost:11434/api/generate`)

3. **Choose Privacy Mode:**
   - **☁️ Cloud Mode**: Uses OpenAI API (data sent to OpenAI)
   - **🔒 Privacy Mode**: Uses local LLM (data stays on your machine)

4. **Test Connectivity:**
   - Click **"Test Connectivity"** to verify your configuration
   - Save configuration when ready

### **Step 3: Use the Plugin**

1. **Open AI Assistant:**
   - In JMeter: **Tools → AI Assistant**

2. **Analyze Your Test Plan:**
   - Create or open a test plan in JMeter
   - Click **"🔍 Analyze Test Plan"** in the AI Assistant
   - Review the analysis in the left panel

3. **Get AI Suggestions:**
   - AI suggestions will appear in the right panel
   - Review recommendations for parameterization, correlation, etc.

4. **Apply Fixes:**
   - Select fix type from dropdown (CSV_DATA_SET, REGEX_EXTRACTOR, etc.)
   - Enter parameters in the text field
   - Click **"⚡ Apply Fix"** to apply suggestions to your test plan

## 🎯 **Usage Examples**

### **Example 1: Parameterization**
1. **Problem**: Hardcoded values in URLs (e.g., `/api/users/123`)
2. **AI Suggestion**: "Add CSV Data Set Config for parameterization"
3. **Fix**: Select "CSV_DATA_SET" → Enter "users.csv,comma,userId" → Apply

### **Example 2: Correlation**
1. **Problem**: Dynamic tokens in responses
2. **AI Suggestion**: "Add Regex Extractor for token correlation"
3. **Fix**: Select "REGEX_EXTRACTOR" → Enter "token,<token>(.*?)</token>,default" → Apply

### **Example 3: Script Generation**
1. **Problem**: Need custom validation logic
2. **AI Suggestion**: "Generate JSR223 script for validation"
3. **Fix**: Select "JSR223_POSTPROCESSOR" → Enter script parameters → Apply

## 🔧 **Configuration Options**

### **OpenAI Configuration:**
- **API Key**: Your OpenAI API key
- **Model**: GPT-3.5-turbo (default)
- **Max Retries**: 3 (default)
- **Timeout**: 30 seconds (default)

### **Local LLM Configuration:**
- **Endpoint**: Ollama endpoint (default: `http://localhost:11434/api/generate`)
- **Model**: llama2 (default)
- **Privacy**: Data never leaves your machine

### **Advanced Settings:**
- **Retry Logic**: Exponential backoff for failed requests
- **Error Handling**: Comprehensive error messages and recovery
- **Security**: Encrypted storage of API keys

## 🚨 **Troubleshooting**

### **Plugin Not Appearing:**
1. Check JAR is in `lib/ext/` directory
2. Restart JMeter completely
3. Check JMeter logs for errors

### **API Connection Issues:**
1. Verify API key is correct
2. Check internet connection (for OpenAI)
3. Test connectivity in configuration dialog

### **Local LLM Issues:**
1. Ensure Ollama is running
2. Check endpoint URL is correct
3. Verify model is available

### **Compilation Issues:**
1. Ensure JDK 8+ is installed
2. Set JAVA_HOME environment variable
3. Check Maven dependencies

## 📚 **Advanced Features**

### **Test Plan Analysis:**
- **HTTP Sampler Detection**: Finds all HTTP requests
- **Hardcoded Value Detection**: Identifies values needing parameterization
- **Missing Element Detection**: Finds missing assertions, extractors
- **Configuration Analysis**: Reviews thread groups, timers, etc.

### **Fix Application:**
- **CSV Data Set Config**: Adds parameterization support
- **Regex Extractor**: Inserts correlation extractors
- **XPath Extractor**: Adds XPath-based correlation
- **JSR223 Scripts**: Generates custom pre/post processors
- **Parameterization**: Applies variable substitution

### **Code Generation:**
- **JMX Snippets**: Ready-to-insert XML elements
- **JSR223 Scripts**: Custom Groovy/JavaScript code
- **Validation Logic**: Response validation scripts
- **Data Generation**: Dynamic data creation scripts

## 🎉 **Success!**

You now have a **professional-grade AI JMeter Agent** that:

✅ **Integrates seamlessly** with JMeter GUI  
✅ **Provides intelligent analysis** of test plans  
✅ **Offers one-click fix application**  
✅ **Supports both cloud and local AI**  
✅ **Generates ready-to-use code**  
✅ **Maintains data privacy** when needed  

**Happy Testing! 🚀**

---

## 📞 **Support**

If you encounter any issues:
1. Check the troubleshooting section above
2. Review JMeter logs for error messages
3. Verify your configuration settings
4. Test connectivity with both OpenAI and local LLM options

**Your AI JMeter Agent is ready to revolutionize your performance testing! 🎯**
