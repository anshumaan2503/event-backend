# Gmail → Google Sheets Automation (Python)

This project reads **unread emails from Gmail Inbox**, extracts required fields, appends them into a **Google Sheet**, avoids duplicates, and marks processed emails as **read**.

---

## ✅ Features
- Reads emails from **Inbox + Unread only**
- Filters emails to avoid flooding:
    - `newer_than:1d` (only unread emails from last 24 hours)
- Extracts and writes these columns:
    - From
    - Subject
    - Date
    - Content (plain text)
- Appends rows to Google Sheets
- Prevents duplicates using Gmail **messageId** stored in `state.json`
- Marks processed emails as **READ**

---

## 📁 Project Structure
gmail-to-sheets/
├── src/
│ ├── gmail_service.py
│ ├── sheets_service.py
│ ├── email_parser.py
│ ├── state_manager.py
│ └── main.py
├── credentials/
│ └── credentials.json (NOT committed)
├── proof/
├── .gitignore
├── requirements.txt
├── config.py
└── README.md


---

## ⚙️ Setup

### 1) Create Virtual Environment (recommended)
```bash
python -m venv .venv
```
Activate (Windows PowerShell):
.venv\Scripts\activate

### 2) Install Dependencies
```
pip install -r requirements.txt
```
---
## Google OAuth Setup (Gmail + Sheets)
### Create Google Cloud Project
Google Cloud Console → Create a new project.
### Enable APIs
Enable these:
- Gmail API
- Google Sheets API

### OAuth Consent Screen
APIs & Services → OAuth consent screen:
- User type: External
- Fill app name + email 
- Add your Gmail as a Test user

### Create OAuth Client
APIs & Services → Credentials → Create Credentials → OAuth client ID:
- Application type: Desktop App
- Download JSON file

Place the downloaded file here:
```credentials/credentials.json```
---
## 📄 Google Sheet Setup
Create a Google Sheet and copy the spreadsheet ID from the URL.
Example:

``https://docs.google.com/spreadsheets/d/SPREADSHEET_ID/edit#gid=0
``

Add it in config.py:
``SPREADSHEET_ID = "YOUR_SPREADSHEET_ID"
``
---
## ▶️ Run Project
From project root:
``python -m src.main``

On the first run:
- Browser opens for OAuth login
- Token is generated automatically at:
``credentials/token.json
``
---
## 🧠 How Duplicate Prevention Works
- Every Gmail email has a unique messageId
- After inserting an email into Sheets, its messageId is stored in:
``state.json
``
- Next time the script runs, already processed IDs are skipped
---
## ✅ Data Limits
Google Sheets has a limit of 50,000 characters per cell.
Email body content is automatically capped to avoid API failure.
---
## 🔒 Security 
These files must NEVER be committed to Git:
- credentials/credentials.json
- credentials/token.json
- This is already handled using .gitignore.
---
## ✅ Proof Folder Checklist (/proof)
Store these screenshots / recordings inside the proof/ folder.
### Screenshots
- OAuth Consent Screen configured (Testing + Test user added)
- OAuth Client created (Desktop App)
- Terminal run showing Inserted X new emails.
- Google Sheet showing inserted rows 
- Gmail inbox showing those emails were marked as Read
---
## Summary
This automation:
- Reads unread inbox emails (last 24 hours)
- Extracts key fields (From, Subject, Date, Content)
- Appends rows to Google Sheets
- Prevents duplicates using saved messageId
- Marks processed emails as read