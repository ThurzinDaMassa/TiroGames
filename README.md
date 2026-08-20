# Fábrica 404: Protocolo de Contenção

Shmup vertical em pixel art desenvolvido em Java 21 e libGDX 1.14.2.

## Como executar no IntelliJ IDEA

1. Abra a pasta raiz do projeto no IntelliJ.
2. Aguarde a sincronizacao do Gradle.
3. Execute `Lwjgl3Launcher`, localizado no modulo `lwjgl3`.

Tambem e possivel executar pelo terminal:

```powershell
.\gradlew.bat lwjgl3:run
```

## Controles

- `WASD` ou setas: mover
- `Espaço`, `Z` ou botão esquerdo: disparar
- `Ctrl`: modo de precisão (movimento lento e hitbox visível)
- `Shift` ou `E`: ativar sobrecarga quando a barra estiver cheia
- `Q`: ativar o escudo de contenção quando a carga chegar a 100%
- `X`: disparar um pulso EMP; remove projéteis hostis e causa dano em área
- `M`: ligar ou desligar música e efeitos sonoros
- `Esc` ou `P`: pausar ou voltar
- `Setas` + `Enter`: navegar nos menus

## Novidades desta versão

- Sistema de **graze**: passe perto de projéteis hostis para ganhar pontos e sobrecarga.
- Graze e eliminações também recarregam o escudo; a ativação concede quatro segundos de proteção.
- Pulso EMP com até duas cargas, dano em área e limpeza imediata de projéteis hostis.
- Quatro tipos de pickup: sobrecarga, escudo, reparo e EMP, distribuídos conforme a necessidade do jogador.
- Cadeia de eliminações com multiplicador de pontuação e barra de tempo.
- Bônus de setor e bônus maior por concluir um setor sem sofrer dano.
- Recorde persistente separado por dificuldade.
- Modo de precisão com velocidade reduzida e núcleo vulnerável visível.
- Quatro dificuldades com risco, duração e recompensa próprios: Fácil (18 setores), Normal (24), Difícil (30) e IMPOSSÍVEL (36).
- Cada ciclo possui cinco ondas de formação e uma batalha de boss.
- Chefes rebalanceados, limites seguros de projéteis, corredores de fuga e correção de rebote nas bordas.
- Prensa-Mãe 404, Reator Hexagonal, Guardião da Forja e Tung Tung Tung Sahur, cada um com ataques e fases próprios.
- Tung Sahur redesenhado como ciborgue industrial, com próteses, reator e bastão energizado.
- Novos inimigos Serra Magnética, Blindado e Interferidor, com resistência, ataques e movimentos próprios.
- Nova nave punk-industrial, escudo esférico hexagonal e onda EMP em pixel art.
- Ao concluir cada onda, escolha um upgrade permanente de vida, dano, cadência, velocidade ou duração do escudo.
- Tiro padrão acelerado de 0,20 s para 0,135 s, com projétil mais rápido e melhorias acumuláveis.
- Música procedural punk-cibernética e onze efeitos sonoros originais.
- HUD transformado em console industrial com módulos assimétricos, encaixes físicos de tecla e trilhos de contenção.
- Foco por teclado não é mais roubado por um mouse parado sobre outro botão.
- O clique usado para iniciar a missão precisa ser solto antes de habilitar o disparo do mouse.
- Popups de setor, bônus e habilidade somem assim que o jogador começa a disparar.
- Formação com coordenadas-base estáveis: animações não acumulam deslocamento nem sobrepõem inimigos.
- Projéteis dissipam gradualmente nas transições, eliminando o reset visual entre setores.
- Navegação por teclado e feedback de foco/hover em todos os menus.
- Emblema e ícones originais da identidade Fábrica 404.
- Ciclo de vida por pilha de estados: pausa preserva a partida; reinício e troca de tela liberam recursos.
- Vinte testes automatizados cobrindo input, transições, campanha, habilidades, chefes, combo, projéteis e state machine.

## Sistemas implementados

- Menu, instrucoes, pausa, Game Over e tela de vitoria
- Pontuacao, vida máxima aprimorável e invulnerabilidade temporaria
- De 18 a 36 setores conforme a dificuldade, sempre em ciclos de cinco ondas e um boss
- Formacoes em grade e V confinadas ao corredor superior, com aceleracao suave e limitada
- Seletor Fácil, Normal, Difícil e IMPOSSÍVEL, com quantidade de inimigos, velocidade, tiros, HP, campanha e pontuação próprios
- Seis classes de inimigos regulares
- Quatro bosses-base com identidade, padrões e três fases determinadas pelo HP; Tung Tung Tung Sahur é sempre o final
- Tiro simples e sobrecarga com spread
- Escudo temporário, pulso EMP e quatro tipos de coleta
- Tela de aprimoramento obrigatória entre ondas, com cinco árvores de evolução
- HUD industrial com integridade, progresso da campanha e barras segmentadas de sobrecarga, escudo e EMP
- Explosoes em oito quadros, faiscas, impactos e flash de dano
- Animacao de propulsor, inclinacao da nave e flutuacao dos inimigos
- Projeteis finos em pixel art com ponta, nucleo, cauda e rotacao pela trajetoria
- Canhões alternados, recuo da nave, rastros de energia e dissipação animada dos projéteis
- Animações específicas por classe de inimigo e respiração/movimento distintos para cada boss
- Trilha em loop e banco de SFX procedural, com mute global e rate limiting para impactos simultâneos
- Pixel art normalizada sem interpolacao e renderizada com filtro `Nearest`
- Tipografia Cascadia Mono gerada nativamente em cada tamanho com FreeType
- Dano comunicado por impacto localizado e piscada, sem overlay vermelho na tela
- Resolucao logica vertical de 540 x 960 com `FitViewport`

## Otimizacoes

- Renderizacao limitada a 60 FPS, inclusive em monitores de 120/144/240 Hz
- HUD agrupado em um unico `SpriteBatch`, reduzindo trocas de estado da GPU
- Projeteis reutilizados por Object Pool e limite global de tiros inimigos
- Particulas limitadas a 96 e efeitos atualizados sem alocacoes temporarias
- Pontuacao formatada apenas quando seu valor muda
- Ondas limpam projeteis e referencias de disparo antes de criar a nova formacao
- Formações são geradas por padrão e ciclo, permitindo campanhas longas sem duplicação de código

## Padroes de projeto

- **Object Pool:** `BulletPool` estende `Pool<Bullet>`; `Bullet` implementa
  `Pool.Poolable`; todo projetil sai por `obtain()` e retorna por `free()`.
- **State / StateMachine:** `MenuState`, `PlayingState`, `PausedState` e
  `GameOverState` implementam `GameState` e são controlados por uma pilha em `StateMachine`.

## Validar o projeto

```powershell
.\gradlew.bat test
.\gradlew.bat lwjgl3:dist
```

O primeiro comando executa a suíte automatizada. O segundo gera o JAR desktop em
`lwjgl3/build/libs/TiroGames-1.0.0.jar`.

Os assets visuais ficam em `assets/`. A ficha de geração e integração das artes novas está em
`ART-ASSETS.md`.
