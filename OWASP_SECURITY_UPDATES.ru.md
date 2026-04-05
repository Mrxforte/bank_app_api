# OWASP Обновления Безопасности (20 Контролей)

Базовый уровень безопасности проекта был обновлен следующими 20 контролями.

## Реализованные Контроли

1. Stateless JWT-аутентификация с проверкой подписи на стороне сервера.
2. Валидация JWT issuer.
3. Валидация JWT audience.
4. Обработка допустимого рассинхрона времени (clock skew) для JWT.
5. Контроль минимальной длины JWT-ключа.
6. Хеширование паролей с BCrypt (cost factor 12).
7. Защита от brute-force при входе (throttling по IP+email).
8. Глобальный фильтр rate limiting для API.
9. Строгая CORS-политика с явными origins/methods/headers.
10. Security headers: CSP.
11. Security headers: HSTS.
12. Security headers: frame deny.
13. Security headers: referrer policy.
14. Security headers: permissions policy.
15. Строгий HTTP firewall для атак с encoded/double-slash/backslash/semicolon.
16. Экранирование SQL-like wildcard-символов в пользовательских фильтрах поиска.
17. Санитизация свободного текстового ввода для снижения риска stored XSS.
18. Усиленные валидационные ограничения для чувствительных входных данных (password/card/transfer).
19. Шифрование номера карты в хранилище с использованием AES-GCM.
20. Контроль уникальности карты через HMAC-SHA256 hash (без хранения PAN в открытом виде).

## Усиление Dependency и Supply-Chain Безопасности

- В Maven-сборке включен плагин OWASP dependency-check.

## Эксплуатационные Рекомендации

- Всегда задавайте надежные production secrets: `JWT_SECRET`, `CARD_ENCRYPTION_KEY`, `CARD_HASH_SECRET`.
- Размещайте API за HTTPS reverse proxy (Nginx/Caddy) в production.
- Используйте DB credentials с минимально необходимыми правами и регулярные циклы обновлений.
