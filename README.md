# BookShelf — вариант 13 «Книги»
Учебный проект Android Studio: Java, Open Library, Retrofit + Gson, Glide, RecyclerView, SharedPreferences.

## Возможности
- Поиск по названию или автору.
- Список результатов с обложками.
- Карточка книги: автор, год, описание, страницы (если доступны).
- Локальное избранное, доступное без интернета. Обложки без сети доступны при наличии в кэше.

## Сборка
JDK 17, Android SDK 35, Gradle 8.9, AGP 8.7.3. Откройте проект в Android Studio или выполните `gradle :app:assembleDebug`. При необходимости создайте wrapper командой `gradle wrapper --gradle-version 8.9`. APK: app/build/outputs/apk/debug/app-debug.apk.
Android 8.0+ (API 26), портретная ориентация.

## Проверка
Поиск War and Peace, Толстой, Tolstoy; пустой запрос; отсутствие результатов; отключение сети; сохранение и удаление избранного после перезапуска.
Документация: https://openlibrary.org/dev/docs/api/search
Сборка и запуск требуют проверки.
