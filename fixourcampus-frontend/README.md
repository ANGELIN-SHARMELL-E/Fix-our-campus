# FixOurCampus frontend

React + Vite frontend for your existing Spring Boot / MySQL campus issue reporting backend.

## Run on Windows

1. Extract this ZIP.
2. Start MySQL and your existing FixourcampusApplication in IntelliJ. Ensure Spring Boot runs at http://localhost:8080.
3. Open Command Prompt or PowerShell in the extracted fixourcampus-frontend folder (the folder containing package.json).
4. Run:
   npm install
   npm run dev
5. Open http://localhost:5173.

Use Node.js 20 or 22+ with npm. No additional frontend libraries are needed beyond the package.json dependencies.

## Test the three dashboards

Use the Demo user selector in the sidebar to select an existing database user.
- STUDENT: submit complaints, upload optional photos, view own complaints and timing.
- STAFF: view complaints for the assigned department, start work, resolve complaints and view department statistics.
- ADMIN: view all complaints and statistics; create users, departments and categories.

If your database is empty, create an admin from Postman first:
POST http://localhost:8080/api/users
Content-Type: application/json
{"name":"Admin","email":"admin@college.edu","role":"ADMIN"}

Select the admin in the frontend and use Manage campus to create departments, categories and students/staff.

## Backend integration

vite.config.js proxies /api to http://localhost:8080. If you changed the backend port, update the proxy target and restart Vite. No changes to the Spring Boot code are necessary. src/api.js contains all backend calls.

Image upload uses FormData with the exact key file, and lets the browser provide the multipart Content-Type and boundary. A complaint is created before its optional image is uploaded. If uploading fails, the complaint remains saved; retry from My complaints.

Status changes follow PENDING → IN_PROGRESS → RESOLVED. The backend records timestamps and calculates durations. The frontend uses actual backend data, not mock records.

This is a local learning prototype, without login or genuine role-based authorization. The demo user selector is not security. Do not expose it publicly before implementing Spring Security. Production hosting also needs a real reverse proxy or CORS configuration.

## Build

npm run build
npm run preview

The local preview server also proxies /api to your backend.
