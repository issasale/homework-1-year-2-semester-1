# Homework 3 — Marketplace JSP
Java 21, Maven WAR, Tomcat 10.1. Build with Maven clean package. Deploy target/ROOT.war to a dedicated Tomcat webapps directory after stopping Tomcat and removing the previous ROOT deployment. Open /api/products in a browser. Demo login: admin / secret.

## Forward и Redirect
Forward используется контроллерами для передачи атрибутов запроса в JSP внутри WEB-INF. Redirect используется после обычных мутаций и при отсутствии авторизации; новый GET предотвращает повторную отправку формы. AJAX корзины и заказа возвращает JSON без перезагрузки. Корзина, история заказов, flash и авторизация хранятся в сессии. Для модерации используется роль администратора. Данные демонстрационные, без базы данных.

## Проверка
Команды в requests.txt. Сделайте реальные скриншоты восьми страниц после запуска. Для error.jsp откройте /api/users?id=999. Смотрите журнал Tomcat. Текстовые GET сохранены для каталога, пользователя, корзины и заказов; мутации обычных запросов возвращают redirect согласно заданию. Пароль демонстрационный. Не используйте приложение в production.
