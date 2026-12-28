
# Nonsense Generator

## Table of Contents

- [Overview](#overview)
- [Requirements](#requirements)
- [Download](#download)
- [Installation](#installation)
- [Manual](#manual)
- [Documentation](#documentation)
- [Dependencies](#dependencies)
- [Tools](#tools)

## Overview

Welcome to the **Nonsense Generator** project.

This application allows users to input sentences and, by selecting a processing method, generates a randomized sentence that combines the user’s input with elements from predefined datasets. In addition to the generated output, the program also provides a **syntax tree** of the original sentence and calculates the **toxicity percentage** of the generated sentence.

The project is built using **Java** and **Spring Boot**. For the web interface, we used **HTML**, **CSS**, and **JavaScript**, and it leverages **Google Cloud API** (Natural Language Processing) along with other supporting services.

The codebase includes the main application and a comprehensive **JUnit test report**.  
**Jira** was used to manage the project's user stories and organize the development workflow.

## Requirements

- **Linux**, **macOS**, or **Windows**
- **Java JDK 21** (or newer)
- Active **Google API Key** for Natural Language Processing services
- **Internet connection**
- **Web browser** with JavaScript enabled
- **Maven 4.0.0**

## Download

1. Open our **[GitHub](https://github.com/Fridgepacah/NonsenseGen)**
2. Click the green **"Code"** button, then select **"Download ZIP"**.
3. Go to your `Downloads` folder and **unzip** the file.

## Installation

<details>
  <summary>Linux/MacOS</summary>
 
1. Add the API key to the `application.properties` file located at: 
```
cd ~/Downloads/NonsenseGenerator-main/src/main/resources/
```

Edit it with your preferred text editor and add your API key:
`google.api.key=YOUR_API_KEY_HERE`

2. Navigate to the project directory:
```
cd ~/Downloads/NonsenseGenerator-main
```

3. Build the Maven project by opening the terminal in the directory:
```
mvn package -DskipTests
```

4. You can now find the JAR file in the directory named `target` as `NonSenseGenerator-VERSION-NAME.jar` and can run it with:
```
cd target
java -jar NonSenseGenerator-VERSION-NAME.jar
``` 
**N.B.** (`VERSION-NAME` can change)

5. Launch a modern web browser with JavaScript enabled, and go to http://localhost:8080 to access the application.

</details>

<details>
  <summary>Windows</summary>
  
1. Add the API key to the `application.properties` file located at: 
```
cd %USERPROFILE%\Downloads\NonsenseGenerator-main\src\main\resources\
```

Edit it with your preferred text editor and add your API key:
`google.api.key=YOUR_API_KEY_HERE`

2. Navigate to the project directory:
```
cd %USERPROFILE%\Downloads\NonsenseGenerator-main
```

3. Build the Maven project by opening the terminal in the directory:
```
mvn package -DskipTests
```

4. You can now find the JAR file in the directory named `target` as `NonSenseGenerator-VERSION-NAME.jar` and can run it with:
```
cd target
java -jar NonSenseGenerator-VERSION-NAME.jar
``` 
**N.B.** (`VERSION-NAME` can change)

5. Launch a modern web browser with JavaScript enabled, and go to http://localhost:8080 to access the application.
</details>



## Manual

1. Enter a sentence into the input box.
2. Select either **Template** or **Dynamic** generation.  
   If you choose the **Template** option, you can also select from 10 different template types.
3. Click the **Generate** button to process your input.
4. The results will be clearly displayed, including:
   - the generated (nonsensical) output sentence,
   - the output toxicity level,
   - and the syntax tree of the input sentence.

## Documentation

Access the full documentation on our **[GitBook](https://nonsense-generator.gitbook.io/nonsense-generator)**.

## Dependencies

- [Google Cloud API ](https://cloud.google.com/natural-language) for the Natural Language Processing (NLP) is the core API running in our program. It is used to analyze and process user input sentences, generating the syntax tree and evaluating the toxicity of the generated sentences.

- [Free Dictionary API ](https://api.dictionaryapi.dev) assisted us in recognizing the words provided as user input, ensuring consistency and accuracy in the program’s processing and the resulting output.

- [Thymeleaf](https://www.thymeleaf.org) is used as our templating engine for rendering the dynamic web pages of the application. It helps us generate the front-end UI efficiently while keeping the structure clean and maintainable.

- [Maven](https://maven.apache.org) is a software tool designed for project management and understanding. It uses the concept of a Project Object Model (POM) to centrally manage a project's build process, reporting, and documentation from a single source of information.

- [FasterXML jackson](https://github.com/FasterXML/jackson) helped us parse the responses from the Google Cloud API into separate JSON objects, enabling us to process the data easily and extract the necessary information for further use.

- [SpringBoot ](https://spring.io/projects/spring-boot) is the framework that powers the back-end of our application, providing a robust and scalable environment to run the project.

- [SLF4J](https://slf4j.org/) (Simple Logging Facade for Java) acts as a unified logging interface that let us write logging code independent of the underlying logging framework.

- ​[D3](https://d3js.org/) JavaScript library for visualizing data, in our case it renders a tree diagram based on provided tree data.

- [JUnit](https://junit.org) was used to write and run unit tests for the application, ensuring correctness and reliability.

- [Mockito](https://site.mockito.org/) was used in combination with JUnit to create unit tests by mocking dependencies, helping generate accurate and isolated test reports.

## Tools

- [Jira](https://www.atlassian.com/software/jira) was used to define and manage user stories, organize tasks, and support our planning throughout the development process.

- [GitBook](https://www.gitbook.com) helped us create clean and organized documentation for this project, making it easier for users and developers to navigate and understand the system.

- [PlantUML](https://www.plantuml.com) was used to create UML diagrams for our project.



