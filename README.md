# AiStudyCompanion 🎓🤖

An intelligent study assistant combining a powerful Android app with a FastAPI/PostgreSQL backend.

## 🚀 Key Features
- **AI Assistant**: Chat with Gemini 1.5 Flash for study help.
- **Voice Recognition**: Talk directly to the AI using the built-in microphone button.
- **Smart Dashboard**: 
    - Real-time GPS localization with Google Maps integration.
    - Progress tracking.
- **Learning Tools**: Interactive Quizzes and Flashcards.
- **Course Management**: Record lectures and manage your study materials.

## 🛠 Tech Stack
- **Mobile**: Android (Java), Retrofit, Google Maps SDK, Play Services Location.
- **Backend**: Python, FastAPI, SQLAlchemy, PostgreSQL.
- **AI**: Google Gemini AI (Generative Language API).

## 📂 Project Structure
- `/app`: Full Android Studio project.
- `/my_fastapi_project`: Python backend server.
    - `main.py`: API endpoints and AI logic.
    - `models.py`: Database schema.
    - `seed_data()`: Automatic initialization with demo quizzes and flashcards.

## ⚙️ Setup
1. **Backend**:
   - Install dependencies: `pip install -r requirements.txt` (inside venv).
   - Configure `.env` with `GEMINI_API_KEY` and `DATABASE_URL`.
   - Run: `uvicorn main:app --reload --host 0.0.0.0`.
2. **Android**:
   - Update `ApiClient.java` with your server's IP address.
   - Add your Google Maps API key in `AndroidManifest.xml`.
