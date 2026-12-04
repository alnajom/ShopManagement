<<<<<<< HEAD
# ShopEase - Java Shop Management System

A Java Swing shop application with separate customer and manager experiences.

## Features

### Customer storefront
- Browse available products in a modern card-based layout
- Search by product name and filter by category
- Add products to a shopping cart
- Review cart totals and place an order
- No inventory-management or sales-report controls are shown in the customer interface

### Shop manager dashboard
- Password-protected manager entry
- Add and remove products
- Restock inventory
- View inventory, revenue and sales history

## Requirements
- JDK 17 or newer (the source uses modern Java switch expressions)

## Run in VS Code or terminal

Compile:

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

Run:

```bash
java -cp bin shop.Main
```

On Windows PowerShell, compile with:

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin shop.Main
```

## Manager password

For this local desktop demo, the default manager password is `admin123`.
Set the `SHOP_MANAGER_PASSWORD` environment variable before launching the app to use a different password.

Windows PowerShell example:

```powershell
$env:SHOP_MANAGER_PASSWORD = "your-own-password"
java -cp bin shop.Main
```

**Security note:** this is a local desktop-project login, not production-grade authentication. A real multi-user shop should verify manager roles on a trusted backend and store passwords securely (hashed), rather than relying only on a client-side desktop password prompt.

## Data storage

Inventory and sales are saved in `shop.dat` in the application's working directory. Orders reduce stock and are included in manager sales reports.
=======
## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).
>>>>>>> b4c37f14d88aa9a02f65d59734e805a2d1a32f0e
