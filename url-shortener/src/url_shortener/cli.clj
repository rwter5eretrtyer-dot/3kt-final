(ns url-shortener.cli
  (:require [url-shortener.client :as client]))

(defn run []
  (client/run-client))
