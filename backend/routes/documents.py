# routes/documents.py

import time
from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from werkzeug.utils import secure_filename

from supabase_client import supabase
from models import Course, Document, Chapter, db

documents_bp = Blueprint('documents', __name__)

BUCKET_NAME = "resume-docs"


def _get_owned_chapter_or_404(chapter_id: int, user_id: int) -> Chapter | None:
    """
    Retourne le chapitre si l'utilisateur en est bien le propriétaire (via Course.user_id),
    sinon None.
    """
    return (
        Chapter.query
        .join(Course, Chapter.course_id == Course.id)
        .filter(Chapter.id == chapter_id, Course.user_id == user_id)
        .first()
    )


# ========================
# 📥 Upload document
# ========================
@documents_bp.route('/api/chapters/<int:chapter_id>/documents', methods=['POST'])
@jwt_required()
def upload_document(chapter_id):
    user_id = int(get_jwt_identity())

    # Vérifier l'accès au chapitre
    chapter = _get_owned_chapter_or_404(chapter_id, user_id)
    if not chapter:
        return jsonify({"msg": "Chapitre non trouvé ou accès refusé"}), 404

    if 'file' not in request.files:
        return jsonify({"msg": "Fichier manquant"}), 400

    file = request.files['file']
    if not file.filename:
        return jsonify({"msg": "Nom de fichier invalide"}), 400

    description = request.form.get('description', '')

    # Nom de fichier unique & sûr
    original_name = secure_filename(file.filename)
    filename = f"{user_id}_{int(time.time())}_{original_name}"

    try:
        # Lire les bytes du fichier
        file_bytes = file.read()

        # Upload vers Supabase Storage
        response = supabase.storage.from_(BUCKET_NAME).upload(
            path=filename,
            file=file_bytes
        )

        # Certains clients renvoient un objet avec .error
        if hasattr(response, "error") and response.error is not None:
            print("❌ Erreur Supabase (upload):", response.error)
            return jsonify({"msg": "Erreur lors de l'upload du fichier"}), 500

        # Générer l'URL publique
        public_url = supabase.storage.from_(BUCKET_NAME).get_public_url(filename)

        # Enregistrer en base
        doc = Document(
            filename=original_name,
            description=description,
            supabase_url=public_url,
            chapter_id=chapter_id
        )
        db.session.add(doc)
        db.session.commit()

        return jsonify({
            "msg": "Document uploadé",
            "document": {
                "id": doc.id,
                "filename": doc.filename,
                "description": doc.description,
                "url": doc.supabase_url
            }
        }), 201

    except Exception as e:
        print("❌ Erreur Supabase:", e)
        return jsonify({"msg": "Erreur serveur"}), 500


# ========================
# 📄 Obtenir les documents d'un chapitre
# ========================
@documents_bp.route('/api/chapters/<int:chapter_id>/documents', methods=['GET'])
@jwt_required()
def get_documents(chapter_id):
    user_id = int(get_jwt_identity())

    # Vérifier l'accès au chapitre
    chapter = _get_owned_chapter_or_404(chapter_id, user_id)
    if not chapter:
        return jsonify({"msg": "Chapitre introuvable ou accès refusé"}), 404

    docs = Document.query.filter_by(chapter_id=chapter_id).all()
    result = [
        {
            "id": doc.id,
            "filename": doc.filename,
            "description": doc.description,
            "url": doc.supabase_url
        }
        for doc in docs
    ]

    return jsonify(result), 200


# ========================
# 🗑️ Supprimer un document
# ========================
@documents_bp.route('/api/documents/<int:document_id>', methods=['DELETE'])
@jwt_required()
def delete_document(document_id):
    user_id = int(get_jwt_identity())

    doc = Document.query.get(document_id)
    if not doc:
        return jsonify({"msg": "Document introuvable"}), 404

    # Vérifier que l'utilisateur possède le chapitre (via le cours)
    chapter = Chapter.query.get(doc.chapter_id) if doc.chapter_id else None
    if not chapter:
        return jsonify({"msg": "Chapitre associé introuvable"}), 404

    course = Course.query.get(chapter.course_id) if chapter.course_id else None
    if not course or course.user_id != user_id:
        return jsonify({"msg": "Accès refusé"}), 403

    # Supprimer en base
    db.session.delete(doc)
    db.session.commit()

    # (Optionnel) on pourrait aussi supprimer le fichier du bucket Supabase ici

    return jsonify({"msg": "Document supprimé"}), 200


# ========================
# 📖 Obtenir un chapitre (info minimale)
# ========================
@documents_bp.route('/api/chapters/<int:chapter_id>', methods=['GET'])
@jwt_required()
def get_chapter(chapter_id):
    user_id = int(get_jwt_identity())

    chapter = _get_owned_chapter_or_404(chapter_id, user_id)
    if not chapter:
        return jsonify({"msg": "Chapitre introuvable ou accès refusé"}), 404

    return jsonify({
        "id": chapter.id,
        "titre": chapter.titre,
        "course_id": chapter.course_id
    }), 200
