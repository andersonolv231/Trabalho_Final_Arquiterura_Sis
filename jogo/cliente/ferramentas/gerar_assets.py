"""Gera as imagens e os sons do jogo em jogo/cliente/assets.

Todos os recursos são desenhados e sintetizados por este script, então não há
questão de licença de terceiros. Para regenerar (precisa de Python 3 e Pillow):

    pip install pillow
    python ferramentas/gerar_assets.py
"""
import math
import os
import random
import struct
import wave

from PIL import Image, ImageDraw

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
TAM = 64


def nova():
    return Image.new("RGBA", (TAM, TAM), (0, 0, 0, 0))


def salvar(img, nome):
    pasta = os.path.join(RAIZ, "imagens")
    os.makedirs(pasta, exist_ok=True)
    img.save(os.path.join(pasta, nome))


def nave():
    img = nova()
    d = ImageDraw.Draw(img)
    d.polygon([(32, 4), (52, 50), (32, 40), (12, 50)], fill=(90, 200, 255), outline=(220, 245, 255))
    d.ellipse([26, 18, 38, 30], fill=(20, 40, 80), outline=(220, 245, 255))
    d.polygon([(24, 46), (32, 60), (40, 46)], fill=(255, 150, 40))
    return img


def pessoa(cor_corpo, cor_detalhe, capacete=False):
    img = nova()
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([20, 30, 44, 58], radius=8, fill=cor_corpo)
    d.ellipse([22, 8, 42, 28], fill=(240, 200, 160))
    if capacete:
        d.ellipse([18, 4, 46, 32], outline=(230, 230, 255), width=3)
    d.rectangle([28, 36, 36, 44], fill=cor_detalhe)
    return img


def asteroide():
    img = nova()
    d = ImageDraw.Draw(img)
    gerador = random.Random(7)
    pontos = []
    for i in range(12):
        ang = 2 * math.pi * i / 12
        r = 22 + gerador.randint(-5, 5)
        pontos.append((32 + r * math.cos(ang), 32 + r * math.sin(ang)))
    d.polygon(pontos, fill=(120, 110, 100), outline=(180, 170, 160))
    for x, y, r in [(24, 26, 5), (38, 38, 4), (36, 22, 3)]:
        d.ellipse([x - r, y - r, x + r, y + r], fill=(90, 82, 75))
    return img


def inimigo():
    img = nova()
    d = ImageDraw.Draw(img)
    d.ellipse([8, 24, 56, 44], fill=(200, 40, 50), outline=(255, 120, 120))
    d.ellipse([20, 14, 44, 34], fill=(255, 90, 90))
    for x in (18, 32, 46):
        d.ellipse([x - 3, 34, x + 3, 40], fill=(255, 230, 80))
    return img


def plataforma():
    img = nova()
    d = ImageDraw.Draw(img)
    d.ellipse([6, 22, 58, 50], fill=(50, 80, 200), outline=(150, 180, 255), width=2)
    d.text((26, 28), "L", fill=(255, 255, 255))
    return img


def combustivel():
    img = nova()
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([18, 10, 46, 56], radius=6, fill=(255, 150, 30), outline=(255, 220, 120), width=2)
    d.rectangle([26, 4, 38, 10], fill=(200, 110, 20))
    d.polygon([(34, 18), (24, 36), (32, 36), (28, 50), (40, 30), (32, 30)], fill=(255, 250, 200))
    return img


def tom(nome, notas, volume=0.4, taxa=22050):
    """notas: lista de (frequência em Hz, duração em segundos); frequência 0 é silêncio."""
    pasta = os.path.join(RAIZ, "sons")
    os.makedirs(pasta, exist_ok=True)
    amostras = []
    for freq, dur in notas:
        n = int(taxa * dur)
        for i in range(n):
            envelope = min(1.0, i / (0.01 * taxa)) * min(1.0, (n - i) / (0.02 * taxa))
            valor = math.sin(2 * math.pi * freq * i / taxa) if freq > 0 else 0.0
            amostras.append(int(32767 * volume * envelope * valor))
    with wave.open(os.path.join(pasta, nome), "wb") as arquivo:
        arquivo.setnchannels(1)
        arquivo.setsampwidth(2)
        arquivo.setframerate(taxa)
        arquivo.writeframes(b"".join(struct.pack("<h", a) for a in amostras))


def ruido(nome, dur=0.35, volume=0.5, taxa=22050):
    pasta = os.path.join(RAIZ, "sons")
    gerador = random.Random(3)
    n = int(taxa * dur)
    with wave.open(os.path.join(pasta, nome), "wb") as arquivo:
        arquivo.setnchannels(1)
        arquivo.setsampwidth(2)
        arquivo.setframerate(taxa)
        quadros = []
        for i in range(n):
            envelope = (1 - i / n) ** 2
            quadros.append(struct.pack("<h", int(32767 * volume * envelope * gerador.uniform(-1, 1))))
        arquivo.writeframes(b"".join(quadros))


if __name__ == "__main__":
    salvar(nave(), "nave.png")
    salvar(pessoa((130, 80, 200), (255, 255, 255)), "professor.png")
    salvar(pessoa((120, 200, 40), (255, 200, 0)), "engenheiro.png")
    salvar(pessoa((230, 190, 40), (40, 80, 200), capacete=True), "astronauta.png")
    salvar(asteroide(), "asteroide.png")
    salvar(inimigo(), "inimigo.png")
    salvar(plataforma(), "plataforma.png")
    salvar(combustivel(), "combustivel.png")
    tom("embarque.wav", [(660, 0.08), (990, 0.12)])
    tom("combustivel.wav", [(520, 0.06), (780, 0.06), (1040, 0.1)])
    tom("vitoria.wav", [(523, 0.12), (659, 0.12), (784, 0.12), (1047, 0.3)])
    tom("derrota.wav", [(392, 0.2), (330, 0.2), (262, 0.4)])
    ruido("colisao.wav")
    print("Recursos gerados em", os.path.abspath(RAIZ))
