# ATM Simulator System — No-Maven Version (VS Code)

Core Java + Swing + JDBC + MySQL. This version needs no build tool. The MySQL driver
is a plain `.jar` file you put in the `lib` folder yourself.

![Screens](docs/screenshots/all_screens.png)

```
ATM-Simulator/
├── .vscode/settings.json     tells VS Code: sources in src/, libraries in lib/
├── lib/                      put mysql-connector-j-8.4.0.jar here
├── database/schema.sql       creates the database, tables and sample accounts
├── src/
│   ├── db.properties         database URL / user / password
│   └── com/atm/...           all Java code (db, model, dao, service, util, ui)
├── run.bat                   compile + run on Windows (no VS Code needed)
└── run.sh                    compile + run on macOS / Linux
```

## Step 1 — Install (one time)

1. **JDK 21:** install Temurin 21 from adoptium.net. Tick *Set JAVA_HOME* and *Add to PATH*. Check with `java -version`.
2. **VS Code extension:** `Ctrl+Shift+X` → install **Extension Pack for Java** (Microsoft).
3. **MySQL 8:** install from dev.mysql.com/downloads/installer, choosing *MySQL Server* + *MySQL Workbench*. Remember the root password.

## Step 2 — Download the MySQL driver jar

1. Open **dev.mysql.com/downloads/connector/j**
2. *Select Operating System* → **Platform Independent** → download the **ZIP Archive**
   (click "No thanks, just start my download").
3. Unzip it and copy **only** `mysql-connector-j-8.4.0.jar` into the project's **`lib`** folder.

## Step 3 — Create the database

MySQL Workbench → open `database/schema.sql` → click ⚡ Execute.
(Or in a terminal: `mysql -u root -p`, then `source C:/path/to/ATM-Simulator/database/schema.sql;`)

## Step 4 — Run

**Option A: VS Code**
1. *File → Open Folder* → select the `ATM-Simulator` folder (the one containing `src` and `lib`).
2. Wait for **Java: Ready** in the status bar.
3. Check: *Explorer → JAVA PROJECTS → Referenced Libraries* shows `mysql-connector-j-8.4.0.jar`.
4. Open `src/com/atm/Main.java` → click **Run** above `main` (or press `F5`).

**Option B: run.bat (double-click)**
Double-click `run.bat`, or type `.\run.bat` in the VS Code terminal. It compiles everything into
`out/` and starts the app.

**Option C: by hand (what run.bat does)**
```
javac -d out -cp "lib\*" src\com\atm\*.java src\com\atm\db\*.java src\com\atm\model\*.java src\com\atm\dao\*.java src\com\atm\service\*.java src\com\atm\util\*.java src\com\atm\ui\*.java
copy src\db.properties out\
java -cp "out;lib\*" com.atm.Main
```
(On macOS/Linux use `:` instead of `;` in `-cp`, and `/` instead of `\`.)

## Step 5 — Log in

| Card number | PIN | Balance |
|---|---|---|
| 4000123456789010 | 1234 | Rs. 25,000 |
| 4000123456789028 | 4321 | Rs. 8,500 |
| 4000123456789036 | 1111 | Rs. 1,20,000 |

## Troubleshooting

| Problem | Fix |
|---|---|
| `No suitable driver found for jdbc:mysql` | The jar isn't in `lib`, or VS Code hasn't picked it up: `Ctrl+Shift+P` → *Java: Clean Java Language Server Workspace* → Restart |
| `Access denied for user 'atm_user'` | Re-run `schema.sql` fully, or put your root user/password in `src/db.properties` |
| `Communications link failure` | MySQL service not running: `Win+R` → `services.msc` → **MySQL80** → Start |
| `'javac' is not recognized` (run.bat) | JDK not on PATH. Reinstall Temurin with *Add to PATH* ticked, then open a new terminal |
| `db.properties not found` | Keep the file at `src/db.properties` and open/run from the project folder |
| Don't use Code Runner's ▷ "Run Code" button | It ignores the `lib` folder. Use the **Run** link above `main` or `run.bat` |
