# Resumo em português

Atualizado em 2026-12-27. **Primeira versão, sem release, ainda não testada no pack Forbidden.**

O AkashicMixer é o núcleo de som dos mods Akashic (AkashicFM e AkashicWeb dependem dele).

- Botão **Akashic Sounds Mixer** em Opções → Música e Sons (no primeiro espaço livre, sem cobrir os botões de outros
  mods). Abre uma tela com: **Akashic (tudo)**, um volume + botão **Mudo** por canal (**Monitores Web**, **Rádios**,
  **Músicas (iPod)**; **Voz** reservado para o Akashic-Voice) e as opções da música do Minecraft.
- Os mods Akashic não usam mais o slider **Blocos musicais** do Minecraft: cada um usa o seu canal no Mixer. O
  **Master** do Minecraft continua valendo para tudo.
- Perto de rádios, alto-falantes e telas tocando, a **música de fundo do Minecraft some** (em 1,5 s, proporcional ao
  volume do som Akashic que chega até você) e **volta** (em 4 s) quando você se afasta ou o som para. A faixa continua
  tocando muda, então volta de onde estava.
- **Fone/caixa Bluetooth desconectado não derruba mais o som do jogo.** Quando o dispositivo de áudio some (tirar o
  fone, desligar o Bluetooth), vários mods recarregam o som ao mesmo tempo (ArchaicFix, Akashic Voice, Refresh Sounds)
  e dois recarregamentos sobrepostos deixavam o OpenAL quebrado: daí os crashes (`UnsatisfiedLinkError` em
  `alListenerf` e `NullPointerException` em `setListenerPosition`, pelo `flushSound` do Dynamic Surroundings) e o som
  que não voltava. Agora: um recarregamento por vez; comandos para um motor sem dispositivo são descartados em vez de
  travar o jogo; e o motor de som reinicia sozinho (só o motor, sem recarregar todos os sons, então sem congelar)
  em até ~10 s depois que o dispositivo volta, sem precisar de Refresh Sounds. Opção
  `sound_engine.recoverEngine` (ligada).
- **O som segue o dispositivo padrão do Windows.** Se o Windows trocar a saída padrão (ligar o fone com a caixa
  tocando, ou o contrário), o Mixer reinicia o motor de som no dispositivo novo em poucos segundos, e todos os sons do
  Minecraft passam a sair por ele. A música de fundo que estava tocando volta em ~5 s (sem isso o Minecraft esperaria
  10-20 minutos). Opção `sound_engine.followDefaultDevice` (ligada).
- **Trocar de fone sem silêncio** (27/12/2026): no TEOF 7.9 (LWJGL 3), o Mixer agora leva o som que já está tocando
  para o dispositivo novo, em vez de reiniciar o motor. Sons, música e voz continuam. O reinício ficou só para quando
  isso não funciona. Testado com saídas virtuais no Linux; falta testar com fone de verdade no Windows.
- **Menu Cinematic** (02/11/2026): a música do menu e os sons da interface do Akashic Cinematic Menu ganham os
  canais **Música do Menu** e **Sons do Menu** no Mixer. O slider **Música** do Minecraft não afeta mais o menu (o
  **Master** continua valendo). Funciona por uma API nova, `routeSounds`: um mod Akashic entrega os sons do próprio
  `sounds.json` a um canal; sons `minecraft:` nunca podem ser roteados. A tela do Mixer se ajusta (linhas mais
  justas ou duas colunas) para caber em 1280x720.
- **O som fica na entidade** (03/11/2026). No 1.7.10 o servidor manda todo som como um ponto fixo: onde o mob, o
  veículo ou o jogador estava quando tocou. Voando rápido, os sons do que você faz (arco, comer, itens, ferramentas de
  mods) nascem atrás e ficam lá; o som de um mob correndo fica onde ele começou. Agora, com o Mixer no servidor e no
  cliente, um som que pertence a uma entidade vai como "som na entidade N" e o cliente o mantém preso nela, como fazem
  os sons presos a entidades no Minecraft atual, e o move a cada frame. Os seus próprios sons do cliente também ficam
  em você. Quem não tem o Mixer (jogador ou servidor) continua com o som vanilla. Opções em `entity_sounds`.
- **Com o Künftig instalado (opcional), quem prende os sons nas entidades é ele** (22/12/2026), com o backport do
  comportamento do 1.21.1. Sem o Künftig, ou com `smoothEveryFrame` desligado, o Mixer faz sozinho, como antes.
- **`/playsound` sem coordenadas toca no jogador** (03/11). O vanilla (e o do Bukkit, no Crucible) usava o canto (ou
  o centro) do bloco do jogador, então o som vinha de até 1,4 bloco para o lado. Com o Mixer no servidor ele toca no
  jogador para todo mundo; com o Mixer também no cliente, ele fica preso no jogador. Também ficam presos os sons de
  plugins tocados no jogador (`Player.playSound`) ou numa entidade (`World.playSound`), e os sons que o próprio cliente
  toca numa entidade (asas do dragão, som de acerto de flecha). O servidor só mexe no envio final de cada som para cada
  jogador, depois de todas as regras do Bukkit (vanish), então não muda quem ouve o quê.
- Configuração em `config/akashicmixer.cfg`.

Verificado:
- compila (BUILD) e os 54 testes unitários passam (AUTOMATED, Linux);
- num cliente de desenvolvimento do Minecraft (Linux, sem outros mods): o botão aparece no primeiro espaço livre, abre o mixer, a música do Minecraft some em ~3,5 s sem ser parada e volta depois (AUTOMATED; [`evidence/2026-10-18-dev-client-smoke.md`](evidence/2026-10-18-dev-client-smoke.md));
- AkashicFM e AkashicWeb compilam com ele e os testes deles passam;
- perda de dispositivo de áudio, num cliente de desenvolvimento (Linux, dispositivo desligado e religado pela
  configuração do OpenAL Soft): dois recarregamentos no mesmo tick não colidem mais, os comandos de um motor sem
  dispositivo não geram mais erro, e o som volta sozinho depois que o dispositivo volta (AUTOMATED;
  [`evidence/2026-10-25-audio-device-loss.md`](evidence/2026-10-25-audio-device-loss.md)). Os testes unitários agora
  são 38;
- seguir o dispositivo padrão: em 30 s de jogo normal nenhum reinício (cada verificação leva menos de 1 ms); uma
  troca de padrão simulada reinicia uma vez, assenta no dispositivo novo e a música volta (AUTOMATED, Linux; a troca
  foi simulada porque o cliente de teste só tem um dispositivo;
  [`evidence/2026-10-25-follow-default-device.md`](evidence/2026-10-25-follow-default-device.md));
- som na entidade num cliente de desenvolvimento (03/11): som de um porco andando, do jogador voando a 22 blocos/s e
  o som do próprio jogador ficam presos neles (0,00 bloco em todo frame); um som ao lado de uma entidade continua
  vanilla; o som de uma entidade que morre termina onde ela morreu; sem o "hello" o servidor manda vanilla (AUTOMATED;
  [`evidence/2026-11-03-entity-sounds-smoke.md`](evidence/2026-11-03-entity-sounds-smoke.md));
- `/playsound` e envios diretos (03/11): com o Mixer no cliente o `/playsound` fica preso no jogador por 66 blocos;
  sem o Mixer no cliente ele toca no pé do jogador e não no canto do bloco; um som no centro do bloco do jogador (o
  que o `CraftPlayer.playSound` do Crucible manda) fica preso nele (AUTOMATED; Crucible só conferido no código-fonte;
  [`evidence/2026-11-03-entity-sounds-playsound.md`](evidence/2026-11-03-entity-sounds-playsound.md));
- roteamento num cliente de desenvolvimento (02/11): com a Música do Minecraft em 0 os sons roteados tocam no volume
  do canal, mudam ao vivo, ficam mudos ao mutar, e a tela do Mixer com 6 canais cabe em 1280x720 (AUTOMATED;
  [`evidence/2026-11-02-sound-routing-smoke.md`](evidence/2026-11-02-sound-routing-smoke.md));
- som na entidade com e sem o Künftig (22/12): o som do jogador voando e o de um porco andando ficam a no máximo
  0,00006 bloco da entidade em todo frame (AUTOMATED;
  [`evidence/2026-12-22-entity-sounds-kunftig-smoke.md`](evidence/2026-12-22-entity-sounds-kunftig-smoke.md)).

Falta: ver no jogo o Menu Cinematic de verdade (0.7.0-alpha.5) com o Mixer; testar no pack Forbidden (com Hodgepodge, Enhanced Sounds e Refresh Sounds), com rádios e telas de verdade, no Windows; e tirar/recolocar o fone de verdade no Windows com o pack completo (Dynamic Surroundings, ArchaicFix, Akashic Voice), incluindo a troca de dispositivo padrão; e o som na entidade num servidor dedicado com ping de verdade, no Windows, no pack (Hodgepodge, Dynamic Surroundings, Sound Physics) e com muitos mobs; e num servidor Crucible de verdade, com plugins e jogador em vanish.
