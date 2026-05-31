# Email Sender

React + Spring Boot app for uploading an Excel file and sending a formatted email to every address found in it.

## Project Structure

- `backend` - Spring Boot API that parses Excel files and sends email through Gmail SMTP.
- `frontend` - React UI for selecting an Excel file, subject, and message.

## Excel Format

The backend accepts `.xlsx` and `.xls` files. It looks for email addresses in any cell, so the file can have a column named `email`, `Email ID`, or even just rows of email addresses.

## Backend Setup

Gmail requires an app password for SMTP. Do not use your normal Gmail password.

Set this environment variable before starting the backend:

```powershell
$env:EMAIL_APP_PASSWORD="your-gmail-app-password"
```

Then run the backend from `backend`:

```powershell
mvn spring-boot:run
```

The backend runs on `http://localhost:8080`.

## Frontend Setup

Run the frontend from `frontend`:

```powershell
npm install
npm run dev
```

The frontend runs on `http://localhost:5173`.

## API

`POST http://localhost:8080/api/email/send-excel`

Multipart fields:

- `file` - Excel file
- `subject` - email subject
- `message` - plain text fallback email body
- `messageHtml` - formatted HTML email body
- `attachments` - optional image or document attachments

