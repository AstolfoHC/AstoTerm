# AstoTerm

**Votre terminal Linux, repensé pour Android.**

AstoTerm est un terminal Android moderne construit sur le moteur de
[Termux](https://github.com/termux/termux-app), inspiré de l'interface de
[Ptyxis](https://gitlab.gnome.org/chergert/ptyxis). Il conserve un véritable
environnement Linux (PTY, shell interactif, `$PREFIX`, paquets APT) et remplace
l'interface d'origine par une expérience sombre et soignée.

> La documentation complète, les instructions détaillées et la politique de
> contribution sont en anglais dans [README.md](README.md) et [docs/](docs/).

## Fonctionnalités

- Terminal Linux interactif réel, basé sur le moteur Termux.
- Onglets multiples (création, navigation, fermeture).
- Couleurs ANSI 16, 256 et true color 24 bits.
- Palette de couleurs **par session**.
- Sept thèmes intégrés : AstoTerm Dark, Catppuccin Mocha, Dracula, Nord,
  Tokyo Night, Gruvbox Dark et One Dark.
- Gestion des profils : shell, répertoire, thème, police, taille, couleurs,
  variables d'environnement et commande de démarrage.
- Import/export de thèmes (JSON AstoTerm ou `colors.properties` Termux).
- Clavier virtuel, touches supplémentaires, clavier physique, souris,
  sélection/copie/collage.
- Interface sombre anthracite/rouge et icône AstoTerm originale.

## Compilation

Prérequis : JDK 17, Android SDK 36, NDK `29.0.14206865`.

```bash
echo "sdk.dir=/chemin/vers/android-sdk" > local.properties
./gradlew assembleDebug
```

Les APK sont générés dans `app/build/outputs/apk/debug/`.

## Compatibilité

AstoTerm conserve actuellement `applicationId = com.termux` et le préfixe
`/data/data/com.termux/files/usr`, car les binaires Termux ont ce chemin
compilé en dur. AstoTerm remplace donc Termux sur l'appareil et ne peut pas
coexister avec lui. Les paquets Termux officiels restent utilisables.

Un identifiant Android indépendant exigerait de reconstruire le bootstrap et
les paquets avec un nouveau préfixe.

## État

Prototype `0.1.0` : le terminal, les thèmes, les profils et les onglets sont
implémentés et testés par 163 tests JVM, mais l'application n'a pas encore été
validée sur un appareil physique.

## Licence

GPL-3.0-only. Voir [LICENSE](LICENSE) et
[LICENSES/NOTICE.md](LICENSES/NOTICE.md). AstoTerm est un fork de Termux
(GPLv3/Apache 2.0/MIT selon les modules).
