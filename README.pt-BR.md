# Truth — ASCII Horror

Uma animação ASCII em Java: uma figura sentada, em preto e branco, com mãos que surgem devagar por trás dela e se multiplicam pela tela enquanto o olho na barriga se abre. Cada quadro é renderizado ao vivo a partir de camadas de caracteres.

> Fan art inspirada em *Fullmetal Alchemist*. Este projeto não tem afiliação nem aval dos criadores ou detentores dos direitos da série.

## Recursos

- **Renderização puramente ASCII.** Cada quadro é desenhado com os caracteres ` .,:;+=*#%@`, em tons de cinza sobre fundo preto.
- **Sequência de 14 segundos:**
  - o olho começa fechado, surge uma fenda e ele se abre devagar;
  - as mãos crescem por trás da figura em ondas até cercá-la;
  - as mãos continuam balançando e se curvando ao redor do centro.
- **Arte em camadas.** A cena é dividida em cinco camadas (`body`, `closed`, `eye`, `shadow`, `time`), guardadas como texto na biblioteca `ascii-assets`.
- **Só a biblioteca padrão.** Java puro (Swing/AWT), sem dependências externas.

## Estrutura do projeto

```
truth.java                         # animação e janela
lib/ascii-assets.jar               # biblioteca de camadas compilada
biblioteca/ascii/assets/
├── AsciiAssets.java               # carregador das camadas de texto
└── data/                          # as cinco camadas, 192 × 151 caracteres cada
```

## Requisitos

- Java 17 ou mais recente

## Como rodar

**Windows (PowerShell / CMD):**

```bash
javac -cp lib/ascii-assets.jar truth.java
java -cp "lib/ascii-assets.jar;." truth
```

**Linux / macOS:**

```bash
javac -cp lib/ascii-assets.jar truth.java
java -cp "lib/ascii-assets.jar:." truth
```

## Controles

| Tecla    | Ação                       |
|----------|----------------------------|
| `R`      | Reinicia a animação        |
| `Espaço` | Pausa / continua           |
| `F`      | Liga/desliga a tela cheia  |
| `ESC`    | Sai                        |

## Modos extras

```bash
# Salva um quadro (tempo em segundos) como PNG
java -cp "lib/ascii-assets.jar;." truth --frame 8 quadro.png

# Exporta a sequência inteira em vídeo com o ffmpeg (60 fps, 768 × 1006)
java -cp "lib/ascii-assets.jar;." truth --video | ffmpeg -f rawvideo -pix_fmt bgr24 -s 768x1006 -r 60 -i - truth.mp4
```

## Recompilando a biblioteca de camadas

Se você editar as camadas em `biblioteca/ascii/assets/data/` ou o carregador, gere o jar de novo:

```bash
cd biblioteca
javac -d ../build ascii/assets/AsciiAssets.java
cp -r ascii/assets/data ../build/ascii/assets/
jar cf ../lib/ascii-assets.jar -C ../build .
```

## Ajustes

| Constante  | Padrão | O que faz                                |
|------------|--------|------------------------------------------|
| `DURATION` | `14`   | Duração da sequência em segundos         |
| `SWAY`     | `6.0`  | Quanto as mãos balançam                  |
| `SPEED`    | `1.0`  | Velocidade do movimento das mãos         |
| `FPS`      | `60`   | Quadros por segundo na janela            |
