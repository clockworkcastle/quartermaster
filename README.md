<h1><img src="docs/logo.svg" alt="Quartermaster" height="96"></h1>

*Keeps the stores and equips every app.* Quartermaster is part of [Clockwork Castle](https://github.com/clockworkcastle).

**Start:** [Install](#install) · [Configuration](docs/configuration.md)<br>
**Guide:** [Usage](docs/usage.md) ([Your App's Pieces](docs/usage/app-pieces.md) · [Pages And The Kit](docs/usage/pages-and-the-kit.md) · [REST API](docs/usage/rest-api.md) · [API Allowances](docs/usage/api-allowances.md)) · [Troubleshooting](docs/troubleshooting.md) · [Testing](docs/testing.md) · [Desktop And Packaging](docs/packaging.md)<br>
**More:** [Limitations](docs/limitations.md) · [Example Projects](docs/example-projects.md)

### Overview

#### What It Is

Quartermaster is the base of Java apps that run **on your own computer**: a Spring Boot app that only this computer
can open, with pages in the browser, keeping everything in **one SQLite file you choose**. It holds everything an app
like that needs and that isn't about any one app; an app built on it holds only its own pages, tables, APIs and
settings. Use it to:

- Build a personal tool that keeps its data on your own computer, not in someone's cloud.
- Give several such tools the same Setup, Settings, look and storage, kept up to date in one place.
- Hand a tool to someone else as a Windows program, with its own Java.

#### What It Isn't

- **A server for many people.** It listens on 127.0.0.1 only, for one person on one computer.
- **A new framework.** An app is a Spring Boot app; Quartermaster adds its pieces as beans, and an app adds its own
  the same way, never by copying or editing the template's code.

### Features

- **[Setup](docs/usage/app-pieces.md)** – a new install's steps: General, Storage, API Keys, then the app's own.
- **[Settings](docs/configuration/settings.md)** – General (theme, plus the app's rows), Storage, API Keys, then the
  app's own cards, and Reset Default Settings.
- **[Storage](docs/configuration/storage.md)** – one `.db` file in a place you pick, its tables made and upgraded by
  Flyway, with a copy made before each upgrade.
- **[API Keys](docs/usage/app-pieces.md#an-api-the-app-needs-a-key-for)** – a masked box with Show, Save (which tries
  the key first) and Remove, and usage counts. Keys stay in the local database, never in a file or in git.
- **[The Look](docs/usage/pages-and-the-kit.md)** – top bar, cards, pop-ups, toasts, seven colour themes, light and
  dark, and a kit of pieces with live examples.
- **[A REST API](docs/usage/rest-api.md)** – documented JSON responses and standard errors (ProblemDetail), in Swagger UI.
- **[Debug Tools](docs/troubleshooting.md)** – request tracing (database and outside calls, timed, in the browser's
  DevTools) and the API docs: on while developing, left out of a deployed app.
- **[Desktop Mode](docs/packaging.md)** – double-click the jar and it opens the browser, with an icon by the clock; it
  can be packaged as a Windows `.exe` or `.msi`.

### How It Works

The template's jar on an app's classpath switches it on (Spring Boot auto-configuration), and its beans sit beside the
app's own. On every request:

1. **Ready?** – until the app is set up (a storage place chosen, every API key saved, every `ReadyCheck` passing), its
   pages go to Setup.
2. **The app's code** – its controller, service and repository, as in any Spring app.
3. **One connection** – every repository call holds SQLite's one connection for its whole length, and is traced by
   name.
4. **The page or the response** – drawn with what every page shares (name, theme, menu, slots), or JSON with standard
   errors.

```mermaid
flowchart LR
    subgraph App["An app (the Notes app)"]
        AC[Its controllers and pages]
        AS[Its services]
        AR[Its repositories]
        AB["Beans: NavItem, ApiKey, AppSetting, UiSlot..."]
    end
    subgraph Template["The template (Quartermaster)"]
        TP[Setup, Settings, Home, the kit]
        TR[Store: SQLite + Flyway]
        TD[Tracing, API docs, errors]
    end
    AB -- found by type --> TP
    AC --> AS --> AR --> TR
    AR -. traced by name .-> TD
```

### Example

Every example in these docs is one made-up app built on Quartermaster: **Notes**, which keeps your notes on your
computer. It's published as `yourname`, opens at `/notes` on port 8601, and keeps its notes in one table:

| Column | What it is |
|---|---|
| `id` | The note |
| `title` | Its title |
| `body` | What it says |
| `saved_at` | When it was last saved |

## Install

You need Java 25 and Maven. Quartermaster isn't published yet, so build it from source.

### Try The Template On Its Own

```bash
mvn spring-boot:run                           # a blank app on http://localhost:8600
```

It has Setup and Settings, and two pages of the kit: **Components** (`/ui/components`, the small pieces: inputs,
buttons, badges…) and **Templates** (`/ui/templates`, what's built from them: notifications, pop-ups, cards). Each piece
is shown live, with its code to copy. They're debug tools, so they're opened from Settings → Debugging → Template
Overlay, and a deployed app doesn't have them.

### Build An App On It

1. **Get the jar.** `mvn install` puts the template and its parent pom in your local Maven repository (`~/.m2`), where
   your apps find them; run it again after changing the template. With the template and your apps side by side under
   one folder with an aggregator `pom.xml`, one `mvn install` there builds the template first, then the apps. From
   GitHub, use JitPack (public repos) or GitHub Packages.
2. **Make it the app's parent,** in its `pom.xml`:

   ```xml
   <parent>
     <groupId>io.github.clockworkcastle</groupId>
     <artifactId>quartermaster-parent</artifactId>
     <version>0.4.0-SNAPSHOT</version>
     <relativePath />
   </parent>
   <artifactId>notes</artifactId>
   <name>Notes</name>
   <properties>
     <app.version>1.0.0</app.version>
     <app.upgradeUuid>a UUID of its own, made once</app.upgradeUuid>
   </properties>
   ```

   <sub>Example: [Notes](#example)</sub>

   The parent brings the template, Spring Boot (web, Thymeleaf, JDBC, RestClient), SQLite, Flyway and springdoc, and
   builds the app ([Desktop And Packaging](docs/packaging.md)). Or add `quartermaster` as an ordinary dependency and
   build it yourself.
3. **Start the app with it:**

   ```java
   @SpringBootApplication
   public class NotesApplication {
       public static void main(String[] args) {
           LocalApp.run(NotesApplication.class, args);   // listens on 127.0.0.1; desktop mode when run from its jar
       }
   }
   ```

   <sub>Example: [Notes](#example)</sub>

4. **Say who the app is,** in `application.yaml` (every setting: [Application Settings](docs/configuration/settings.md)):

   ```yaml
   local-app:
     name: Notes                     # title, top bar, messages; the data goes in Documents/Notes/notes.db
     publisher: yourname             # registry node yourname/notes; log in ~/.yourname/notes/app.log
     home: /notes                    # where the app opens once set up
   server:
     port: 8601
   ```

   <sub>Example: [Notes](#example)</sub>

Then add the app's own pieces: its pages, tables and settings ([Usage](docs/usage.md)).

---

Rules: [CLAUDE.md](CLAUDE.md). How it's built: [docs/architecture.md](docs/architecture.md). Why it's like this:
[docs/decisions.md](docs/decisions.md). What it must do: [openspec/specs](openspec/specs). Rebuilding it from its
specs: [docs/rebuild.md](docs/rebuild.md). MIT licence.
