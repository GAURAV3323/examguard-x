
from fastapi import FastAPI, UploadFile, File, HTTPException
from datetime import datetime
from pydantic import BaseModel, Field
from typing import List

from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler
from sklearn.pipeline import make_pipeline

import pymupdf
import io
import re
import numpy as np
import traceback

from sentence_transformers import SentenceTransformer
import faiss


app = FastAPI(
    title="ExamGuard-X AI Service",
    description="AI service for PDF extraction, OCR, leak detection and behavioral anomaly detection",
    version="2.2.0"
)


# =========================================================
# BEHAVIORAL ANOMALY DETECTION MODELS
# =========================================================

class ExamActivityRecord(BaseModel):

    student_id: str = Field(alias="studentId", min_length=1)

    failed_login_attempts: int = Field(
        default=0, alias="failedLoginAttempts", ge=0
    )

    exam_access_count: int = Field(
        default=0, alias="examAccessCount", ge=0
    )

    answer_submission_count: int = Field(
        default=0, alias="answerSubmissionCount", ge=0
    )

    average_submission_interval_seconds: float = Field(
        default=0.0, alias="averageSubmissionIntervalSeconds", ge=0
    )

    ip_change_count: int = Field(
        default=0, alias="ipChangeCount", ge=0
    )

    tab_switch_count: int = Field(
        default=0, alias="tabSwitchCount", ge=0
    )

    session_duration_minutes: float = Field(
        default=0.0, alias="sessionDurationMinutes", ge=0
    )


class AnomalyDetectionRequest(BaseModel):

    records: List[ExamActivityRecord] = Field(
        min_length=5,
        max_length=1000
    )


# =========================================================
# APPLICATION
# =========================================================

ocr_engine = None


# =========================================================
# SEMANTIC LEAK DETECTION MODEL
# =========================================================

semantic_model = None


def get_semantic_model():
    global semantic_model

    if semantic_model is None:
        print("Loading Sentence Transformer model...")
        semantic_model = SentenceTransformer(
            "sentence-transformers/all-MiniLM-L6-v2"
        )
        print("Semantic AI model loaded successfully.")

    return semantic_model


def split_into_chunks(text: str, sentences_per_chunk: int = 4):
    sentences = re.split(r"(?<=[.!?])\\s+", text.strip())
    sentences = [
        sentence.strip()
        for sentence in sentences
        if sentence.strip()
    ]

    if not sentences:
        return [text.strip()] if text.strip() else []

    return [
        " ".join(sentences[i:i + sentences_per_chunk])
        for i in range(0, len(sentences), sentences_per_chunk)
    ]


def calculate_semantic_similarity(original_text: str, suspected_text: str):
    model = get_semantic_model()

    original_chunks = split_into_chunks(original_text)
    suspected_chunks = split_into_chunks(suspected_text)

    if not original_chunks or not suspected_chunks:
        raise ValueError("Unable to create text chunks for comparison.")

    original_embeddings = model.encode(
        original_chunks,
        convert_to_numpy=True,
        normalize_embeddings=True
    ).astype("float32")

    suspected_embeddings = model.encode(
        suspected_chunks,
        convert_to_numpy=True,
        normalize_embeddings=True
    ).astype("float32")

    dimension = original_embeddings.shape[1]
    index = faiss.IndexFlatIP(dimension)
    index.add(original_embeddings)

    similarities, matched_indices = index.search(
        suspected_embeddings,
        1
    )

    best_matches = similarities[:, 0]
    semantic_similarity = float(np.mean(best_matches))

    semantic_percentage = round(
        max(0.0, min(100.0, semantic_similarity * 100)),
        2
    )

    return {
        "semanticSimilarityPercentage": semantic_percentage,
        "matchedChunks": int(np.sum(best_matches >= 0.75)),
        "totalSuspectedChunks": len(suspected_chunks),
        "matchingDetails": [
            {
                "suspectedChunk": i + 1,
                "matchedOriginalChunk": int(matched_indices[i][0]) + 1,
                "similarityPercentage": round(
                    max(0.0, float(best_matches[i])) * 100,
                    2
                )
            }
            for i in range(len(suspected_chunks))
        ]
    }



def get_ocr_engine():

    global ocr_engine

    if ocr_engine is None:

        from paddleocr import PaddleOCR

        print("Initializing PaddleOCR...")

        ocr_engine = PaddleOCR(
            lang="en",
            use_doc_orientation_classify=False,
            use_doc_unwarping=False,
            use_textline_orientation=False
        )

        print("PaddleOCR initialized successfully.")

    return ocr_engine


@app.get("/")
def home():

    return {
        "project": "ExamGuard-X",
        "service": "AI Service",
        "status": "UP",
        "version": "2.2.0"
    }


@app.get("/health")
def health():

    return {
        "service": "ExamGuard-X AI",
        "status": "UP",
        "timestamp": datetime.now().isoformat()
    }


# =========================================================
# OCR FUNCTIONS
# =========================================================

def get_ocr_text(image_array):

    engine = get_ocr_engine()

    results = engine.predict(input=image_array)

    extracted_lines = []

    for result in results:

        data = getattr(result, "json", result)

        if callable(data):
            data = data()

        if isinstance(data, dict) and "res" in data:
            data = data["res"]

        if isinstance(data, dict):

            recognized_text = data.get("rec_texts", [])

            if isinstance(recognized_text, list):

                extracted_lines.extend(
                    str(line).strip()
                    for line in recognized_text
                    if str(line).strip()
                )

    return "\n".join(extracted_lines)


def extract_pdf_text(content: bytes):

    document = pymupdf.open(
        stream=io.BytesIO(content),
        filetype="pdf"
    )

    extracted_pages = []
    extraction_methods = set()

    try:

        total_pages = len(document)

        for page_number, page in enumerate(document, start=1):

            print(f"Processing PDF page {page_number}/{total_pages}")

            page_text = page.get_text().strip()

            if len(page_text) < 30:

                print(f"Using PaddleOCR on page {page_number}")

                pixmap = page.get_pixmap(
                    dpi=200,
                    colorspace=pymupdf.csRGB,
                    alpha=False
                )

                image_array = np.frombuffer(
                    pixmap.samples,
                    dtype=np.uint8
                ).reshape(
                    pixmap.height,
                    pixmap.width,
                    3
                )

                ocr_text = get_ocr_text(image_array)

                if ocr_text.strip():

                    page_text = ocr_text
                    extraction_methods.add("PaddleOCR")

                elif page_text:

                    extraction_methods.add("PDF Text Extraction")

                else:

                    extraction_methods.add("PaddleOCR")

            else:

                extraction_methods.add("PDF Text Extraction")

            extracted_pages.append(
                f"\n--- Page {page_number} ---\n{page_text}"
            )

        extracted_text = "\n".join(extracted_pages).strip()

        if not extraction_methods:
            extraction_methods.add("PDF Text Extraction")

        if len(extraction_methods) > 1:

            extraction_method = (
                "PDF Text Extraction + PaddleOCR"
            )

        else:

            extraction_method = next(iter(extraction_methods))

        return (
            extracted_text,
            total_pages,
            extraction_method
        )

    finally:

        document.close()


def validate_pdf(file: UploadFile, content: bytes):

    if not file.filename or not file.filename.lower().endswith(".pdf"):

        raise HTTPException(
            status_code=400,
            detail="Only PDF files are allowed"
        )

    if len(content) == 0:

        raise HTTPException(
            status_code=400,
            detail="Uploaded PDF is empty"
        )

    if len(content) > 10 * 1024 * 1024:

        raise HTTPException(
            status_code=413,
            detail="PDF size must not exceed 10 MB"
        )

    if not content.startswith(b"%PDF-"):

        raise HTTPException(
            status_code=400,
            detail="Invalid PDF file"
        )


# =========================================================
# PDF EXTRACTION API
# =========================================================

@app.post("/api/ai/extract-pdf")
async def extract_pdf(file: UploadFile = File(...)):

    content = await file.read()

    try:

        validate_pdf(file, content)

        (
            extracted_text,
            total_pages,
            extraction_method
        ) = extract_pdf_text(content)

        if not extracted_text:

            return {
                "success": True,
                "message": "No readable text found in the PDF",
                "totalPages": total_pages,
                "extractedText": "",
                "extractionMethod": extraction_method
            }

        return {
            "success": True,
            "message": "PDF text extracted successfully",
            "totalPages": total_pages,
            "extractedText": extracted_text,
            "extractionMethod": extraction_method
        }

    except HTTPException:
        raise

    except Exception as e:

        print("\nPDF EXTRACTION ERROR:", str(e))
        traceback.print_exc()

        raise HTTPException(
            status_code=500,
            detail="Unable to extract PDF text. Check the AI service console."
        )

    finally:

        await file.close()


# =========================================================
# QUESTION PAPER LEAK DETECTION API
# =========================================================

@app.post("/api/ai/detect-leak")
async def detect_leak(
        original_file: UploadFile = File(...),
        suspected_file: UploadFile = File(...)
):

    original_content = await original_file.read()
    suspected_content = await suspected_file.read()

    try:

        validate_pdf(original_file, original_content)
        validate_pdf(suspected_file, suspected_content)

        (
            original_text,
            original_pages,
            original_method
        ) = extract_pdf_text(original_content)

        (
            suspected_text,
            suspected_pages,
            suspected_method
        ) = extract_pdf_text(suspected_content)

        if not original_text or not suspected_text:

            raise HTTPException(
                status_code=422,
                detail="Unable to extract readable text from one or both PDFs."
            )

        clean_original = re.sub(
            r"\s+", " ", original_text
        ).strip()

        clean_suspected = re.sub(
            r"\s+", " ", suspected_text
        ).strip()

        vectorizer = TfidfVectorizer(
            lowercase=True,
            stop_words="english",
            ngram_range=(1, 2)
        )

        vectors = vectorizer.fit_transform([
            clean_original,
            clean_suspected
        ])

        similarity = cosine_similarity(
            vectors[0:1],
            vectors[1:2]
        )[0][0]

        similarity_percentage = round(
            float(similarity) * 100,
            2
        )

        if similarity_percentage >= 75:
            risk_level = "HIGH"

        elif similarity_percentage >= 40:
            risk_level = "MEDIUM"

        else:
            risk_level = "LOW"

        detection_method = (
            "TF-IDF and Cosine Similarity with PaddleOCR"
            if (
                    "PaddleOCR" in original_method
                    or "PaddleOCR" in suspected_method
            )
            else "TF-IDF and Cosine Similarity"
        )

        return {
            "success": True,
            "detectionType": detection_method,
            "similarityPercentage": similarity_percentage,
            "riskLevel": risk_level,
            "potentialLeakDetected": similarity_percentage >= 75,
            "originalPages": original_pages,
            "suspectedPages": suspected_pages,
            "originalExtractionMethod": original_method,
            "suspectedExtractionMethod": suspected_method,
            "message": "Document comparison completed"
        }

    except HTTPException:
        raise

    except ValueError as e:

        print("\nLEAK DETECTION VALUE ERROR:", str(e))
        traceback.print_exc()

        raise HTTPException(
            status_code=422,
            detail=str(e)
        )

    except Exception as e:

        print("\nLEAK DETECTION ERROR:", str(e))
        traceback.print_exc()

        raise HTTPException(
            status_code=500,
            detail="Unable to compare PDFs. Check the AI service console."
        )

    finally:

        await original_file.close()
        await suspected_file.close()


# =========================================================
# ISOLATION FOREST BEHAVIORAL ANOMALY DETECTION
# =========================================================

@app.post("/api/ai/detect-anomalies")
def detect_anomalies(request: AnomalyDetectionRequest):

    try:

        records = request.records

        if len(records) < 5:

            raise HTTPException(
                status_code=422,
                detail="At least 5 activity records are required."
            )

        feature_matrix = np.array([
            [
                record.failed_login_attempts,
                record.exam_access_count,
                record.answer_submission_count,
                record.average_submission_interval_seconds,
                record.ip_change_count,
                record.tab_switch_count,
                record.session_duration_minutes
            ]
            for record in records
        ], dtype=float)

        # Standardize activity features and train Isolation Forest.
        model = make_pipeline(
            StandardScaler(),
            IsolationForest(
                n_estimators=150,
                contamination="auto",
                random_state=42
            )
        )

        predictions = model.fit_predict(feature_matrix)

        # Lower decision function values indicate more unusual records.
        decision_scores = model.decision_function(feature_matrix)

        results = []

        for index, record in enumerate(records):

            is_anomaly = int(predictions[index]) == -1

            results.append({

                "studentId": record.student_id,

                "anomalyDetected": is_anomaly,

                "riskLevel": (
                    "HIGH" if is_anomaly else "LOW"
                ),

                "anomalyScore": round(
                    float(-decision_scores[index]), 4
                ),

                "activity": {
                    "failedLoginAttempts": record.failed_login_attempts,
                    "examAccessCount": record.exam_access_count,
                    "answerSubmissionCount": record.answer_submission_count,
                    "averageSubmissionIntervalSeconds":
                        record.average_submission_interval_seconds,
                    "ipChangeCount": record.ip_change_count,
                    "tabSwitchCount": record.tab_switch_count,
                    "sessionDurationMinutes":
                        record.session_duration_minutes
                }

            })

        anomaly_count = sum(
            1 for item in results
            if item["anomalyDetected"]
        )

        return {

            "success": True,

            "detectionMethod": "Isolation Forest",

            "totalRecords": len(records),

            "anomaliesDetected": anomaly_count,

            "normalRecords": len(records) - anomaly_count,

            "results": results,

            "message": "Behavioral anomaly analysis completed"

        }

    except HTTPException:
        raise

    except Exception as e:

        print("\nANOMALY DETECTION ERROR:", str(e))
        traceback.print_exc()

        raise HTTPException(
            status_code=500,
            detail="Unable to perform behavioral anomaly detection."
        )


# =========================================================
# SEMANTIC QUESTION PAPER LEAK DETECTION
# SENTENCE TRANSFORMERS + FAISS
# =========================================================

@app.post("/api/ai/detect-semantic-leak")
async def detect_semantic_leak(
        original_file: UploadFile = File(...),
        suspected_file: UploadFile = File(...)
):
    original_content = await original_file.read()
    suspected_content = await suspected_file.read()

    try:
        validate_pdf(original_file, original_content)
        validate_pdf(suspected_file, suspected_content)

        (
            original_text,
            original_pages,
            original_method
        ) = extract_pdf_text(original_content)

        (
            suspected_text,
            suspected_pages,
            suspected_method
        ) = extract_pdf_text(suspected_content)

        if not original_text or not suspected_text:
            raise HTTPException(
                status_code=422,
                detail="Unable to extract readable text from one or both PDFs."
            )

        result = calculate_semantic_similarity(
            original_text,
            suspected_text
        )

        similarity = result["semanticSimilarityPercentage"]

        if similarity >= 80:
            risk_level = "HIGH"
        elif similarity >= 60:
            risk_level = "MEDIUM"
        else:
            risk_level = "LOW"

        return {
            "success": True,
            "detectionMethod": "Sentence Transformers + FAISS",
            "semanticSimilarityPercentage": similarity,
            "riskLevel": risk_level,
            "potentialLeakDetected": similarity >= 80,
            "matchedChunks": result["matchedChunks"],
            "totalSuspectedChunks": result["totalSuspectedChunks"],
            "matchingDetails": result["matchingDetails"],
            "originalPages": original_pages,
            "suspectedPages": suspected_pages,
            "originalExtractionMethod": original_method,
            "suspectedExtractionMethod": suspected_method,
            "message": "Semantic document comparison completed"
        }

    except HTTPException:
        raise

    except ValueError as e:
        print("\nSEMANTIC LEAK DETECTION VALUE ERROR:", str(e))
        traceback.print_exc()
        raise HTTPException(
            status_code=422,
            detail=str(e)
        )

    except Exception as e:
        print("\nSEMANTIC LEAK DETECTION ERROR:", str(e))
        traceback.print_exc()
        raise HTTPException(
            status_code=500,
            detail="Unable to perform semantic leak detection. Check the AI service console."
        )

    finally:
        await original_file.close()
        await suspected_file.close()
