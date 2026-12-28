# Nonsense Generator

Type a sentence and get nonsense back. The application takes the words of your sentence, mixes them
with its own word lists and builds a new sentence. It also shows the **syntax tree** of what you typed
and a **toxicity score** for what came out.

It started as a university project for a Software Engineering course.

## Requirements

- Java 21 or newer (Maven is included through the `mvnw` wrapper), or Docker
- A Google Cloud API key with the [Natural Language API](https://cloud.google.com/natural-language) enabled
- An internet connection

## Run it

The key is read from the `GOOGLE_API_KEY` environment variable. Do not write it in a file that you commit.

**Linux and macOS**

```bash
export GOOGLE_API_KEY=your-key
./mvnw spring-boot:run
```

**Windows (PowerShell)**

```powershell
$env:GOOGLE_API_KEY = "your-key"
.\mvnw.cmd spring-boot:run
```

**Docker**

```bash
docker build -t nonsense-generator .
docker run --rm -p 8080:8080 -e GOOGLE_API_KEY nonsense-generator
```

Then open http://localhost:8080.

## Use it

1. Enter an English sentence of up to 150 characters, with at least one noun and one verb.
2. Choose how to scramble it:
   - **Template** fills one of 10 predefined sentences.
   - **Dynamic** builds a sentence from random grammar rules.
3. Press **Generate**.

## How it works

| Package | Purpose |
|---|---|
| `controller` | Handles the web page |
| `service` | Runs the steps of a request, validates the input, builds the syntax tree |
| `generation` | Creates the sentences |
| `client` | Calls Google and the [Free Dictionary API](https://dictionaryapi.dev) |
| `model` | Data passed between the parts |

The word lists are in `src/main/resources/dataset`, one word per line.

If the dictionary is down, words are accepted without a check. If the toxicity check is down, the
sentence is still shown. Only the syntax analysis is required.

## Test it

```bash
./mvnw verify
```

The tests replace the external services, so they need neither a key nor those services.

## Built with

[Spring Boot](https://spring.io/projects/spring-boot), [Thymeleaf](https://www.thymeleaf.org),
[Caffeine](https://github.com/ben-manes/caffeine) and [D3](https://d3js.org).
The documentation of the original version is on
[GitBook](https://nonsense-generator.gitbook.io/nonsense-generator).
