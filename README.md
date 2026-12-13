# Payment Service — Practice 2 (түзетілген нұсқа)

## Бірінші кезекте: тесттерді іске қосу (Swagger қажет емес)
1. ZIP-ті жаңа папкаға шығарып, IntelliJ IDEA → File → Open арқылы **pom.xml орналасқан payment_service** папкасын ашыңыз.
2. Maven импортын аяқтаңыз. Project SDK ретінде өзіңіздегі Corretto 24 немесе үйлесімді JDK таңдаңыз. Бұрынғы жобаның Spring Boot 4.2.0 нұсқасы сақталды.
3. Негізгі Application серверін іске қоспаңыз. `src/test/java/kz/spring/payment_service` ішінде тест класының атауы жанындағы жасыл үшбұрышты басыңыз.
4. Реті: ArchitectureTest → SecurityTest → EvolutionTest → MockMvcBaselineTest → MockMvcPerformanceTest.
5. Барлығын бірге тексеру: IntelliJ оң жақ Maven → Lifecycle → verify, немесе жоба түбіріндегі PowerShell: ` .\mvnw.cmd verify`.
6. Нәтижелер: `target/fitness-before.txt` және `target/fitness-after.txt`. Бұл файлдарды тесттер нақты іске қосылғанда жасайды. Оларды docs/evolution.md кестесіне көшіріңіз.

Тесттерге орта айнымалыларын қолмен енгізу қажет емес: `src/test/resources/application.properties` ішінде тек тесттік парольдер берілген. Runtime парольдері бөлек орта айнымалыларында сақталады.

Түзету: `PaymentV1Controller` және `PaymentV2Controller` атаулары Controller сөзімен аяқталады, пакеттер `web.v1`/`web.v2` сақталды. ArchitectureTest кәдімгі JUnit тесттеріне бөлінді, ArchUnit ережелері өзгертілмей тексеріледі. Бос пакетке рұқсат беретін айналып өту қосылған жоқ.

Алдыңғы Spring Security практикасына негізделген оқу жобасы. Дерекқорсыз: 3000 төлем RAM-да, сервер тоқтағанда өзгерістер жоғалады. Антифрод адаптері мен бастапқы тесттер сақталған. Java 17+, бастапқы Spring Boot нұсқасы 4.2.0 және Maven конфигурациясы сақталған. k6 — бөлек орнатылады.

## Windows PowerShell / IntelliJ Terminal

Жоба түбірінде (pom.xml бар жерде):

```powershell
$env:USER1_PASSWORD = 'DemoUser1!2026'
$env:USER2_PASSWORD = 'DemoUser2!2026'
$env:ADMIN_PASSWORD = 'DemoAdmin!2026'
$env:PAYMENTS_INDEXED = 'true'
.\mvnw.cmd spring-boot:run
```

Бұл тек жергілікті демонстрацияға арналған құпиясөздер. Нақты құпиясөз пайдаланбаңыз. Maven орнатылған болса `mvn spring-boot:run`. IDE Run батырмасы үшін осы айнымалыларды Run → Edit Configurations → Environment variables ішіне қосыңыз. Порт — **8081**.

Swagger: http://localhost:8081/swagger-ui.html (v1/v2 тобын таңдаңыз, Authorize арқылы user1 немесе user2 енгізіңіз). Actuator: http://localhost:8081/actuator/health.

## API тексеру

```powershell
curl.exe -u "user1:$env:USER1_PASSWORD" -i http://localhost:8081/api/v1/payments/1
curl.exe -u "user1:$env:USER1_PASSWORD" -i http://localhost:8081/api/v2/payments/1
curl.exe -u "user2:$env:USER2_PASSWORD" -i http://localhost:8081/api/v2/payments/1
curl.exe -i http://localhost:8081/api/v2/payments/1
```

Күтілетін жауаптар: 200 (clientName), 200 (firstName/lastName), 403 (бөтен ресурс), 401 (аноним). user1 тақ ID-лердің, user2 жұп ID-лердің иесі. admin бәрін көреді және жоя алады.

POST /api/v2/payments: `{"firstName":"A","lastName":"B","amount":1500}`. Иесі ағымдағы қолданушыдан алынады. Сәтті жауап 201, жарамсыз сома 400. DELETE /api/v2/payments/{id}: тек ADMIN.

## Тесттер

```powershell
.\mvnw.cmd verify
```

Бастапқы SecurityTest өзгертілген жоқ. Тесттер тек тесттік ортадағы бастапқы парольдерді пайдаланады (src/test/resources/application.properties). Жаңа ArchitectureTest және EvolutionTest архитектураны, контракттарды және қауіпсіздікті тексереді. Тесттердің нақты өтуі осы ортада расталмаған.

## k6 — екі өлшем

Бірінші терминал: жоғарыдағы парольдерді енгізіп, `$env:PAYMENTS_INDEXED='false'` және `.\mvnw.cmd spring-boot:run`. Екінші терминал: `$env:USER1_PASSWORD='DemoUser1!2026'`, `k6 run load-test.js`. Кейін серверді тоқтатып, индекс `true` күйінде қайта іске қосып сол тестті қайталаңыз. p95/p99/RPS/қате үлесін docs/evolution.md кестесіне жазыңыз. Шек орындалмаса нәтижені жасырмаңыз; Basic Auth хештеу шығынын және компьютер ресурстарын талдаңыз.

## Құжаттама
- [Evolution және ФЕТ](docs/evolution.md)
- [ADR-0001](docs/adr/0001-client-name.md)
- [Бұрынғы ADR-003](docs/ADR-003.md)
- [Қолжетімділік матрицасы](docs/access-matrix.md)

## Git
Өз репозиторийіңізде main тармағына Practice 1 біріктірілгеннен кейін `git switch -c evolution-v2`, өзгерістерді қосып commit/push және Pull Request жасаңыз. PR-да нақты қатысушылар мен рөлдерін көрсетіңіз. Бұл архив Git репозиторийінде PR ашпайды.
