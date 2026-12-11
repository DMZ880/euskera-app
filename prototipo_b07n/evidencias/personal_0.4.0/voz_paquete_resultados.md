# ttsRealCheck · 2026-12-10T22:56:18.080748300Z

Voz: `eu-antton-medium.onnx` con `C:\Users\USUARIO\Documents\Euskera\_ia\piper\piper\piper.exe` (un solo proceso, frases por stdin).
WAV en el perfil local de la app: PCM16 mono 16 kHz (piper da 22 050 Hz; se remuestrea).

| Archivo | Texto | Texto enviado a la voz | Síntesis | Audio |
|---|---|---|---|---|
| `autobusa_830ean.wav` | Autobusa 8:30ean ateratzen da. | Autobusa zortzi eta erdietan ateratzen da. | 1013 ms (con arranque) | 3299 ms |
| `kaixo_ane_bilbon.wav` | Kaixo, Ane naiz eta Bilbon bizi naiz. | Kaixo, Ane naiz eta Bilbon bizi naiz. | 210 ms | 2754 ms |
| `gaur_data_ordua.wav` | Gaur 2026ko abenduaren 10a da, eta 9:00etan ateratzen naiz. | Gaur bi mila eta hogeita seiko abenduaren hamarra da, eta bederatzietan ateratzen naiz. | 393 ms | 5528 ms |
| `nire_autobusa.wav` | Nire autobusa zortzi eta erdietan ateratzen da. | Nire autobusa zortzi eta erdietan ateratzen da. | 270 ms | 3474 ms |
| `ordutegia.wav` | Zerbitzua \| 08:10 \| 08:50 | Zerbitzua, zortziak eta hamar, bederatziak hamar gutxi | 335 ms | 4054 ms |

## Tabla de normalización (casos de `SpeechTests`)

| Entrada | Texto para la voz | Nota |
|---|---|---|
| Autobusa 8:30ean ateratzen da. | Autobusa zortzi eta erdietan ateratzen da. | frase del ensayo |
| 8:30ean | zortzi eta erdietan |  |
| 08:30 | zortzi eta erdiak |  |
| 10:30ean | hamar eta erdietan |  |
| 1:30ean | ordu bata eta erdietan |  |
| 8:15 | zortziak eta laurden |  |
| 8:45 | bederatziak laurden gutxi |  |
| 12:45 | ordu bata laurden gutxi |  |
| 8:00 | zortziak |  |
| 8:00etan | zortzietan |  |
| 1:00 | ordu bata |  |
| 1:00ean | ordu batean |  |
| 3:00etan | hiruretan |  |
| 11:00etan | hamaiketan |  |
| 12:00etan | hamabietan |  |
| 8:10 | zortziak eta hamar |  |
| 8:50 | bederatziak hamar gutxi |  |
| 9:20 | bederatziak eta hogei |  |
| 9:40 | hamarrak hogei gutxi |  |
| Zerbitzua \| 08:10 \| 08:50 | Zerbitzua, zortziak eta hamar, bederatziak hamar gutxi | fila del horario B32 |
| 8:15ean | zortzi bat bost ean | no seguro → dígito a dígito |
| 8:45ean | zortzi lau bost ean | no seguro → dígito a dígito |
| 14:30 | bat lau hiru zero | no seguro → dígito a dígito (24 h) |
| 0:30 | zero hiru zero | no seguro → dígito a dígito (24 h) |
| 0 | zero |  |
| 7 | zazpi |  |
| 11 | hamaika |  |
| 17 | hamazazpi |  |
| 18 | hemezortzi |  |
| 19 | hemeretzi |  |
| 20 | hogei |  |
| 21 | hogeita bat |  |
| 30 | hogeita hamar |  |
| 35 | hogeita hamabost |  |
| 40 | berrogei |  |
| 45 | berrogeita bost |  |
| 59 | berrogeita hemeretzi |  |
| 60 | hirurogei |  |
| 77 | hirurogeita hamazazpi |  |
| 80 | laurogei |  |
| 99 | laurogeita hemeretzi |  |
| 100 | ehun |  |
| 101 | ehun eta bat |  |
| 120 | ehun eta hogei |  |
| 200 | berrehun |  |
| 345 | hirurehun eta berrogeita bost |  |
| 999 | bederatziehun eta laurogeita hemeretzi |  |
| 1000 | mila |  |
| 1100 | mila eta ehun |  |
| 1105 | mila ehun eta bost |  |
| 1984 | mila bederatziehun eta laurogeita lau |  |
| 2000 | bi mila |  |
| 2026 | bi mila eta hogeita sei |  |
| 9999 | bederatzi mila bederatziehun eta laurogeita hemeretzi |  |
| 12345 | bat bi hiru lau bost | no seguro → dígito a dígito (> 4 cifras) |
| abenduaren 3an | abenduaren hiruan |  |
| 4an | lauan |  |
| 3-an | hiruan |  |
| 10etan | hamarretan |  |
| 10ean | hamarrean |  |
| 5ean | bostean |  |
| 8etan | zortzietan |  |
| 1ean | batean |  |
| 20an | hogeian |  |
| 1000an | milan |  |
| 2026ko | bi mila eta hogeita seiko |  |
| 1990eko | mila bederatziehun eta laurogeita hamarreko |  |
| 10era | hamarrera |  |
| 8tik | zortzitik |  |
| 3etik | hiru etik | no seguro → dígito a dígito |
| 3garren | hiru garren | no seguro → dígito a dígito |
| 2026-12-10 | bi mila eta hogeita seiko abenduaren hamarra |  |
| 10/12/2026 | bi mila eta hogeita seiko abenduaren hamarra |  |
| 3/5/2025 | bi mila eta hogeita bosteko maiatzaren hirua |  |
| 2026ko abenduaren 10ean | bi mila eta hogeita seiko abenduaren hamarrean |  |
| 31/2/2026 | bi mila eta hogeita seiko otsailaren hogeita hamaika | fecha imposible: se lee tal cual, sin validar calendario |
| B1 eta A2 | B bat eta A bi |  |

Casos no seguros (leídos dígito a dígito): Horas con 0 o 13–23, locativo de horas que no sean en punto o y media, sufijos fuera de la lista y números de más de 4 cifras.
