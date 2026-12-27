# Procedural Metroid Game — libGDX

Versão em Java/libGDX do jogo de plataforma com fases procedurais que está em `../game` (JavaScript).
O comportamento é o mesmo: mesma física, mesmo gerador, mesmo solver. **A mesma seed gera exatamente a
mesma fase nas duas versões** (tiles, ponto A, ponto B e a solução do solver).

## Requisitos

- JDK 17 ou mais novo (testado com o JDK 21).
- Internet na primeira compilação, para o Gradle baixar o libGDX (1.14.2).

Não há assets: a fonte é a LSans-15 que vem dentro do libGDX, convertida para preto e branco ao carregar.

## Como rodar

```sh
./gradlew lwjgl3:run                                  # tela cheia, seed aleatória
./gradlew lwjgl3:run --args="--seed=123"              # seed fixa
./gradlew lwjgl3:run --args="--seed=abc --windowed"   # janela 1280 × 720
./gradlew lwjgl3:dist                                 # jar executável em lwjgl3/build/libs/
java -jar lwjgl3/build/libs/procedural-map-game-1.0.0.jar --seed=42
```

No Windows, use `gradlew.bat` no lugar de `./gradlew`.

## Controles

| Tecla                   | Ação                                  |
|-------------------------|---------------------------------------|
| Seta esquerda           | esquerda                              |
| Seta direita            | direita                               |
| Espaço / seta para cima | pular (de novo no ar = pulo duplo)    |
| F2                      | abre/fecha o painel (e pausa o jogo)  |

O painel do **F2** mostra seed, tempo, modo e dados da geração, e tem o campo de seed e os botões
**Gerar**, **Reiniciar a fase**, **Nova seed aleatória**, **Demo (solver)** e **Sair do jogo**. Em
tela cheia, é por ele que se sai do jogo.

A imagem usa escala inteira: o maior fator que ainda mostra pelo menos 480 × 272 px de jogo. A área
visível cresce para preencher a tela sem bordas.

## Módulos

```
libgdx_procedural_map_game/
  engine/   Java puro, sem libGDX: física, gerador, solver e a API Game (headless)
  core/     o jogo em libGDX: tela, renderização, entrada, interface
  lwjgl3/   lançador desktop (LWJGL3)
```

O `engine` não depende do libGDX e pode ser usado sozinho, por exemplo num ambiente de treino de RL
em Java.

### engine — `com.proceduralmap.engine`

| Pacote       | Responsabilidade |
|--------------|------------------|
| `random`     | `SeedHash` (FNV-1a + avalanche) e `Rng` (mulberry32), idênticos aos do JS |
| `world`      | `TileMap` (grade imutável), `Rect`, `SpawnPoint`, `LevelGeometry` |
| `physics`    | `Action`, `ActionSequence`, `Player`, `PlayerPhysics.step()` (a única função de física), constantes |
| `solver`     | `LevelSolver` (BFS sobre macro-ações + checagem de soft-lock), `SolutionVerifier` |
| `level`      | `Level` (a fase pronta), `RoomGrid`, `RoomInfo`, `RoomCoord`, `RoomKind`, `Direction` |
| `generation` | `LevelGenerator` (tentativas), `LayoutGenerator` (caminho e ramos), `RoomPlanner` com `StairPlanner`, `FloorPlanner` e `FloatingPlatformPlanner`, `RoomCarver`, `LevelBuilder` |
| `game`       | `Game` (`reset` / `restart` / `step`), `GameOptions`, `GameState`, `StepResult` |

### core — `com.proceduralmap.client`

| Pacote    | Responsabilidade |
|-----------|------------------|
| `app`     | `ProceduralMapApp` (aplicação libGDX) e `LaunchOptions` |
| `screen`  | `PlayScreen`: liga sessão, renderização, interface e carregamento |
| `session` | `PlaySession` (jogo atual, demo, salas visitadas), `LevelLoader` (gera em segundo plano), `FixedStepClock` (60 passos/s) |
| `input`   | `KeyBindings`, `KeyboardActionSource`, `MenuToggleKey` (F2) |
| `render`  | `SceneRenderer`, `PixelDisplay` (framebuffer em escala inteira), `WorldRenderer`, `MinimapRenderer`, `LevelBackgroundFactory` |
| `ui`      | `UiLayer` (Scene2D), `MenuPanel`, `MessageBox`, `UiSkinFactory` (skin preto e branco gerada em código), `UiText` |

## API headless (engine)

```java
import com.proceduralmap.engine.game.Game;
import com.proceduralmap.engine.game.GameOptions;
import com.proceduralmap.engine.game.StepResult;
import com.proceduralmap.engine.physics.Action;

Game game = new Game(GameOptions.DEFAULT.withSeed(42).withMaxSteps(5000));
game.reset("43");
game.restart();
StepResult r = game.step(Action.RIGHT_JUMP);
```

- Ações: `NOOP`, `LEFT`, `RIGHT`, `JUMP`, `LEFT_JUMP`, `RIGHT_JUMP` (índices 0 a 5; `step(int)` também funciona).
- `StepResult`: `state`, `won`, `done` (`won || truncated`), `truncated`, `frame`.
- `GameState`: posição, velocidade, `onGround`, `jumpsUsed`, `jumpHeld`, retângulo do B, frame e seed.
- `game.level()`: `tiles()`, `start()`, `goal()`, `solution()`, `attempts()`, `rooms()`, `solverStats()`.

## Determinismo

- `Math.random()` e `java.util.Random` não são usados na geração nem na simulação. A única fonte de
  aleatoriedade é o `Rng` com seed, chamado na mesma ordem que no JS.
- A física usa `double` e valores múltiplos de 0,5, o que mantém as contas exatas.
- A escolha de uma seed nova no botão **Nova seed aleatória** usa `ThreadLocalRandom`. Ela só decide
  qual seed carregar.
