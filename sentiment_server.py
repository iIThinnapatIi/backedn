# sentiment_server.py
from fastapi import FastAPI
from pydantic import BaseModel
from transformers import (
    AutoTokenizer,
    AutoModelForSequenceClassification,
    T5ForConditionalGeneration,
    AutoModelForSeq2SeqLM,
)
import torch

app = FastAPI()

device = "cuda" if torch.cuda.is_available() else "cpu"

# ----- 1) โมเดล sentiment เร็ว: WangchanBERTa -----
SENT_MODEL_NAME = "poom-sci/WangchanBERTa-finetuned-sentiment"
sent_tokenizer = AutoTokenizer.from_pretrained(SENT_MODEL_NAME)
sent_model = AutoModelForSequenceClassification.from_pretrained(SENT_MODEL_NAME).to(device)
sent_model.eval()
id2label = sent_model.config.id2label

# ----- 2) โมเดล ABSA: ThaiT5 -----
ABSA_MODEL_NAME = "sivakornboonnet/thait5-absa-thai"
absa_tokenizer = AutoTokenizer.from_pretrained(ABSA_MODEL_NAME)
# บาง repo ใช้ T5ForConditionalGeneration บางอันใช้ AutoModelForSeq2SeqLM
absa_model = AutoModelForSeq2SeqLM.from_pretrained(ABSA_MODEL_NAME).to(device)
absa_model.eval()

class TextRequest(BaseModel):
    text: str

@app.post("/sentiment/quick")
def quick_sentiment(req: TextRequest):
    inputs = sent_tokenizer(
        req.text,
        return_tensors="pt",
        truncation=True,
        max_length=256
    ).to(device)

    with torch.no_grad():
        outputs = sent_model(**inputs)
        probs = torch.nn.functional.softmax(outputs.logits, dim=-1)
        score, idx = torch.max(probs, dim=-1)

    label = id2label[int(idx)]
    return {
        "label": label,         # เช่น POSITIVE / NEGATIVE / NEUTRAL
        "score": float(score),  # confidence 0-1
    }

@app.post("/sentiment/absa")
def absa(req: TextRequest):
    # ส่วนนี้แล้วแต่ว่าโมเดลนั้นออกแบบ prompt ยังไง
    # รอบแรกให้ส่ง plain text เข้าไปก่อน แล้วอ่านผลที่โมเดลตอบออกมา
    inputs = absa_tokenizer(
        req.text,
        return_tensors="pt",
        truncation=True,
        max_length=512
    ).to(device)

    with torch.no_grad():
        output_ids = absa_model.generate(
            **inputs,
            max_length=128,
            num_beams=4
        )

    output_text = absa_tokenizer.decode(output_ids[0], skip_special_tokens=True)

    return {
        "raw": output_text  # ข้อความที่อธิบายแง่มุม/อารมณ์ (ให้ backend/หน้าเว็บไป parse ต่อ)
    }
