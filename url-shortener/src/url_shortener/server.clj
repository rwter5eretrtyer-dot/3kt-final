(ns url-shortener.server
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [ring.util.response :as response]
            [url-shortener.db :as db]
            [clojure.string :as str])
  (:import [java.net URLDecoder]
           [java.nio.charset StandardCharsets]
           [java.security SecureRandom]))

(def alphabet "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789")
(def random (SecureRandom.))

(defn decode-path-part [s]
  (URLDecoder/decode s (.name StandardCharsets/UTF_8)))

(defn valid-normal-url? [url]
  (and (not (str/blank? url))
       (or (str/starts-with? url "http://")
           (str/starts-with? url "https://"))))

(defn text-response [status body]
  (-> (response/response body)
      (response/status status)
      (response/content-type "text/plain; charset=utf-8")))

(defn random-token
  ([] (random-token 8))
  ([length]
   (apply str
          (repeatedly length
                      #(nth alphabet (.nextInt random (count alphabet)))))))

(defn create-short-url! [normal-url]
  (loop [short-url (random-token)]
    (if (db/find-normal short-url)
      (recur (random-token))
      (db/create! short-url normal-url))))

(defn handle-create [uri]
  (if-let [[_ normal-encoded] (re-matches #"^/(.+)$" uri)]
    (let [normal-url (decode-path-part normal-encoded)]
      (if (valid-normal-url? normal-url)
        (text-response 201 (create-short-url! normal-url))
        (text-response 400 "Ошибка")))
    (text-response 400 "Ошибка")))

(defn handle-show [uri]
  (if-let [[_ short-url] (re-matches #"^/([^/]+)$" uri)]
    (if-let [normal-url (db/find-normal (decode-path-part short-url))]
      (text-response 200 normal-url)
      (text-response 404 "Ошибка"))
    (text-response 400 "Ошибка")))

(defn handle-update [uri]
  (if-let [[_ short-encoded normal-encoded] (re-matches #"^/([^/]+)/(.+)$" uri)]
    (let [short-url (decode-path-part short-encoded)
          normal-url (decode-path-part normal-encoded)]
      (cond
        (str/blank? short-url) (text-response 400 "Ошибка")
        (not (valid-normal-url? normal-url)) (text-response 400 "Ошибка")
        (db/update! short-url normal-url) (text-response 200 "OK")
        :else (text-response 404 "Ошибка")))
    (text-response 400 "Ошибка")))

(defn handle-delete [uri]
  (if-let [[_ short-url] (re-matches #"^/([^/]+)$" uri)]
    (if (db/delete! (decode-path-part short-url))
      (text-response 200 "OK")
      (text-response 404 "Ошибка"))
    (text-response 400 "Ошибка")))

(defn app [request]
  (case (:request-method request)
    :post   (handle-create (:uri request))
    :get    (handle-show (:uri request))
    :put    (handle-update (:uri request))
    :delete (handle-delete (:uri request))
    (text-response 405 "Ошибка")))

(defn start-server [port]
  (db/init-db!)
  (println (str "Сервер запущен на http://localhost:" port))
  (run-jetty app {:port port :join? true}))
