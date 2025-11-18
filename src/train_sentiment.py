import pandas as pd
from datasets import Dataset
from transformers import (
    AutoTokenizer,
    AutoModelForSequenceClassification,
    TrainingArguments,
    Trainer
)
import numpy as np
from sklearn.model_selection import train_test_split
import evaluate

# 1) โหลดข้อมูลที่ export จาก DB
df = pd.read_csv("labels.csv")  # columns: text, new_label

label2id = {"negative": 0, "neutral": 1, "positive": 2}
id2label = {v: k for k, v in label2id.items()}
df = df[df["new_label"].isin(label2id.keys())].copy()
df["label"] = df["new_label"].map(label2id)

train_df, valid_df = train_test_split(df, test_size=0.1, random_state=42)

train_ds = Dataset.from_pandas(train_df[["text", "label"]])
valid_ds = Dataset.from_pandas(valid_df[["text", "label"]])

# 2) ใช้โมเดล base เดิมของคุณ (เปลี่ยนเป็นชื่อจริง)
MODEL_NAME = "wangchanberta-base-wiki-newmm"  # หรือโมเดลไทยที่คุณเริ่มต้นใช้

tokenizer = AutoTokenizer.from_pretrained(MODEL_NAME)

def tokenize_fn(batch):
    return tokenizer(
        batch["text"],
        truncation=True,
        padding="max_length",
        max_length=128,
    )

train_ds = train_ds.map(tokenize_fn, batched=True)
valid_ds = valid_ds.map(tokenize_fn, batched=True)

train_ds = train_ds.remove_columns(["text"])
valid_ds = valid_ds.remove_columns(["text"])

train_ds.set_format("torch")
valid_ds.set_format("torch")

# 3) โมเดล
model = AutoModelForSequenceClassification.from_pretrained(
    MODEL_NAME,
    num_labels=3,
    id2label=id2label,
    label2id=label2id,
)

# metric
accuracy = evaluate.load("accuracy")

def compute_metrics(eval_pred):
    logits, labels = eval_pred
    preds = np.argmax(logits, axis=-1)
    return {"accuracy": accuracy.compute(predictions=preds, references=labels)["accuracy"]}

# 4) config เทรน
args = TrainingArguments(
    output_dir="./model_out",
    learning_rate=2e-5,
    per_device_train_batch_size=16,
    per_device_eval_batch_size=32,
    num_train_epochs=3,
    weight_decay=0.01,
    evaluation_strategy="epoch",
    save_strategy="epoch",
    logging_steps=50,
)

trainer = Trainer(
    model=model,
    args=args,
    train_dataset=train_ds,
    eval_dataset=valid_ds,
    tokenizer=tokenizer,
    compute_metrics=compute_metrics,
)

trainer.train()

# 5) เซฟโมเดล/โทเคไนเซอร์
model.save_pretrained("./model_out")
tokenizer.save_pretrained("./model_out")

print("Finished training, saved to ./model_out")