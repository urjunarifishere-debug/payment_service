# Қолжетімділік матрицасы

| Әдіс | Жол | Анонимді | USER | ADMIN | Иесін тексеру |
|---|---|---|---|---|---|
| POST | /api/auth/register | Иә | Иә | Иә | Жоқ, жаңа рөл USER |
| GET | /api/v1/payments/{id}, /api/v2/payments/{id} | Жоқ | Өз жазбасы | Барлығы | Иә |
| GET | /api/v1/payments, /api/v2/payments | Жоқ | Өз тізімі | Барлығы | Иә |
| POST | /api/v2/payments | Жоқ | Иә | Иә | Иесі аутентификациядан |
| DELETE | /api/v2/payments/{id} | Жоқ | Жоқ | Иә | ADMIN |
| POST | /payments | Жоқ | Иә | Иә | Бұрынғы stateless төлем симуляциясы, сақталған ресурс емес |
| GET | /actuator/health, /actuator/info | Иә | Иә | Иә | Жоқ |
| * | /actuator/** (қалғаны) | Жоқ | Жоқ | Жоқ | Жоқ |
| GET | /swagger-ui/**, /v3/api-docs/** | Иә | Иә | Иә | Жоқ |

Жауапта құпиясөз, хеш және ішкі owner өрісі жоқ. HTTP Basic тек localhost оқу ортасында; нақты ортаға HTTPS және бөлек CSRF бағасы қажет.
