# Voz de lectura (Antton) · evidencia del 10/12/2026

Para escuchar (lo mismo que suena en la app: WAV 16 kHz mono):
- `autobusa_830ean.wav` — «Autobusa 8:30ean ateratzen da.» → la voz recibe «Autobusa zortzi eta erdietan ateratzen da.»
- `kaixo_ane_bilbon.wav` — «Kaixo, Ane naiz eta Bilbon bizi naiz.»
- `gaur_data_ordua.wav` — «Gaur 2026ko abenduaren 10a da, eta 9:00etan ateratzen naiz.» → «Gaur bi mila eta hogeita seiko abenduaren hamarra da, eta bederatzietan ateratzen naiz.»

`resultados.md` / `resultados.json`: salida de `:desktop:ttsRealCheck` (tiempos, duración, texto enviado a la voz y tabla de normalización).
Regenerar: `./evidencias/b13/run-checks.ps1 -Tasks ':desktop:ttsRealCheck','-Ptts.evidence=evidencias/voz_2026-12-10'` desde `prototipo_b07n`.
