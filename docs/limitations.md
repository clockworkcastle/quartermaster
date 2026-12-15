# Limitations

Where Quartermaster falls short, and what to do about it:

- **One person, one computer** – it listens on 127.0.0.1 only. For an app several people use, or one on a server,
  build an ordinary Spring Boot app instead.
- **One writer at a time** – SQLite has one connection, held by each repository call or transaction until it's done.
  Keep slow work, such as an outside call, out of a transaction, or everything else waits.
- **Windows packages only** – the `.exe` and `.msi` are built with `jpackage` on Windows. On a Mac or Linux, run the
  jar (it needs Java).
- **Safari and `.localhost`** – Chrome, Edge and Firefox give each app its own name (`notes.localhost`); Safari
  doesn't, so on a Mac every app is plain `localhost`.
- **Not published yet** – install it from source with `mvn install`, or from GitHub with JitPack or GitHub Packages.
