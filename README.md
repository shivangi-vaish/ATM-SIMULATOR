# ATM Simulator System

A simple desktop ATM app built with **Core Java, Java Swing, JDBC and MySQL**.

You log in with a card number and PIN, and then you can deposit money, withdraw cash, check your balance, see your recent transactions and change your PIN, just like a real ATM. Everything is saved in a MySQL database, so your balance and history are still there the next time you open the app.

![Screens](docs/screenshots/all_screens.png)

## What it can do

- **Login with card number and PIN.** Enter the wrong PIN three times and the card gets blocked.
- **Deposit and withdraw cash** in multiples of Rs. 100.
- **Fast Cash** lets you withdraw a fixed amount with one click.
- **Balance enquiry** shows your current balance.
- **Mini statement** lists your last 10 transactions.
- **Change PIN** asks for your old PIN first and doesn't accept easy ones like 1111 or 1234.

To keep it realistic, the app also checks a few limits: you can't withdraw more than you have, more than Rs. 20,000 at a time, or more than Rs. 40,000 in a day.

## Built with

- Java (Swing for the screens)
- MySQL for storing accounts and transactions
- JDBC to connect Java with MySQL

## How it works

The code is split into simple layers, so each part has one job:

- **Screens (`ui`)** show the windows and buttons.
- **Service (`service`)** checks the rules, like PIN, limits and balance.
- **DAO (`dao`)** talks to the database.
- **Model (`model`)** holds the account and transaction data.

A few things I took care of:

- When money moves, the balance update and the transaction record are saved **together**. If anything fails, nothing is saved, so the data never goes out of sync.
- PINs are never stored as plain text, only as a secure hash.
- All database queries use `PreparedStatement` to stay safe from SQL injection.

## How to run it

**You'll need:** Java (JDK 17 or newer), MySQL with MySQL Workbench, and VS Code with the *Extension Pack for Java*.

1. **Download this project** using *Code → Download ZIP*, or clone it.
2. **Add the MySQL driver.** Download *Connector/J* from [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/) (choose *Platform Independent*), create a `lib` folder in the project, and put the `.jar` file inside it.
3. **Set up the database.** Open `database/schema.sql` in MySQL Workbench and click the ⚡ button. This creates the database and a few test accounts.
4. **Run the app.** Open the folder in VS Code, open `src/com/atm/Main.java` and click **Run**, or simply double-click `run.bat`.

## Try it with a test account

| Card number | PIN |
|---|---|
| 4000123456789010 | 1234 |
| 4000123456789028 | 4321 |
| 4000123456789036 | 1111 |

## Ideas for later

- Transfer money between accounts
- An admin screen to add accounts and unblock cards
- Automatic logout if the app is left idle
- Download the mini statement as a PDF
