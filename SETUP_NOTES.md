# Setup Notes

## Status
- Tested Nov 24, 2026 on a college lab computer: Maven build (`clean spring-boot:run`) works.
- Project cloned to `C:\dev\demo_project`.

## Problems I faced and how I fixed them

### 1. Maven compiler crash
- **Error:** `Fatal Error: Cannot close compiler resources` and `BUILD FAILURE`, even though the code had no errors.
- **When:** Lab 1, the midterm, and on college lab computers.
- **Fix:** added `<fork>true</fork>` to the `maven-compiler-plugin` in `backend/pom.xml`, so javac runs as a separate process.
- **Backup:** right click `CrsApplication.java` > Run As > Java Application.

### 2. Maven wrapper blocked on lab computers
- **Error:** `Access to the path ...Temp... is denied` and `Cannot start maven from wrapper` when running `mvnw spring-boot:run`.
- **Fix:** run the project from Eclipse (Run As > Maven build), which has Maven built in.

### 3. Port 8080 already in use
- **Error:** `Web server failed to start. Port 8080 was already in use.`
- **Cause:** an old backend run was still active as `javaw.exe`.
- **Fix:**
  - `netstat -ano | findstr :8080`
  - `taskkill /F /PID <number>`

### 4. CORS error
- **Error:** `blocked by CORS policy: No 'Access-Control-Allow-Origin' header`.
- **Cause:** `@CrossOrigin` allowed port 8081, but the Vue app runs on 5173.
- **Fix:** changed it to `@CrossOrigin(origins = "http://localhost:5173")` and restarted the backend.

### 5. Eclipse compiler compliance mismatch
- **Problem:** compliance level set to 25 while the installed JDK is 21.
- **Fix:** Window > Preferences > Java > Compiler, set compliance to 21.

### 6. npm blocked in PowerShell
- **Error:** `npm.ps1 cannot be loaded because running scripts is disabled on this system.`
- **Fix:** run npm from Command Prompt instead.

### 7. Project already exists in Eclipse
- **Fix:** remove the old `crs` project (without deleting files on disk), then import the new one.

## How to start the project
1. Get the code: `git pull` (or `git clone` into `C:\dev` if the folder doesn't exist).
2. Backend: Eclipse > right click `crs` > Run As > Maven build > goal `clean spring-boot:run`. Wait for `Started CrsApplication` (port 8080).
3. Frontend (Command Prompt): `cd frontend`, `npm install`, `npm run dev` (port 5173).
4. Open `http://localhost:5173` and log in with 1001 / 123456.
5. After changing Java code, restart the backend.
6. Before leaving: `git add .`, `git commit`, `git push`, then check GitHub.