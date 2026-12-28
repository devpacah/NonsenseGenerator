# Nonsense Generator

Type a sentence and get nonsense back. The application takes the words of your sentence, mixes them
with its own word lists and builds a new sentence. It also shows the **syntax tree** of what you typed
and, with a Google API key, a **toxicity score** for what came out.

There is also a **word game**: the application takes words out of a text, someone fills the gaps without
seeing it, and the result is read out loud. It is a fun way to practice the parts of speech.

Everything is available in **English and Italian**.

It started as a university project for a Software Engineering course.

## Download

Get the file for your computer from the **[latest release](https://github.com/devpacah/NonsenseGenerator/releases/latest)**.
Nothing else has to be installed.

| Computer | File | How to start it |
|---|---|---|
| Windows | `windows-x64.zip` | Right-click, **Extract All**, then open `NonsenseGenerator.exe` in the folder |
| Mac, Apple chip (M1 or newer) | `mac-arm64.zip` | Unzip, then open `NonsenseGenerator` |
| Mac, Intel processor | `mac-x64.zip` | Unzip, then open `NonsenseGenerator` |
| Linux | `linux-x64.tar.gz` | Unpack, then run `NonsenseGenerator/bin/NonsenseGenerator` |

Your browser opens with the application. To stop it, press **Quit** in the page or just close the page; it
stops a few seconds later. Nothing is installed and no files are left behind. If you start it a second time,
the one that is already running opens.

The first time, Windows and macOS show a warning, because the application is not signed:

- **Windows:** click **More info**, then **Run anyway**.
- **macOS:** try to open it once and dismiss the message. Then go to **System Settings → Privacy & Security**,
  scroll down and click **Open Anyway**.

If you have Java 21 or newer, you can also download the `.jar` file, run it with
`java -jar NonSenseGenerator-2.1.0.jar`.

## Run it from the source code

You need Java 21 or newer (Maven is included through the `mvnw` wrapper), or Docker.

**Linux and macOS**

```bash
./mvnw spring-boot:run
```

**Windows (PowerShell)**

```powershell
.\mvnw.cmd spring-boot:run
```

The browser opens by itself. **Quit**, closing the page and Ctrl+C in the terminal all stop the application.

**Docker** (Linux and macOS)

```bash
./run-docker.sh
```

This stops in the same ways, and then removes its container and image.

### On a server

On your own computer the application runs in personal mode: nobody else can reach it, and closing the page
stops it. On a server that must not happen. The Docker image has personal mode turned off by default:

```bash
docker build -t nonsense-generator .
docker run -d -p 8080:8080 nonsense-generator
```

Without Docker, set the environment variable `APP_PERSONAL=false`.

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
```

If Google cannot be reached or rejects the key, the built-in tagger takes over.

## Use it

Choose **English** or **Italiano** at the top of the page. This changes the page and the language of the sentences.

### Generator

1. Enter a sentence of up to 150 characters, with at least one noun and one verb.
2. Choose how to scramble it:
   - **Template** fills one of 10 predefined sentences, which are different for every theme.
   - **Dynamic** builds a sentence from random grammar rules.
3. Choose a theme: space, fantasy or office.
4. Press **Generate**, and **Try again** for another sentence from the same words.

Your words are changed to fit the new sentence: "chased" can become "chase" or "chases", and "gatto nero"
can become "gatti neri".

### Word game

1. Paste a text of up to 1500 characters, or let the application pick a story.
2. Hand the device to the player, who enters the words that are asked for.
3. Read the result. The original and its syntax tree are one click away.

The word game never uses Google, and no text is stored.

## How it works

| Package | Purpose |
|---|---|
| `controller` | Handles the web page |
| `service` | Runs the steps of a request, validates the input, builds the syntax tree |
| `generation` | Creates the sentences |
| `game` | The word game |
| `language` | Spelling and grammar rules of English and Italian |
| `tagger` | Analyzes sentences without Google |
| `client` | Calls Google and the [Free Dictionary API](https://dictionaryapi.dev) |
| `model` | Data passed between the parts |
| `personal` | Opening the browser, Quit, and stopping when the page is closed |

The word lists, templates and stories are in `src/main/resources/dataset`, one entry per line. Extra columns
hold what the rules cannot know, such as the gender of an Italian noun: `mago|m|maghi`.

To add a language, add it to `Language`, write its `LanguageRules`, and add its OpenNLP models, dataset
folder and `messages` file.

No external service is required. English words are checked in an online dictionary; if it cannot be reached,
they are accepted without a check.

## Test it

```bash
./mvnw verify
```

The tests replace the external services, so they need neither a key nor those services.

## Publish a new version

1. Change the version in `pom.xml`, commit it and push it.
2. Push a tag with the same version:

```bash
git tag v2.2.0
git push origin v2.2.0
```

GitHub then builds the packages for all systems, tries each one out and adds them to the Releases page.
`packaging/package.sh` builds the package for your own system.

## Built with

[Spring Boot](https://spring.io/projects/spring-boot), [Thymeleaf](https://www.thymeleaf.org),
[Apache OpenNLP](https://opennlp.apache.org), [Caffeine](https://github.com/ben-manes/caffeine) and [D3](https://d3js.org).
The documentation of the original version is on
[GitBook](https://nonsense-generator.gitbook.io/nonsense-generator).
