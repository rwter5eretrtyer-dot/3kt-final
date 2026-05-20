(ns url-shortener.db
  (:require [korma.db :as kdb]
            [korma.core :as k])
  (:import [java.sql DriverManager]
           [java.time Instant]))

(def db-file "url_shortener.db")

(kdb/defdb sqlite-db (kdb/sqlite3 {:db db-file}))

(k/defentity urls
  (k/table :urls)
  (k/pk :short_url))

(defn init-db! []
  (Class/forName "org.sqlite.JDBC")
  (with-open [conn (DriverManager/getConnection (str "jdbc:sqlite:" db-file))
              stmt (.createStatement conn)]
    (.executeUpdate
      stmt
      "CREATE TABLE IF NOT EXISTS urls (
         short_url TEXT PRIMARY KEY,
         normal_url TEXT NOT NULL,
         created_at TEXT NOT NULL
       )")))

(defn find-normal [short-url]
  (:normal_url
    (first
      (k/select urls
        (k/where {:short_url short-url})
        (k/limit 1)))))

(defn create! [short-url normal-url]
  (k/insert urls
    (k/values {:short_url short-url
               :normal_url normal-url
               :created_at (str (Instant/now))}))
  short-url)

(defn update! [short-url normal-url]
  (if (find-normal short-url)
    (do
      (k/update urls
        (k/set-fields {:normal_url normal-url})
        (k/where {:short_url short-url}))
      true)
    false))

(defn delete! [short-url]
  (if (find-normal short-url)
    (do
      (k/delete urls
        (k/where {:short_url short-url}))
      true)
    false))
