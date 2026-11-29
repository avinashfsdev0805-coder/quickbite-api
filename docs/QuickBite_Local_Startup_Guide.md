# QuickBite --- Local Startup Guide

Use this guide to start the QuickBite backend and admin dashboard on
Windows using **Git Bash**.

## 1. Start PostgreSQL

1.  Make sure the PostgreSQL Windows service is running.
2.  pgAdmin can be used to check that the `quickbite` database exists
    and PostgreSQL is accepting connections.

> You do not need to keep pgAdmin open while the application runs. The
> PostgreSQL service itself must be running.

## 2. Start the Spring Boot backend

Open **Git Bash -- Terminal 1**.

### Navigate to the backend

``` bash
cd /d/.quickBite/backend/quickbite-api
```

### Set the database password

The backend reads the password from the `DB_PASSWORD` environment
variable.

``` bash
read -s -p "Enter PostgreSQL password: " DB_PASSWORD
echo
export DB_PASSWORD
```

-   Type your PostgreSQL password when prompted. The characters will not
    appear while typing.
-   `export` makes the variable available to the Spring Boot process
    started from this terminal.
-   You need to set it again in a new terminal session.

### Start the backend

``` bash
./mvnw spring-boot:run
```

Wait until Spring Boot reports that the application has started.

### Check the backend

Open this URL in your browser:

``` text
http://localhost:8080/api/menu-items
```

You should see the menu-items JSON response.

**Important:** If the browser already shows the menu items, the backend
is already running. Do not start a second copy. Keep the terminal
running while you use the application.

## 3. Start the React admin dashboard

Open **Git Bash -- Terminal 2**. Keep the backend terminal open.

### Navigate to the frontend

``` bash
cd /d/.quickBite/frontend/quickbite-admin-dashboard
```

### Start Vite

``` bash
npm run dev
```

Vite should display a local development URL, normally:

``` text
http://localhost:5173
```

Open that URL in your browser to use the QuickBite admin dashboard.

## 4. Run backend tests (when needed)

Open a terminal in the backend project:

``` bash
cd /d/.quickBite/backend/quickbite-api
./mvnw test
```

Tests do not require the Spring Boot application to be running. They may
require the dependencies and test configuration defined by the project.

## 5. If port 8080 is already in use

This usually means another process is already listening on port 8080.
First, check whether QuickBite is already running by opening:

``` text
http://localhost:8080/api/menu-items
```

If it returns the menu items, use that existing backend.

If it does not, identify the process using the port from Git Bash:

``` bash
netstat -ano | findstr :8080
```

Note the PID in the final column, then identify it in Command Prompt:

``` cmd
tasklist /FI "PID eq <PID>"
```

Replace `<PID>` with the actual number. Do not terminate a process until
you have confirmed what it is. If it is an old QuickBite process, stop
it from its original terminal with `Ctrl+C` where possible.

## 6. Stop the applications

-   In the backend terminal, press `Ctrl+C`.
-   In the frontend terminal, press `Ctrl+C`.
-   PostgreSQL can remain running as a Windows service.

## Quick command checklist

**Backend --- Terminal 1**

``` bash
cd /d/.quickBite/backend/quickbite-api
read -s -p "Enter PostgreSQL password: " DB_PASSWORD
echo
export DB_PASSWORD
./mvnw spring-boot:run
```

**Frontend --- Terminal 2**

``` bash
cd /d/.quickBite/frontend/quickbite-admin-dashboard
npm run dev
```

**Backend tests**

``` bash
cd /d/.quickBite/backend/quickbite-api
./mvnw test
```
