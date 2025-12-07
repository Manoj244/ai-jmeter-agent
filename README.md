# AI JMeter Agent

An intelligent JMeter plugin that uses AI to analyze and provide suggestions for improving your JMeter test scripts.

## Features

- **AI-Powered Analysis**: Analyzes JMX scripts and provides intelligent suggestions
- **Script Optimization**: Identifies hardcoded values and suggests parameterization
- **Best Practices**: Recommends improvements for correlation, timers, and error handling
- **User-Friendly Interface**: Clean, intuitive GUI for easy script analysis

## Prerequisites

- Java 11 or higher
- JMeter 5.6.2 or higher
- OpenAI API key (for AI analysis)

## Installation

1. Clone this repository
2. Build the project:
   ```bash
   mvn clean compile package
   ```
3. Copy the generated JAR file to JMeter's `lib/ext` directory
4. Restart JMeter

## Configuration

### Setting up OpenAI API Key

1. Get your API key from [OpenAI Platform](https://platform.openai.com/api-keys)
2. Set the environment variable:
   - **Windows**: `set OPENAI_API_KEY=your_key_here`
   - **Linux/Mac**: `export OPENAI_API_KEY=your_key_here`
3. Restart JMeter

## Usage

1. Open JMeter
2. Go to **Tools** → **AI Assistant for JMeter**
3. Paste your JMX script content in the left panel
4. Click **🔍 Analyze Script**
5. Review the AI suggestions in the right panel

## Features Analysis

The AI agent analyzes your JMeter scripts for:

- **Correlation Issues**: Identifies dynamic values that need correlation
- **Parameterization**: Suggests CSV DataSet usage for hardcoded values
- **Timers & Think Times**: Recommends appropriate wait times
- **Script Optimization**: Identifies performance improvements
- **Error Handling**: Suggests better error management strategies

## Example Analysis Output

```
✅ Found 3 HTTP samplers.

--- Sampler: Login Request ---
⚠️ Possible hardcoded values in path: /api/login?user=admin&pass=123
💡 Suggest parameterization using CSV DataSet.

🧠 AI Suggestions:
1. **Correlation**: Extract session tokens from login response
2. **Parameterization**: Use CSV DataSet for user credentials
3. **Think Times**: Add realistic delays between requests
4. **Error Handling**: Add response assertions for validation
```

## Troubleshooting

### Common Issues

1. **"OPENAI_API_KEY not set"**: Set your OpenAI API key as an environment variable
2. **"Error calling AI"**: Check your internet connection and API key validity
3. **"No HTTP samplers found"**: Ensure your JMX contains HTTP Request samplers

### Getting Help

If you encounter issues:
1. Check that your JMX file is valid XML
2. Ensure you have HTTP Request samplers in your test plan
3. Verify your OpenAI API key is correct and has sufficient credits

## Development

### Building from Source

```bash
git clone <repository-url>
cd ai-jmeter-agent
mvn clean compile package
```

### Project Structure

- `AiJMeterPlugin.java` - Main plugin class
- `JmxAnalyzer.java` - JMX analysis logic
- `OpenAIClient.java` - OpenAI API integration
- `UiPanel.java` - User interface components

## License

This project is open source. Please check the license file for details.

## Contributing

Contributions are welcome! Please feel free to submit issues and pull requests.
