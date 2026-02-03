# routes_users.py (par exemple)

from flask import Blueprint, request, jsonify
from flask_jwt_extended import (
    create_access_token,
    jwt_required,
    get_jwt_identity
)
from werkzeug.utils import secure_filename
from extensions import db, bcrypt
from models import User
import time
import os

from supabase import create_client

users_bp = Blueprint('users', __name__)

# Supabase pour image de profil (si tu l’utilises déjà)
SUPABASE_URL = os.getenv("SUPABASE_URL")
SUPABASE_KEY = os.getenv("SUPABASE_KEY")
SUPABASE_BUCKET = "profile-pics"


supabase = create_client(SUPABASE_URL, SUPABASE_KEY) if SUPABASE_URL and SUPABASE_KEY else None


@users_bp.route('/api/register', methods=['POST'])
def register():
    data = request.get_json() or {}

    nom = data.get('nom', '').strip()
    email = data.get('email', '').strip().lower()
    password = data.get('password', '')
    user_type = data.get('type', '').strip()  # 'etudiant' ou 'enseignant'

    if not nom or not email or not password or not user_type:
        return jsonify({"msg": "Champs obligatoires manquants"}), 400

    # Vérifier si email existe déjà
    existing = User.query.filter_by(email=email).first()
    if existing:
        return jsonify({"msg": "Email déjà utilisé"}), 409

    hashed_password = bcrypt.generate_password_hash(password).decode('utf-8')

    new_user = User(
        nom=nom,
        email=email,
        type=user_type,
        password=hashed_password
    )
    db.session.add(new_user)
    db.session.commit()

    return jsonify({
        "msg": "User created successfully",
        "user": {
            "id": new_user.id,
            "nom": new_user.nom,
            "email": new_user.email,
            "type": new_user.type
        }
    }), 201


@users_bp.route('/api/login', methods=['POST'])
def login():
    data = request.get_json() or {}
    email = (data.get('email') or "").strip().lower()
    password = data.get('password') or ""

    if not email or not password:
        return jsonify({"msg": "Email et mot de passe obligatoires"}), 400

    user = User.query.filter_by(email=email).first()
    if not user or not bcrypt.check_password_hash(user.password, password):
        return jsonify({"msg": "Identifiants invalides"}), 401

    # identity = user_id sous forme de string
    access_token = create_access_token(identity=str(user.id))

    return jsonify({
        "access_token": access_token,   # 🟢 pour Android
        "token": access_token,          # 🟣 compatibilité éventuelle avec le frontend web
        "user": {
            "id": user.id,
            "nom": user.nom,
            "email": user.email,
            "type": user.type,
            "image_url": user.image_url
        }
    }), 200



@users_bp.route('/api/users/search', methods=['GET'])
@jwt_required()
def search_users():
    q = request.args.get("q", "").strip().lower()
    if not q:
        return jsonify([])

    users = User.query.filter(User.email.ilike(f"%{q}%")).limit(10).all()
    return jsonify([
        {"id": u.id, "email": u.email, "nom": u.nom}
        for u in users
    ])




@users_bp.route('/api/profile', methods=['GET'])
@jwt_required()
def get_profile():
    user_id = int(get_jwt_identity())
    user = User.query.get_or_404(user_id)

    return jsonify({
        "id": user.id,
        "nom": user.nom,
        "email": user.email,
        "type": user.type,
        "image_url": user.image_url
    }), 200




# --- Mise à jour profil (avec image) ---
@users_bp.route("/api/profile", methods=["PUT"])
@jwt_required()
def update_profile():
    user_id = int(get_jwt_identity())
    user = User.query.get_or_404(user_id)

    try:
        # 1) Champs JSON éventuels
        nom = request.form.get("nom") or request.json.get("nom") if request.is_json else None
        email = request.form.get("email") or request.json.get("email") if request.is_json else None
        new_password = request.form.get("password") or (request.json.get("password") if request.is_json else None)

        if nom:
            user.nom = nom.strip()
        if email:
            user.email = email.strip().lower()
        if new_password:
            user.password = bcrypt.generate_password_hash(new_password).decode("utf-8")

        # 2) Image de profil (optionnelle)
        if "file" in request.files and supabase:
            file = request.files["file"]
            if file and file.filename:
                filename = f"profile_{user_id}_{int(time.time())}_{secure_filename(file.filename)}"
                file_bytes = file.read()

                # Upload vers Supabase
                res = supabase.storage.from_(SUPABASE_BUCKET).upload(filename, file_bytes)
                # Récupérer URL publique
                public_url = supabase.storage.from_(SUPABASE_BUCKET).get_public_url(filename)

                user.image_url = public_url

        db.session.commit()

        return jsonify({
            "msg": "Profil mis à jour",
            "user": {
                "id": user.id,
                "nom": user.nom,
                "email": user.email,
                "type": user.type,
                "image_url": user.image_url
            }
        }), 200

    except Exception as e:
        print("❌ Erreur update_profile:", e)
        return jsonify({"msg": "Erreur serveur", "detail": str(e)}), 500
