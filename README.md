# Playlist Maker

Учебное Android-приложение для поиска музыки и составления плейлистов.

**Стек:** Kotlin, Jetpack Compose, Navigation Compose, MVVM (ViewModel + StateFlow), корутины, Koin, Retrofit + Gson, Coil.

## Как собрать

1. Открыть проект в Android Studio.
2. Дождаться синхронизации Gradle.
3. Запустить конфигурацию `app` на эмуляторе или устройстве (minSdk 26).

## Структура

- `data` — заглушка БД (`DatabaseMock`), сеть (iTunes Search API), реализации репозиториев
- `domain` — модели и интерфейсы репозиториев
- `di` — модули Koin
- `ui` — экраны на Compose, ViewModel, навигация (`PlaylistHost`)

## Список изменений

### Спринт 7
- Навигация на Compose: `NavHost`, `NavController`, enum `Screen`, класс `PlaylistHost`
- Главный экран с меню, экран настроек
- Экран «Плейлисты» с `FloatingActionButton`, экран создания плейлиста

### Спринт 8
- `DatabaseMock` на `StateFlow`, репозитории с `CoroutineDispatcher`
- Экран поиска с debounce и лоадером, история поиска
- Экран трека: «Избранное» и добавление в плейлист через `ModalBottomSheet`
- Экран «Избранное»

### Спринт 9
- Поиск через iTunes API (Retrofit + Gson + корутины)
- Заглушки «Ничего не нашлось» и «Проблемы со связью» с кнопкой «Обновить»
- Обложки треков через Coil с заглушкой
- Экран плейлиста: название, описание, длительность, список треков
