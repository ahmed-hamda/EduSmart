# 🎓 EduSmart  
**Smart Learning Platform – Flask Backend & Android Mobile App**

EduSmart is a **smart learning platform** that allows users to create and manage **courses and chapters**, generate **summaries and quizzes**, and share educational content through a modern architecture combining a **Flask REST API** and an **Android mobile application**.

---

## 🚀 Key Features

### 🔐 Authentication
- User registration & login
- JWT-based authentication
- Secure role-based access

### 📚 Courses & Chapters
- Create and manage courses
- Add chapters with learning content
- Structured course navigation

### 🧠 Smart Learning
- Automatic summary generation
- Quiz generation for self-assessment
- Learning progress tracking

### 📱 Mobile Application
- Native Android app (Kotlin / Gradle)
- Clean and intuitive UI
- Connected to Flask backend API

---

## 🏗️ Project Architecture

```

EDUSMART/
│
├── backend/                # Flask Backend
│   ├── models/             # Database models
│   ├── routes/             # API routes
│   ├── seeds/              # Seed data
│   ├── utils/              # Utility functions
│   ├── app.py              # Main Flask app
│   ├── config.py           # Configuration
│   ├── extensions.py       # Flask extensions
│   ├── init_db.py          # DB initialization
│   ├── supabase_client.py  # Supabase integration
│   ├── requirements.txt
│   └── wsgi.py
│
├── resume2.0/              # Android Mobile App
│   ├── app/
│   ├── build/
│   ├── gradle/
│   ├── build.gradle.kts
│   └── settings.gradle.kts
│
├── Demo/                   # Application Screenshots
│
└── README.md

````

---

## 🖼️ Application Screenshots

### 🔑 Authentication
![Login](Demo/login.png)
![Register](Demo/registry.png)

### 🏠 Home & Profile
![Home](Demo/home.png)
![Profile](Demo/profile.png)

### 📘 Courses & Chapters
![Add Course](Demo/add%20course.png)
![Chapters](Demo/chapters.png)

### 🧠 Learning Content
![Summary](Demo/sammury.png)
![Quiz](Demo/quiz.png)

### 🔗 Sharing
![Shared Content](Demo/shared.png)

---

## 🛠️ Technologies Used

### Backend
- Python
- Flask
- Flask-JWT
- SQLAlchemy
- Supabase (Storage)
- PostgreSQL

### Mobile App
- Android (Kotlin)
- Gradle
- REST API (Retrofit)

---

## ▶️ How to Run

### Backend
```bash
cd backend
python -m venv venv
source venv/bin/activate   # Windows: venv\Scripts\activate
pip install -r requirements.txt
python app.py
````

### Android App

* Open `resume2.0/` with **Android Studio**
* Sync Gradle
* Run on emulator or physical device

---

## 👨‍💻 Author

**Ahmed Hamda**
Engineering Student – Web & Mobile Technologies
🔗 GitHub: [https://github.com/ahmed-hamda](https://github.com/ahmed-hamda)

