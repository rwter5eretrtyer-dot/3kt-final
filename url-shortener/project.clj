(defproject url-shortener "0.1.0"
  :description "Учебный REST API для сокращения URL-адресов"
  :dependencies [[org.clojure/clojure "1.11.4"]
                 [ring/ring-core "1.15.4"]
                 [ring/ring-jetty-adapter "1.15.4"]
                 [korma "0.5.0-RC1"]
                 [org.xerial/sqlite-jdbc "3.53.1.0"]
                 [clj-http "3.13.1"]]
  :main ^:skip-aot url-shortener.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all}})
