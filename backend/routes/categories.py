# routes/categories.py
from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required
from extensions import db
from models import Category
from seeds.default_categories import DEFAULT_CATEGORIES

categories_bp = Blueprint('categories', __name__, url_prefix='/api/categories')


def _to_dict(c: Category):
    return {
        "id": c.id,
        "name": c.name,
        "description": c.description,
        "image_url": c.image_url
    }


# =========================
# GET /api/categories
# =========================
@categories_bp.get('')
@jwt_required(optional=True)
def list_categories():
    """
    Retourne toutes les catégories.
    - Accessible même sans token (optional=True)
    - Android friendly
    """
    items = Category.query.order_by(Category.name.asc()).all()

    if not items:
        return jsonify([
            {"id": None, **cat}
            for cat in DEFAULT_CATEGORIES
        ]), 200

    return jsonify([_to_dict(c) for c in items]), 200


# =========================
# POST /api/categories
# =========================
@categories_bp.post('')
@jwt_required()   # ⚠️ Ici token obligatoire
def create_category():
    data = request.get_json() or {}

    name = (data.get("name") or "").strip()
    if not name:
        return jsonify({"msg": "Le champ 'name' est requis"}), 400

    c = Category(
        name=name,
        description=data.get('description'),
        image_url=data.get('image_url')
    )

    db.session.add(c)
    db.session.commit()

    return jsonify({"id": c.id, "msg": "Catégorie créée"}), 201


# =========================
# POST /api/categories/seed
# =========================
@categories_bp.post('/seed')
@jwt_required()   # tu peux retirer si tu veux
def seed_categories():
    created = 0
    for s in DEFAULT_CATEGORIES:
        if not Category.query.filter_by(name=s["name"]).first():
            db.session.add(Category(**s))
            created += 1

    if created:
        db.session.commit()

    return jsonify({"created": created}), 200
