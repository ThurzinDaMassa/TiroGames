# Upgrade MEGABRAIN

## Expansão Arsenal 404

- HUD redistribuído em 150 px, separando títulos, estados e barras dos três módulos.
- Cadência padrão reduzida para 0,135 s, projétil mais veloz e dano/cadência aprimoráveis.
- Campanha organizada em ciclos fixos de cinco ondas comuns e um boss.
- Duração por dificuldade: 18/24/30/36 setores; novo modo IMPOSSÍVEL.
- Reator Hexagonal adicionado ao rodízio, com Tung Tung Tung Sahur reservado para o confronto final.
- Blindado e Interferidor adicionados às formações avançadas.
- Escolha de upgrade após cada onda: vida, dano, cadência, velocidade ou duração do escudo.
- Recordes persistentes separados por dificuldade.
- Escudo substituído por uma esfera hexagonal ciano em pixel art com transparência real.

## Polimento punk-cibernético

- Corrigido o disparo fantasma causado pelo clique de início ainda pressionado no primeiro frame da missão.
- Popups centrais agora cedem imediatamente quando o jogador começa a atirar.
- Formação separa posição estrutural de deslocamento visual; oscilações deixaram de acumular e sobrepor inimigos.
- Layout da formação em V corrigido para remover a interseção do sentinela com o núcleo da esquadra.
- Projéteis de transição dissipam em vários frames, sem reset brusco ou pico de liberação no início da próxima onda.
- Nave redesenhada com canhões alternados, recuo, propulsores duplos e rastro de projétil.
- Animação específica por arquétipo: pulso, instabilidade, rotação de serra e movimento corporal dos bosses.
- Tung Sahur redesenhado como ciborgue coerente com o universo industrial dos outros chefes.
- Escudo e EMP substituídos por efeitos completos em pixel art, animados por rotação, escala e transparência.
- HUD convertido em console de contenção assimétrico com módulos físicos e sinalização de tecla.
- Música punk-cibernética e onze SFX procedurais, com controle global por `M` e proteção contra saturação sonora.

## Expansão de campanha e poderes

- Campanha ampliada de quatro para oito setores, com progressão visível no HUD.
- Três chefes distintos: Prensa-Mãe 404, Guardião da Forja e Tung Tung Tung Sahur.
- Padrões exclusivos por chefe, separados em três fases, com limites de projéteis e rotas de fuga legíveis.
- Novo inimigo Serra Magnética com deslocamento oscilante e tiro duplo angular.
- Escudo de contenção com carga acumulada por graze, eliminações e pickups.
- Pulso EMP com até duas cargas, limpeza de projéteis e dano em área.
- Pickups contextuais de sobrecarga, escudo, reparo e EMP.
- Vida e cadência dos chefes recalibradas nas três dificuldades.

## Revisão de HUD e navegação

- HUD de combate separado em faixa de missão e faixa de habilidades, fora do corredor jogável.
- Barras segmentadas para sobrecarga, escudo e cargas de EMP, com teclas e estados explícitos.
- Nome do setor, progresso 1–8, integridade e painel dedicado do chefe com fase atual.
- Textos longos dos botões reduzem automaticamente a escala para evitar estouro.
- O hover só altera a seleção depois de movimento real do ponteiro, preservando a navegação por teclado.
- Instruções, pausa e tela de resultado revisadas para refletir toda a campanha e os novos comandos.
- Novos sprites em pixel art documentados em `ART-ASSETS.md`.

## Gameplay

- Graze individual por projétil, com flag limpa corretamente ao voltar ao pool.
- Cadeias de até 12 eliminações, multiplicador crescente e janela de 2,6 segundos.
- Bônus por setor e por setor perfeito, escalados pela dificuldade.
- Modo de precisão e hitbox visível para controle fino.
- Limites separados para projéteis das formações e do boss.
- Clamp do boss ao inverter a direção, evitando vibração fora dos limites.
- Proteção contra vetor de mira de comprimento zero.

## Interface e identidade

- Emblema original em pixel art integrado ao menu e aos ícones da janela.
- Estados de foco e hover com sinalização visual além da cor.
- Navegação completa por teclado em menu, pausa e resultado.
- Recorde, cadeia máxima e total de grazes nas telas de menu/resultado.
- Identificação textual das três fases do boss.
- Microcopy revisada em português e controles atualizados.

## Arquitetura e confiabilidade

- `StateMachine` agora possui pilha real: `push`/`pop` para overlays e `set` para substituição com descarte.
- Transições no meio do frame deixam de renderizar o estado já descartado.
- `CombatRating` concentra regras de pontuação sem depender de renderização ou input.
- `GameRecords` isola a persistência do recorde.
- Suíte JUnit 5 com vinte testes automatizados.
