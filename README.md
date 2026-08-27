# 📈 QuantSphereX — AI-Powered Market Intelligence

### *Turn your smartphone camera into a financial intelligence engine.*

QuantSphereX is a **phone-first AI fintech application** built for the **iQOO Hackathon 2026**. It captures financial news, extracts market intelligence using an LLM, validates companies with live Yahoo Finance data, retrieves similar historical market events, and generates an explainable **Digital Twin** for investors.

---

## 🚀 Why QuantSphereX?

Retail investors consume thousands of headlines every day, but most financial apps only show prices—they don't explain **market impact**.

QuantSphereX solves this by transforming any financial article into structured, real-time market intelligence.

**Scan → Understand → Validate → Compare → Explain**

---

## ✨ Core Features

### 📷 AI Market Lens

* Scan newspapers, PDFs, or screenshots using CameraX
* ML Kit OCR extracts financial text
* LLM identifies company, event, and sentiment

### 📊 Live Market Dashboard

* Live NIFTY & Sensex
* Real-time stock prices
* Dynamic watchlist
* Market movers

### 🧠 Quant AI Analysis

* Company detection from OCR
* Event classification
* Sentiment reasoning
* Explainable AI verdict

### 🕒 Market Memory

* Matches the scanned event with historical market events
* Retrieves similar scenarios
* Prevents LLM hallucination by using verified historical data

### 🛰 Quant Impact Radar

Five-dimensional market visualization:

* Historical Similarity
* News Sentiment
* Price Momentum
* Sector Strength
* Volume Confidence

### 🟩 Sector HeatMap

* Live sector performance
* Banking, IT, Auto, FMCG, Pharma, Energy
* Premium Groww-inspired UI

---

## 🏗 Architecture

```text
             CameraX
                 │
            ML Kit OCR
                 │
        LLM Entity Extraction
                 │
      Company + Event + Sentiment
                 │
      Yahoo Finance Validation
                 │
        Live Market Data
                 │
      Historical Market Memory
                 │
      Quant Impact Engine
                 │
        LLM Explanation
                 │
          Digital Twin
```

---

## 🧩 Tech Stack

| Layer                | Technology           |
| -------------------- | -------------------- |
| Language             | Kotlin               |
| UI                   | Jetpack Compose      |
| Architecture         | MVVM                 |
| Dependency Injection | Hilt                 |
| OCR                  | Google ML Kit        |
| AI                   | Groq (Llama 3.3 70B) |
| Market Data          | Yahoo Finance API    |
| Networking           | Retrofit             |
| Async                | Kotlin Coroutines    |
| State                | StateFlow            |

---

## 🎯 AI Pipeline

1. User scans a financial article.
2. OCR extracts raw text.
3. LLM identifies the company and event.
4. Yahoo Finance validates the trading symbol.
5. Live market data is fetched.
6. Historical events are retrieved from Market Memory.
7. Quant Impact Engine computes the score.
8. LLM explains the reasoning.
9. Digital Twin visualizes the opportunity.

---

## 📱 Screens

* 🏠 Home Dashboard
* 📷 AI Market Lens
* 📊 Quant Analysis
* 🧠 Market Memory
* 🛰 Quant Impact Radar
* 🟩 Sector HeatMap
* ⭐ AI Picks

---

## 💡 What Makes It Different?

Unlike traditional stock apps, QuantSphereX does **not** rely solely on prices.

It combines:

* Visual AI (OCR)
* Large Language Models
* Live Financial Data
* Historical Market Memory
* Explainable Quantitative Analysis

to produce a transparent market-impact simulation.

---

## 🔒 Reliability

* Live Yahoo Finance validation
* No hardcoded financial metrics
* Verified historical events only
* Explainable AI reasoning
* Graceful handling of unavailable data (`N/A`)

---

## 🛣 Future Roadmap

* Portfolio Intelligence
* AI Best Pick Engine
* Smart Stock Search
* Personalized Market Alerts
* On-device LLM support

---

## 👨‍💻 Built For

**iQOO Hackathon 2026**

> *A phone-first AI product that transforms financial news into actionable market intelligence.*

---

### ⭐ If you like this project, consider giving it a star on GitHub!
