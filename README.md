# VClient — визуал-клиент для Minecraft 1.16.5 (Fabric)

## Функции

**Visuals**
- **ESP** — боксы игроков / мобов / животных / предметов. Цвет постоянный, переливается сама форма:
  волна яркости медленно ползёт вверх по рёбрам и граням и ещё дрейфует по периметру. Плюс «дыхание» размера.
  Настройки: Shimmer speed, Shimmer bands, Breathing, Fill, Line width, Through walls, Range, Hue/Saturation.
- **Snow** — снег поверх экрана (в игре и в меню): 3 слоя глубины, покачивание, ветер. Amount / Speed / Size / Wind.
- **Fullbright**, **Zoom** (зажать `C`, плавный зум).

**Hands**
- **Main Hand / Off Hand** — X/Y/Z, Rotate X/Y/Z, Scale для каждой руки отдельно.
  Значения плавно «едут» к новым, пока тянешь слайдер.
- **Animations** — режимы удара: Vanilla, Smooth, Whip, Spin, Poke; длительность взмаха; отключение анимации смены предмета.

**Interface**
- **HUD** — вотермарк, список модулей (плавно выезжает), XYZ/пинг, цвет акцента.
- **ClickGUI** — `Right Shift`. ЛКМ по модулю — вкл/выкл, ПКМ — раскрыть настройки, колёсико — скролл,
  панели таскаются за заголовок. Конфиг сохраняется в `config/vclient.json`.

## Сборка

Нужны JDK 17 (подойдёт и 8–16) и Gradle 7.3+.

**IntelliJ IDEA:** открыть папку как Gradle-проект → дождаться импорта → `./gradlew build` или задача `build`.
**Консоль:** `gradle wrapper --gradle-version 7.3.3`, затем `./gradlew build`.

Готовый jar: `build/libs/vclient-1.0.0.jar`. В папку `mods` кладёшь его и **Fabric API 0.42.0+1.16**
(Fabric Loader 0.11+). Для запуска из IDE: `./gradlew runClient`.

## Если что-то не компилируется

Проект писался без доступа к Minecraft/Fabric maven, так что при первой сборке возможны мелкие
расхождения с именами yarn. Самые вероятные места:
- `VClient.java` — блок `ScreenEvents` (снег в меню). Можно просто удалить, остальное работать будет.
- `HeldItemRendererMixin` — `ordinal` у `@ModifyVariable` (порядок float-аргументов: tickDelta, pitch, swingProgress, equipProgress).

## Сборка без установки (GitHub Actions)

1. Создай репозиторий на github.com и загрузи в него содержимое этой папки (вместе с `.github`).
2. Вкладка **Actions** → запустится сборка `build` (или нажми «Run workflow»).
3. Через 2–4 минуты открой завершённый запуск → внизу **Artifacts** → скачай `vclient-jar`.
4. Внутри архива `vclient-1.0.0.jar` — кидай в `.minecraft/mods` вместе с Fabric API 0.42.0+1.16.
