# Nonsense Generator

Type a sentence and get nonsense back. The application takes the words of your sentence, mixes them
with its own word lists and builds a new sentence. It also shows the **syntax tree** of what you typed
and, with a Google API key, a **toxicity score** for what came out.

It started as a university project for a Software Engineering course.

## Requirements

- Java 21 or newer (Maven is included through the `mvnw` wrapper), or Docker
- Optional: a Google Cloud API key with the [Natural Language API](https://cloud.google.com/natural-language) enabled

## Run it

**Linux and macOS**

```bash
./mvnw spring-boot:run
```

**Windows (PowerShell)**

```powershell
.\mvnw.cmd spring-boot:run
```

**Docker**

```bash
docker build -t nonsense-generator .
docker run --rm -p 8080:8080 nonsense-generator
```

Then open http://localhost:8080.

### With a Google API key

The application works without a key. A key makes it better:

| | Without a key | With a key |
|---|---|---|
| Sentence analysis | Built-in tagger ([Apache OpenNLP](https://opennlp.apache.org)) | Google Natural Language |
| Syntax tree | Approximation | Full analysis |
| Toxicity score | Not available | Yes |

Set the key in the `GOOGLE_API_KEY` environment variable before you start the application. Do not write
it in a file that you commit.

```bash
export GOOGLE_API_KEY=your-key                 # Linux and macOS
$env:GOOGLE_API_KEY = "your-key"               # Windows PowerShell
docker run --rm -p 8080:8080 -e GOOGLE_API_KEY nonsense-generator
```

If Google cannot be reached or rejects the key, the built-in tagger takes over.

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
| `tagger` | Analyzes sentences without Google |
| `client` | Calls Google and the [Free Dictionary API](https://dictionaryapi.dev) |
| `model` | Data passed between the parts |

The word lists are in `src/main/resources/dataset`, one word per line.

No external service is required. If the dictionary cannot be reached, words are accepted without a check.

## Test it

```bash
./mvnw verify
```

The tests replace the external services, so they need neither a key nor those services.

## Built with

[Spring Boot](https://spring.io/projects/spring-boot), [Thymeleaf](https://www.thymeleaf.org),
[Apache OpenNLP](https://opennlp.apache.org), [Caffeine](https://github.com/ben-manes/caffeine) and [D3](https://d3js.org).
The documentation of the original version is on
[GitBook](https://nonsense-generator.gitbook.io/nonsense-generator).
