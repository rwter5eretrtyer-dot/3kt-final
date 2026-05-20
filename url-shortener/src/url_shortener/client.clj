(ns url-shortener.client
  (:require [clj-http.client :as http]
            [clojure.string :as str])
  (:import [java.net URLEncoder]
           [java.nio.charset StandardCharsets]))

(def server-url "http://localhost:8080")

(defn encode-path-part [s]
  (URLEncoder/encode s (.name StandardCharsets/UTF_8)))

(defn request! [method path]
  (try
    (method (str server-url path) {:throw-exceptions false})
    (catch Exception _
      {:status 500 :body "Ошибка"})))

(defn answer-body [response]
  (if (< (:status response) 400)
    (:body response)
    "Ошибка"))

(defn prompt [text]
  (println text)
  (print "  > ")
  (flush)
  (read-line))

(defn create-url []
  (let [normal-url (prompt "Введите обычный URL для сокращения:")]
    (println "\nОтправка запроса...")
    (println "Ответ:" (answer-body (request! http/post (str "/" (encode-path-part normal-url)))))))

(defn show-url []
  (let [short-url (prompt "Введите короткий URL:")]
    (println "\nОтправка запроса...")
    (println "Ответ:" (answer-body (request! http/get (str "/" (encode-path-part short-url)))))))

(defn update-url []
  (let [input (prompt "Введите через пробел короткий URL и новый обычный URL:")
        [short-url normal-url] (str/split input #"\s+" 2)]
    (println "\nОтправка запроса...")
    (if (and short-url normal-url)
      (println "Ответ:" (answer-body
                           (request! http/put
                                     (str "/" (encode-path-part short-url)
                                          "/" (encode-path-part normal-url)))))
      (println "Ответ: Ошибка"))))

(defn delete-url []
  (let [short-url (prompt "Введите короткий URL:")]
    (println "\nОтправка запроса...")
    (println "Ответ:" (answer-body (request! http/delete (str "/" (encode-path-part short-url)))))))

(defn print-menu []
  (println "\n=== URL Shortener ===")
  (println "1. Создать")
  (println "2. Показать")
  (println "3. Изменить")
  (println "4. Удалить")
  (println "5. Выйти")
  (print "Выберите действие: ")
  (flush))

(defn run-client []
  (println "Клиент URL Shortener")
  (loop []
    (print-menu)
    (let [choice (read-line)]
      (case choice
        "1" (do (create-url) (recur))
        "2" (do (show-url) (recur))
        "3" (do (update-url) (recur))
        "4" (do (delete-url) (recur))
        "5" (println "Выход.")
        (do (println "Неизвестный пункт меню.") (recur))))))
