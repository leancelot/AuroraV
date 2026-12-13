<div align="center">
  <h1>Aurora V</h1>
  <p><strong>O amanhecer, através do vidro.</strong></p>
  <p>Launcher Android de lista limpa: favoritos perto do polegar, apps de A a Z a um deslize, animações suaves em alta taxa de quadros e nenhum rastreamento.</p>
</div>

## Sobre

Toda manhã, você abre um vidro. O Aurora V é a janela dessa primeira tela do dia: calma na superfície, com o que importa embaixo, perto do polegar — e poder escondido por baixo.

- **Tela inicial limpa** — favoritos escolhidos desde a primeira abertura, sem grade de ícones gritando.
- **Lista A–Z** — todos os apps em ordem alfabética, com trilho de letras focado na parte inferior da tela.
- **Configuração inicial** — na primeira abertura, escolha o que aparece: favoritos, apps mais usados, efeitos, relógio, agenda, player e widgets.
- **Fluidez** — perfil suave por padrão, maior taxa de atualização da tela e efeitos pesados desligados até você pedir.
- **Privacidade** — sem anúncios, sem rastreamento e sem permissão de internet; os dados ficam no aparelho.

Requer Android 9 (API 28) ou posterior.

## Compilar

Instale OpenJDK 21, Android SDK Platform 37 e Build Tools 36.1.0 e compile o APK de depuração com o Gradle wrapper incluído:

```shell
./gradlew :app:assembleDebug
```

O APK é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Créditos e licença

O Aurora V nasceu como fork do [Grace Launcher](https://github.com/Galaxy-rio/GraceLauncher), de Galaxy-rio, e agradece a base: lista alfabética, favoritos, atalhos e personalização. O layout em lista se inspira no [Niagara Launcher](https://niagaralauncher.app/).

Este projeto é software livre sob a [GNU General Public License v3.0](LICENSE), como o projeto original. Ao distribuir o Aurora V, o código-fonte correspondente acompanha a distribuição sob a mesma licença.
