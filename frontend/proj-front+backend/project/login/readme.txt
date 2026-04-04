cd <путь к папке проекта на компьютере>
python -m http.server 5500 или py -m http.server 5500 //подключаю фронт к серверу

открываю в браузере так:
 http://localhost:5500/login/login.html
работает тогда когда бэк запущен

открываю браузер хром с отключенной безопасностью через командную строку, чтобы не было проблем с CORS:
"C:\Program Files\Google\Chrome\Application\chrome.exe" --disable-web-security --user-data-dir="C:\chrome-dev"