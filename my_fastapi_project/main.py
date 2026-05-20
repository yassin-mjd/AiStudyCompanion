import os
import datetime
import logging
import base64
import bcrypt
from typing import List, Optional
from fastapi import FastAPI, HTTPException, UploadFile, File, Depends, Form
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from sqlalchemy.orm import Session
from sqlalchemy import text, or_
from jose import JWTError, jwt
from dotenv import load_dotenv
from google import genai
from google.genai import types

# 1. Environment & Setup
os.environ["PGCLIENTENCODING"] = "utf-8"
env_path = os.path.join(os.path.dirname(__file__), "..", ".env")
load_dotenv(dotenv_path=env_path)

import models
from database import engine, get_db

# 2. Configuration
SECRET_KEY = os.getenv("SECRET_KEY", "your-secret-key-for-jwt")
ALGORITHM = "HS256"
ACCESS_TOKEN_EXPIRE_MINUTES = 60 * 24 * 7 

# Initialize Gemini Client
GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")
client = genai.Client(api_key=GEMINI_API_KEY)
# Using Gemini 1.5 Flash for significantly higher free tier quota (1500 RPM)
GEMINI_MODEL = "gemini-2.5-flash"

# Initialize Database and handle migrations
models.Base.metadata.create_all(bind=engine)

def run_robust_migrations():
    """Ajoute les colonnes manquantes si elles n'existent pas encore."""
    with engine.connect() as conn:
        # Migrations pour la table 'users'
        for col_name, col_type in [
            ("role", "VARCHAR DEFAULT 'student'"),
            ("face_encoding", "TEXT"),
            ("is_active", "BOOLEAN DEFAULT TRUE")
        ]:
            try:
                check_sql = text(f"SELECT column_name FROM information_schema.columns WHERE table_name='users' AND column_name='{col_name}'")
                if not conn.execute(check_sql).fetchone():
                    conn.execute(text(f"ALTER TABLE users ADD COLUMN {col_name} {col_type}"))
                    conn.commit()
            except Exception as e:
                print(f"Migration detail (users.{col_name}): {e}")

        # Migrations pour la table 'courses'
        for col_name, col_type in [
            ("subject", "VARCHAR"),
            ("description", "TEXT"),
            ("file_path", "VARCHAR"),
            ("content_text", "TEXT"),
            ("upload_date", "TIMESTAMP DEFAULT CURRENT_TIMESTAMP"),
            ("user_id", "INTEGER")
        ]:
            try:
                check_sql = text(f"SELECT column_name FROM information_schema.columns WHERE table_name='courses' AND column_name='{col_name}'")
                if not conn.execute(check_sql).fetchone():
                    conn.execute(text(f"ALTER TABLE courses ADD COLUMN {col_name} {col_type}"))
                    conn.commit()
            except Exception as e:
                print(f"Migration detail (courses.{col_name}): {e}")

def seed_data():
    """Insère des données de test si la base est vide."""
    db = next(get_db())
    try:
        # Create a default admin user if none exists
        admin = db.query(models.User).filter(models.User.username == "admin").first()
        if not admin:
            admin = models.User(
                username="admin",
                email="admin@aistudy.com",
                hashed_password=bcrypt.hashpw("admin123".encode('utf-8'), bcrypt.gensalt()).decode('utf-8'),
                role="professor"
            )
            db.add(admin)
            db.commit()
            db.refresh(admin)

        # Seed Quizzes
        if db.query(models.Quiz).count() == 0:
            quiz1 = models.Quiz(title="Android Fundamentals", subject="Mobile Dev", user_id=admin.id)
            db.add(quiz1)
            db.commit()
            db.refresh(quiz1)

            q1 = models.Question(
                quiz_id=quiz1.id,
                text="What is the language used for modern Android development?",
                options="Java,Kotlin,Swift,Python",
                correct_answer="Kotlin"
            )
            q2 = models.Question(
                quiz_id=quiz1.id,
                text="Which file defines application permissions?",
                options="build.gradle,AndroidManifest.xml,MainActivity.java,strings.xml",
                correct_answer="AndroidManifest.xml"
            )
            db.add_all([q1, q2])
            print("Seeded Quizzes")

        # Seed Flashcards
        if db.query(models.Flashcard).count() == 0:
            f1 = models.Flashcard(front="What is a Fragment?", back="A modular section of an activity with its own lifecycle.", subject="Android", user_id=admin.id)
            f2 = models.Flashcard(front="val vs var in Kotlin", back="val is immutable (read-only), var is mutable.", subject="Kotlin", user_id=admin.id)
            db.add_all([f1, f2])
            print("Seeded Flashcards")

        # Seed Courses
        if db.query(models.Course).count() == 0:
            c1 = models.Course(title="Intro to Mobile Computing", subject="CS", description="Learn how to build Android apps.", user_id=admin.id)
            db.add(c1)
            print("Seeded Courses")

        db.commit()
    except Exception as e:
        print(f"Error seeding data: {e}")
        db.rollback()
    finally:
        db.close()

run_robust_migrations()
seed_data()

# Helpers for Password Hashing
def hash_password(password: str) -> str:
    salt = bcrypt.gensalt()
    return bcrypt.hashpw(password.encode('utf-8'), salt).decode('utf-8')

def verify_password(plain_password: str, hashed_password: str) -> bool:
    try:
        return bcrypt.checkpw(plain_password.encode('utf-8'), hashed_password.encode('utf-8'))
    except Exception:
        return False

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 3. Schemas
class UserCreate(BaseModel):
    username: str
    email: str
    password: str
    role: Optional[str] = "student"

class LoginRequest(BaseModel):
    email: Optional[str] = None
    username: Optional[str] = None
    password: str

class SummarizeRequest(BaseModel):
    text: Optional[str] = None
    prompt: Optional[str] = None

class LocationRequest(BaseModel):
    user_id: int
    latitude: float
    longitude: float

# 4. Endpoints: Auth
@app.post("/auth/register")
def register(user: UserCreate, db: Session = Depends(get_db)):
    try:
        existing = db.query(models.User).filter(or_(models.User.email == user.email, models.User.username == user.username)).first()
        if existing:
            raise HTTPException(status_code=400, detail="User already exists")
        
        hashed_pass = hash_password(user.password)
        new_user = models.User(
            username=user.username, 
            email=user.email, 
            hashed_password=hashed_pass, 
            role=user.role or "student"
        )
        db.add(new_user)
        db.commit()
        return {"message": "User registered successfully"}
    except Exception as e:
        db.rollback()
        logging.error(f"Signup Error: {e}")
        raise HTTPException(status_code=500, detail=f"Database error: {str(e)}")

@app.post("/auth/login")
def login(req: LoginRequest, db: Session = Depends(get_db)):
    identifier = req.email or req.username
    if not identifier:
        raise HTTPException(status_code=422, detail="Email or username required")
    
    user = db.query(models.User).filter(or_(models.User.email == identifier, models.User.username == identifier)).first()
    
    if not user or not verify_password(req.password, user.hashed_password):
        raise HTTPException(status_code=401, detail="Invalid credentials")
    
    token = jwt.encode({"sub": user.username, "exp": datetime.datetime.utcnow() + datetime.timedelta(days=7)}, SECRET_KEY, algorithm=ALGORITHM)
    return {
        "access_token": token, 
        "token_type": "bearer",
        "user": {"id": user.id, "username": user.username, "role": user.role}
    }

@app.get("/courses")
def list_courses(db: Session = Depends(get_db)):
    return db.query(models.Course).all()

@app.get("/quizzes")
def list_quizzes(db: Session = Depends(get_db)):
    return db.query(models.Quiz).all()

@app.get("/flashcards")
def list_flashcards(db: Session = Depends(get_db)):
    return db.query(models.Flashcard).all()

# 5. AI Endpoints
@app.post("/ai/summarize")
def chat_with_ai(req: SummarizeRequest):
    # On prend 'text' ou 'prompt' selon ce qui est envoyé
    content_to_process = req.text or req.prompt

    if not content_to_process:
        logging.error("Requête reçue sans texte ni prompt")
        raise HTTPException(status_code=422, detail="Text or prompt is required")

    try:
        response = client.models.generate_content(
            model=GEMINI_MODEL,
            contents=content_to_process
        )
        return {"result": response.text}
    except Exception as e:
        logging.error(f"Gemini Error: {e}")
        raise HTTPException(status_code=500, detail=str(e))

# 6. Location Endpoints
@app.post("/location")
def save_location(req: LocationRequest, db: Session = Depends(get_db)):
    try:
        new_location = models.StudentLocation(
            user_id=req.user_id,
            latitude=req.latitude,
            longitude=req.longitude
        )
        db.add(new_location)
        db.commit()
        return {"message": "Location saved successfully"}
    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=str(e))
