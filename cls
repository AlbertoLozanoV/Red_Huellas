warning: in the working copy of 'backend/src/main/resources/application.properties', LF will be replaced by CRLF the next time Git touches it
[1mdiff --git a/backend/src/main/resources/application.properties b/backend/src/main/resources/application.properties[m
[1mindex 22d2e0a..fca506b 100644[m
[1m--- a/backend/src/main/resources/application.properties[m
[1m+++ b/backend/src/main/resources/application.properties[m
[36m@@ -6,3 +6,19 @@[m [mspring.datasource.password=admin[m
 [m
 spring.jpa.hibernate.ddl-auto=none[m
 spring.jpa.open-in-view=false[m
[32m+[m
[32m+[m
[32m+[m[32m# Configuración SMTP de Gmail[m
[32m+[m[32mspring.mail.host=smtp.gmail.com[m
[32m+[m[32mspring.mail.port=587[m
[32m+[m[32mspring.mail.username=${GMAIL_USER}[m
[32m+[m[32mspring.mail.password=${GMAIL_APP_PASSWORD}[m
[32m+[m
[32m+[m[32mspring.mail.properties.mail.smtp.auth=true[m
[32m+[m[32mspring.mail.properties.mail.smtp.starttls.enable=true[m
[32m+[m[32mspring.mail.properties.mail.smtp.connectiontimeout=5000[m
[32m+[m[32mspring.mail.properties.mail.smtp.timeout=5000[m
[32m+[m[32mspring.mail.properties.mail.smtp.writetimeout=5000[m
[32m+[m
[32m+[m[32m# URL del frontend para recuperación de contraseña[m
[32m+[m[32mapp.frontend.url=https://reddehuellas.serveousercontent.com[m
\ No newline at end of file[m
