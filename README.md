# медиапортал

api для статей, видео и подкастов

## запуск

нужен docker с compose и свободный порт 8080

в папке проекта нужно запустить

```bash
docker compose up --build
```

- api — http://localhost:8080/api/articles
- swagger — http://localhost:8080/swagger-ui/index.html

## демонстрационный сценарий

нужно открыть swagger и выбрать «видео»  
для каждого запроса нажать «try it out», заполнить поля и нажать «execute»

1. создать видео через `POST /api/videos` и скопировать `id` из ответа (201)

   ```json
   {"title":"трейлер","url":"https://example.org/video.mp4","duration":90}
   ```

2. дважды вызвать `GET /api/videos/{id}` с этим `id`
3. вызвать `GET /api/popular` и проверить, что у видео 2 просмотра
4. заменить в том же json `90` на `120` и отправить его через `PUT /api/videos/{id}`
5. повторить `GET /api/videos/{id}` и проверить, что длительность стала 120 секунд
6. удалить видео через `DELETE /api/videos/{id}` (204)
7. повторить `GET /api/videos/{id}` и убедиться, что в ответе код 404

все запросы есть в [коллекции postman](media.postman_collection.json)

## остановка

```bash
docker compose down
```

тесты — `mvn test` (java 21 и maven)
