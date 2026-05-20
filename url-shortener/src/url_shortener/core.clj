(ns url-shortener.core
  (:require [url-shortener.server :as server]
            [url-shortener.client :as client])
  (:gen-class))

(defn parse-port [value]
  (try
    (Integer/parseInt value)
    (catch Exception _
      8080)))

(defn -main [& args]
  (if-let [port-arg (first args)]
    (server/start-server (parse-port port-arg))
    (client/run-client)))
