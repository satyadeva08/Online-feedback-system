# FeedbackHub — College Feedback System

A professional Java Swing desktop application for collecting and managing college feedback.

## Features
- **Login & Register** with email validation
- **Dashboard** with live stats + bar charts (rating distribution, monthly submissions)
- **Submit Feedback** — teacher dropdown, star rating, 500-char limit, duplicate prevention
- **My Feedback** — view/delete your submissions with search
- **All Feedback** — admin view with search/filter
- **Manage Teachers** — add/remove with search
- **Manage Users** — admin user management
- **Dark Mode** toggle in sidebar
- **Sign Out** with confirmation

## Default Admin Login
- Email: `admin@college.edu`
- Password: `admin123`

## How to Run

```
mkdir bin
del feedback.db
javac -cp sqlite-jdbc-3.51.3.0.jar -d bin *.java
java -cp "bin;sqlite-jdbc-3.51.3.0.jar" Main
```

> On Mac/Linux replace `;` with `:`

## Author
Satya Deva
