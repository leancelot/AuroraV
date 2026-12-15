# Aurora V — O amanhecer, através do vidro

Launcher Android de vidro líquido: cards translúcidos sobre o papel de parede, alfabeto na zona do polegar, busca universal, centro de notificações próprio e modos do dia. Calma, física e privacidade — tudo no aparelho, sem anúncios.

## Desenvolvimento atual: Aurora V Novo (branch `novo-zero`)

O Aurora V Novo é o desenvolvimento atual: um launcher escrito **do zero** em Kotlin/Jetpack Compose (pacote `app.aurorav.next`, código em `app/src-novo/`), sem código do Grace. É ele que recebe as versões novas (0.8.0, 0.9.0, 1.0.0...) com CI verde e APK instalando por cima.

## Legado arquivado: Grace (branch `legado-grace`)

A base anterior, derivada do [GraceLauncher](https://github.com/Galaxy-rio/GraceLauncher) (GPL-3.0, créditos aos autores originais), está arquivada na branch **`legado-grace`** para histórico. A `master` guarda essa mesma base legada. O legado não recebe mais desenvolvimento; arquivos mortos dele (fastlane, traduções extras, fontes de outros alfabetos) permanecem apenas no arquivo histórico, fora do caminho do Novo — o build do Novo usa somente `app/src-novo/`.

## Licença

GPL-3.0 (ver `LICENSE`), com créditos ao GraceLauncher pela base histórica arquivada.
