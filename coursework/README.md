# Web-каталог статей

Личный каталог научных статей на Spring MVC, JSP и JDBC. Пользователь загружает PDF, редактирует карточку и ищет публикации по автору, теме и ключевым словам. Данные хранятся в H2.

## Запуск

Нужны JDK 17 или новее и Apache Tomcat 11. В macOS или Linux выполните из папки с `pom.xml`:

```sh
./mvnw clean package
```

Скопируйте `target/article-catalog-1.0.war` в папку `webapps` Tomcat под именем `article-catalog.war`. Запустите Tomcat и откройте [страницу входа](http://localhost:8080/article-catalog/login). При первом посещении выберите «Зарегистрироваться».

Отдельно запустить тесты можно командой `./mvnw test`.

## Отчёт

[Отчёт в PDF](report/report.pdf) · [Проект LaTeX для Overleaf](report/report-source.zip)

Загрузите ZIP в Overleaf как новый проект. Главный файл в архиве — `main.tex`, компилятор — XeLaTeX.
