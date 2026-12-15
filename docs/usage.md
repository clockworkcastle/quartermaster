# Usage

An app adds its own pieces to the template as Spring beans, never by copying or editing the template's code:

1. **[Your App's Pieces](usage/app-pieces.md)** – the beans an app adds: pages in the top bar, settings, API keys,
   setup checks.
2. **[Pages And The Kit](usage/pages-and-the-kit.md)** – the page head and top bar, slots, the JavaScript kit, themes,
   wording.
3. **[REST API](usage/rest-api.md)** – the template's endpoints, the one response format, and standard errors.
4. **[API Allowances](usage/api-allowances.md)** – what an app's outside APIs may spend, with Steward.

A page of its own, in the top bar:

```java
@Controller
public class NotesController {
    @GetMapping("/notes")
    public String notes() {
        return "notes/notes";                                        // templates/notes/notes.html
    }

    @Bean
    static NavItem notesNav() {
        return new NavItem("Notes", "/notes", 10);                   // in the top bar
    }
}
```

<sub>Example: [Notes](../README.md#example)</sub>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{core/fragments :: pageHead}"></head>
<body>
<nav th:replace="~{core/fragments :: navbar}"></nav>
<main class="container py-4">...</main>
</body>
</html>
```

<sub>Example: [Notes](../README.md#example)</sub>

Its tables, as a Flyway file (`src/main/resources/db/migration/V1__tables.sql`):

```sql
CREATE TABLE notes (id INTEGER PRIMARY KEY, title TEXT NOT NULL, body TEXT, saved_at TEXT NOT NULL);
```

<sub>Example: [Notes](../README.md#example)</sub>

Its SQL, in a repository:

```java
@Repository
public class NoteRepository {
    private final JdbcClient db;

    public NoteRepository(JdbcClient db) { this.db = db; }

    public List<Note> all() {
        return db.sql("SELECT id, title, body FROM notes ORDER BY saved_at DESC").query(Note.class).list();
    }
}
```

<sub>Example: [Notes](../README.md#example)</sub>

Until the app is set up (a storage place chosen, every API key saved, and each `ReadyCheck` passing), its pages go to
Setup.
