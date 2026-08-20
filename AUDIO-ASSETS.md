# Áudio procedural

Toda a identidade sonora foi sintetizada localmente para o jogo, sem samples externos ou material licenciado.

## Música

- `assets/audio/music/factory-revolt-loop.wav`
- Loop de 168 BPM com bateria punk eletrônica, baixo serrilhado e arpejo digital.
- As extremidades recebem microfade para evitar clique no ponto de repetição.

## Efeitos

- `player-shot.wav`: disparo curto com oscilador quadrado e queda de frequência.
- `enemy-shot.wav`: projétil hostil grave e serrilhado.
- `impact.wav`: contato metálico com ruído filtrado.
- `explosion.wav`: impacto de baixa frequência e cauda de ruído.
- `pickup.wav`: arpejo ascendente de confirmação.
- `shield-on.wav` e `shield-hit.wav`: energização e bloqueio do campo.
- `emp.wav`: descarga eletrônica descendente.
- `wave-clear.wav`: assinatura ascendente de setor concluído.
- `boss-alert.wav`: sirene industrial de baixa frequência.
- `ui-confirm.wav`: confirmação curta de interface.

Os arquivos são gerados por `tools/generate-cyber-audio.ps1`. Em execução, `GameAudio` controla volume,
loop, variação leve de pitch e rate limiting para impedir que impactos simultâneos saturem a mixagem.
