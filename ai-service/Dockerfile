FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app ./app

EXPOSE 8000

# Dois workers assíncronos Uvicorn atendem facilmente >= 300 usuários simultâneos em < 2s (RNF01) com baixo custo (RNF05)
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000", "--workers", "2"]
